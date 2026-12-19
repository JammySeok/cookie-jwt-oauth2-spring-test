package test.authbetest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import test.authbetest.mapper.AuthMapper;
import test.authbetest.model.dto.request.LoginReq;
import test.authbetest.model.dto.response.CheckTokenRes;
import test.authbetest.model.dto.response.LoginRes;
import test.authbetest.model.dto.request.RegisterReq;
import test.authbetest.model.entity.UserEntity;
import test.authbetest.model.entity.UserProfileEntity;
import test.authbetest.model.enums.Status;
import test.authbetest.repository.RedisRepository;
import test.authbetest.repository.UserProfileRepository;
import test.authbetest.repository.UserRepository;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final RedisRepository redisRepository;

    private final AuthMapper authMapper;

    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Value("${custom.jwt.access-token-expiration}")
    private Duration accessTokenExpiration;
    @Value("${custom.jwt.refresh-token-expiration}")
    private Duration refreshTokenExpiration;

    // 회원가입
    @Transactional
    public void register(RegisterReq registerData) {

        String email = registerData.account().email();

        // 사용된 이메일인지 확인
        if(userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "DUPLICATE_EMAIL");
        }

        // 사용된 닉네임인지 확인
        if(userRepository.existsByNickname(registerData.account().nickname())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "DUPLICATE_NICKNAME");
        }

        // 패스워드 설정
        String rawPassword = registerData.account().password();  // 암호화 전
        String encodedPassword = passwordEncoder.encode(rawPassword);  // 암호화

        // 저장
        UserEntity userEntity = authMapper.userDtoToUserEntity(email, encodedPassword, registerData);
        userRepository.save(userEntity);
        UserProfileEntity userProfileEntity = authMapper.userDtoToUserProfileEntity(userEntity.getIdx(), registerData);
        userProfileRepository.save(userProfileEntity);
    }

    // 로컬 로그인 처리
    @Transactional
    public LoginRes login(LoginReq loginData) {

        // 회원 데이터 있는지 확인
        UserEntity entity = userRepository.findByEmail(loginData.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"));

        // 소셜 로그인인지 확인
        if (entity.isSocialOnly()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "SOCIAL_ONLY_ACCOUNT");
        }

        // 아이디와 비밀번호 맞는지 검증
        if (!passwordEncoder.matches(loginData.password(), entity.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }

        checkUserStatus(entity.getStatus());

        return processLoginSuccess(entity);
    }

    // 소셜 로그인 완료 처리 (성공 핸들러에서 호출, 회원 확정은 SocialLoginService에서 끝난 상태)
    @Transactional
    public LoginRes completeSocialLogin(Long userIdx) {

        UserEntity entity = userRepository.findById(userIdx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        checkUserStatus(entity.getStatus());

        return processLoginSuccess(entity);
    }

    // 로그아웃
    public void logout(String accessToken, String refreshToken) {

        // 로그아웃 시 갱신 토큰 삭제
        if (refreshToken != null) {
            try {
                // 유효한 토큰인지 검증
                jwtProvider.validateRefreshToken(refreshToken);

                // 검증을 통과했다면 갱신 토큰 삭제
                String subject = jwtProvider.getSubject(refreshToken);
                redisRepository.delete("RT:" + subject);

            } catch (RuntimeException e) {
                // 토큰이 이미 만료되었거나 손상된 경우
                // 로그아웃을 방해하지 않기 위해 예외를 던지지 않음
            }
        }

        // Access 토큰 블랙리스트 등록 (이미 만료되어 쿠키가 없으면 등록할 필요 없음)
        if (accessToken != null) {
            redisRepository.save("BL:" + accessToken, "logout", accessTokenExpiration.toSeconds(), TimeUnit.SECONDS);
        }
    }

    // 토큰 갱신
    @Transactional(readOnly = true)
    public String renewToken(String refreshToken) {

        // refreshToken이 비어있으면 에러 반환
        if (refreshToken == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "MISSING_TOKEN");
        }

        // 유효한 토큰인지 검증
        jwtProvider.validateRefreshToken(refreshToken);

        // 아이디 조회 (jwt)
        String subject = jwtProvider.getSubject(refreshToken);
        Long userIdx = Long.valueOf(subject);

        // redis에 갱신 토큰이 있는지 확인
        String savedRefreshToken = redisRepository.get("RT:" + subject);
        if (savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN");
        }

        UserEntity entity = userRepository.findById(userIdx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        String role = entity.getRole().name();

        return jwtProvider.createAccessToken(subject, role);
    }

    // 토큰 확인
    @Transactional(readOnly = true)
    public CheckTokenRes checkToken(String accessToken) {

        // accessToken이 비어있으면 에러 반환
        if (accessToken == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "MISSING_TOKEN");
        }

        // 유요한 토큰인지 검증
        jwtProvider.validateAccessToken(accessToken);

        // 블랙 리스트 검사
        if(redisRepository.exist("BL:" + accessToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN");
        }

        // 아이디 및 권한 조회 (jwt)
        String subject = jwtProvider.getSubject(accessToken);
        String role = jwtProvider.getRole(accessToken);

        return new CheckTokenRes(subject, role);
    }

    private static void checkUserStatus(Status status) {
        if (status != Status.ACTIVE) {
            switch (status) {
                case DORMANT -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "USER_DORMANT");
                case SUSPENDED -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "USER_SUSPENDED");
                case BANNED -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "USER_BANNED");
                case WITHDRAWAL -> throw new ResponseStatusException(HttpStatus.FORBIDDEN, "USER_WITHDRAWN");
                default -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "UNKNOWN_STATUS");
            }
        }
    }

    private LoginRes processLoginSuccess(UserEntity entity) {
        entity.recordLogin();

        String subject = String.valueOf(entity.getIdx());
        String role = entity.getRole().name();

        String accessToken = jwtProvider.createAccessToken(subject, role);
        String refreshToken = jwtProvider.createRefreshToken(subject);

        redisRepository.save("RT:" + subject, refreshToken, refreshTokenExpiration.toSeconds(), TimeUnit.SECONDS);

        return authMapper.entityToLoginRes(accessToken, refreshToken, entity);
    }
}
