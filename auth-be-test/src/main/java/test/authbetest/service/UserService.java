package test.authbetest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import test.authbetest.model.dto.request.UserReq;
import test.authbetest.model.entity.UserProfileEntity;
import test.authbetest.repository.UserProfileRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepository userProfileRepository;

    @Transactional
    public void updateProfile(Long userIdx, UserReq userData) {

        UserProfileEntity userProfileEntity = userProfileRepository.findById(userIdx)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));

        userProfileEntity.updateProfile(
                userData.name(),
                userData.gender(),
                userData.birth(),
                userData.phone()
        );
    }
}
