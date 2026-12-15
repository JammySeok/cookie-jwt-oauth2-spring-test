package test.oauth2BEtest.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import test.oauth2BEtest.model.dto.response.BaseRes;
import test.oauth2BEtest.model.dto.request.LoginReq;
import test.oauth2BEtest.model.dto.response.LoginRes;
import test.oauth2BEtest.model.dto.request.RegisterReq;
import test.oauth2BEtest.service.AuthService;
import test.oauth2BEtest.util.CookieUtil;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    private static final long ACCESS_TOKEN_MAX_AGE = 60 * 10;  // 10분
    private static final long REFRESH_TOKEN_MAX_AGE = 60 * 60 * 24 * 14;  // 14일

    @PostMapping("/register")
    public ResponseEntity<BaseRes<Void>> localRegister(
            @RequestBody @Valid RegisterReq request
    ) {

        authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new BaseRes<>("201", "회원가입 성공", null)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<BaseRes<String>> login(
            @RequestBody @Valid LoginReq request,
            HttpServletResponse response
    ) {

        LoginRes data = authService.login(request);

        // 인증 토큰 쿠키로 전달
        CookieUtil.addCookie(response, "accessToken", data.accessToken(), ACCESS_TOKEN_MAX_AGE);
        CookieUtil.addCookie(response, "refreshToken", data.refreshToken(), REFRESH_TOKEN_MAX_AGE);

        return ResponseEntity.ok().body(
                new BaseRes<>("200", "로그인 성공", data.nickname()) // 닉네임만 전달
        );
    }
}
