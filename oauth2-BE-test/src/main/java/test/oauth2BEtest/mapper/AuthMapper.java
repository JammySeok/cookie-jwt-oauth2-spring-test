package test.oauth2BEtest.mapper;

import org.springframework.stereotype.Component;
import test.oauth2BEtest.model.dto.request.RegisterReq;
import test.oauth2BEtest.model.dto.request.UserReq;
import test.oauth2BEtest.model.dto.response.LoginRes;
import test.oauth2BEtest.model.entity.UserEntity;
import test.oauth2BEtest.model.entity.UserProfileEntity;
import test.oauth2BEtest.model.enums.Gender;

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
                .birth(user != null ? user.birth() : null)
                .phone(user != null ? user.phone() : null)
                .gender(user != null ? user.gender() : Gender.NONE)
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