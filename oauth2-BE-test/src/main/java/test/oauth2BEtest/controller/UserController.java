package test.oauth2BEtest.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import test.oauth2BEtest.model.dto.request.UserReq;
import test.oauth2BEtest.model.dto.response.BaseRes;
import test.oauth2BEtest.service.UserService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @PutMapping("/my/profile")
    public ResponseEntity<BaseRes<Void>> updateMyProfile(
            @RequestHeader("X-User-Idx") Long userIdx,  // (테스트용) Postman으로 header 세팅
            @RequestBody @Valid UserReq request
    ) {

        userService.updateProfile(userIdx, request);

        return ResponseEntity.ok(
                new BaseRes<>("200", "프로필 수정 완료", null)
        );
    }
}
