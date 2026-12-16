package test.authbetest.mapper;

import org.springframework.stereotype.Component;
import test.authbetest.model.dto.request.RegisterReq;
import test.authbetest.model.dto.request.UserReq;
import test.authbetest.model.dto.response.LoginRes;
import test.authbetest.model.entity.UserEntity;
import test.authbetest.model.entity.UserProfileEntity;
import test.authbetest.model.enums.Gender;

@Component
public class AuthMapper {

    // DTO -> UserEntity
    public UserEntity userDtoToUserEntity(String verifiedEmail, String encodedPassword, RegisterReq request) {
        return UserEntity.builder()
                .email(verifiedEmail)
                .password(encodedPassword)
                .nickname(request.account().nickname())
                .point(0L)
                .build();
    }

    // DTO -> UserProfileEntity
    public UserProfileEntity userDtoToUserProfileEntity(Long userIdx, RegisterReq request) {
        UserReq user = request.user();
        return UserProfileEntity.builder()
                .userIdx(userIdx)
                .name(user != null ? user.name() : null)
                .gender(user != null && user.gender() != null ? user.gender() : Gender.NONE)
                .birth(user != null ? user.birth() : null)
                .phone(user != null ? user.phone() : null)
                .build();
    }

    // Entity -> LoginRes
    public LoginRes entityToLoginRes(String accessToken, String refreshToken, UserEntity entity) {
        return new LoginRes(
                accessToken,
                refreshToken,
                entity.getNickname()
        );
    }
}