package test.authbetest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import test.authbetest.mapper.UserMapper;
import test.authbetest.model.dto.request.UserReq;
import test.authbetest.model.dto.response.MyPageRes;
import test.authbetest.model.dto.response.ProfileRes;
import test.authbetest.model.entity.UserEntity;
import test.authbetest.model.entity.UserProfileEntity;
import test.authbetest.model.enums.Gender;
import test.authbetest.repository.UserProfileRepository;
import test.authbetest.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    private final UserMapper userMapper;

    // 계정 정보 조회 (마이페이지)
    @Transactional(readOnly = true)
    public MyPageRes getMyPage(Long idx) {

        UserEntity userEntity = userRepository.findById(idx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        return userMapper.entityToMyPageRes(userEntity);
    }

    // 사용자 정보 조회
    @Transactional(readOnly = true)
    public ProfileRes getProfile(Long idx) {

        UserProfileEntity userProfileEntity = userProfileRepository.findById(idx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        return userMapper.entityToProfileRes(userProfileEntity);
    }

    @Transactional
    public void updateProfile(Long userIdx, UserReq userData) {

        UserProfileEntity userProfileEntity = userProfileRepository.findById(userIdx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        userProfileEntity.updateProfile(
                userData.name(),
                userData.gender() != null ? userData.gender() : Gender.NONE,
                userData.birth(),
                userData.phone()
        );
    }
}
