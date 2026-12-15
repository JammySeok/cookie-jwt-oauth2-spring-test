package test.oauth2BEtest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import test.oauth2BEtest.model.dto.request.UserReq;
import test.oauth2BEtest.model.entity.UserProfileEntity;
import test.oauth2BEtest.repository.UserProfileRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepository userProfileRepository;

    @Transactional
    public void updateProfile(Long userIdx, UserReq userData) {

        UserProfileEntity userProfileEntity = userProfileRepository.findById(userIdx)
                .orElseThrow(() -> new RuntimeException("회원을 찾을 수 없습니다."));

        userProfileEntity.updateProfile(
                userData.name(),
                userData.gender(),
                userData.birth(),
                userData.phone()
        );
    }
}
