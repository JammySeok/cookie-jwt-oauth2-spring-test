package test.authbetest.mapper;

import org.springframework.stereotype.Component;
import test.authbetest.model.dto.response.MyPageRes;
import test.authbetest.model.dto.response.ProfileRes;
import test.authbetest.model.entity.UserEntity;
import test.authbetest.model.entity.UserProfileEntity;

@Component
public class UserMapper {
    // Entity -> MyPageRes
    public MyPageRes entityToMyPageRes(UserEntity entity) {
        return new MyPageRes(
                entity.getEmail(),
                entity.getNickname(),
                entity.getJoinDate()
        );
    }

    // Entity -> ProfileRes
    public ProfileRes entityToProfileRes(UserProfileEntity entity) {
        return new ProfileRes(
                entity.getName(),
                entity.getGender() != null ? entity.getGender().name() : null,
                entity.getBirth(),
                entity.getPhone()
        );
    }
}