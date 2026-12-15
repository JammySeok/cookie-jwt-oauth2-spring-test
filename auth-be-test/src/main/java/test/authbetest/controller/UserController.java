package test.authbetest.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import test.authbetest.model.dto.request.UserReq;
import test.authbetest.model.dto.response.BaseRes;
import test.authbetest.model.dto.response.MyPageRes;
import test.authbetest.service.UserService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @PutMapping("/my/profile")
    public ResponseEntity<BaseRes<Void>> updateMyProfile(
            @AuthenticationPrincipal Long userIdx,
            @RequestBody @Valid UserReq request
    ) {

        userService.updateProfile(userIdx, request);

        return ResponseEntity.ok(
                new BaseRes<>("200", "프로필 수정 완료", null));
    }

    @GetMapping("/my")
    public ResponseEntity<BaseRes<MyPageRes>> getMyPage(
            @AuthenticationPrincipal Long idx
    ) {

        MyPageRes data = userService.getMyPage(idx);

        BaseRes<MyPageRes> response = new BaseRes<>("200", "마이페이지 조회", data);
        return ResponseEntity.ok(response);
    }
}
