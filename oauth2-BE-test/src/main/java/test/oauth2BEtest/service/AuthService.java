package test.oauth2BEtest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import test.oauth2BEtest.mapper.AuthMapper;
import test.oauth2BEtest.model.dto.request.LoginReq;
import test.oauth2BEtest.model.dto.response.LoginRes;
import test.oauth2BEtest.model.dto.request.RegisterReq;
import test.oauth2BEtest.model.entity.UserEntity;
import test.oauth2BEtest.model.entity.UserProfileEntity;
import test.oauth2BEtest.repository.UserProfileRepository;
import test.oauth2BEtest.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    private final AuthMapper authMapper;

    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;


    @Transactional
    public void register(RegisterReq registerData) {

        // 이메일 검증 생략

        String email = registerData.account().email();

        // 사용된 이메일인지 확인
        if(userRepository.existsByEmail(email)) {
            throw new RuntimeException("이미 존재하는 이메일");
        }

        // 사용된 닉네임인지 확인
        if(userRepository.existsByNickname(registerData.account().nickname())) {
            throw new RuntimeException("이미 존재하는 닉네임");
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
                .orElseThrow(() -> new RuntimeException("회원 데이터 없음"));

        // 아이디와 비밀번호 맞는지 검증
        if (!passwordEncoder.matches(loginData.password(), entity.getPassword())) {
            throw new RuntimeException("아이디 혹은 비밀번호 틀림");
        }

        // 유저 상태 체크 생략

        return processLoginSuccess(entity);
    }

    // 소셜 로그인 완료 처리 (성공 핸들러에서 호출, 회원 확정은 SocialLoginService에서 끝난 상태)
    @Transactional
    public LoginRes completeSocialLogin(Long userIdx) {

        UserEntity entity = userRepository.findById(userIdx)
                .orElseThrow(() -> new RuntimeException("회원 데이터 없음"));

        // 유저 상태 체크 생략

        return processLoginSuccess(entity);
    }

    private LoginRes processLoginSuccess(UserEntity entity) {
        entity.recordLogin();

        String subject = String.valueOf(entity.getIdx());
        String role = entity.getRole().name();

        String accessToken = jwtProvider.createAccessToken(subject, role);
        String refreshToken = jwtProvider.createRefreshToken(subject);

        return authMapper.entityToLoginRes(accessToken, refreshToken, entity);
    }
}
