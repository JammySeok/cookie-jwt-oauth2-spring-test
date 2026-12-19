package test.authbetest.oauth2.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import test.authbetest.model.dto.response.LoginRes;
import test.authbetest.service.AuthService;
import test.authbetest.util.CookieUtil;

import java.io.IOException;
import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;

    @Value("${custom.jwt.access-token-expiration}")
    private Duration accessTokenExpiration;
    @Value("${custom.jwt.refresh-token-expiration}")
    private Duration refreshTokenExpiration;

    @Value("${app.oauth2.success-redirect-uri}")
    private String successRedirectUri;
    @Value("${app.oauth2.profile-redirect-uri}")
    private String profileRedirectUri;
    @Value("${app.oauth2.failure-redirect-uri}")
    private String failureRedirectUri;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        // loadUser에서 반환한 principal (카카오, 네이버: DefaultOAuth2User / 구글: DefaultOidcUser)
        OAuth2User principal = (OAuth2User) authentication.getPrincipal();
        Long userIdx = principal.getAttribute("userIdx");
        boolean newUser = Boolean.TRUE.equals(principal.getAttribute("newUser"));

        // 소셜 로그인 (휴면·정지·탈퇴 등 실패 시 프론트 로그인 페이지로)
        LoginRes loginRes;
        try {
            loginRes = authService.completeSocialLogin(userIdx);
        } catch (RuntimeException e) {
            String errorCode = (e instanceof ResponseStatusException rse) ? rse.getReason() : "LOGIN_FAILED";
            log.info("[OAuth2] 로그인 실패 userIdx={}, error={}", userIdx, errorCode);
            redirectToFailure(response, errorCode);
            return;
        }

        // 인증 토큰 쿠키로 전달
        CookieUtil.addCookie(response, "accessToken", loginRes.accessToken(), accessTokenExpiration.toSeconds());
        CookieUtil.addCookie(response, "refreshToken", loginRes.refreshToken(), refreshTokenExpiration.toSeconds());

        // 이번에 새로 가입한 회원이면 추가 입력 페이지로 (건너뛰기 가능), 아니면 메인으로
        String redirectUri = newUser ? profileRedirectUri : successRedirectUri;

        log.info("[OAuth2] 로그인 성공 userIdx={}, newUser={}, redirect={}", userIdx, newUser, redirectUri);

        response.sendRedirect(redirectUri);
    }

    // 실패 페이지로 리다이렉트 (실패 핸들러와 같은 형식: {failure-redirect-uri}?error=코드)
    private void redirectToFailure(HttpServletResponse response, String errorCode) throws IOException {
        String url = UriComponentsBuilder.fromUriString(failureRedirectUri)
                .queryParam("error", errorCode)
                .build()
                .encode()
                .toUriString();
        response.sendRedirect(url);
    }
}