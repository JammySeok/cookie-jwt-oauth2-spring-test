package test.oauth2BEtest.util;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;

public final class CookieUtil {

    private CookieUtil() {}

    public static void addCookie(HttpServletResponse response, String name, String value, long maxAgeSeconds) {

        ResponseCookie cookie  = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(false)  // 로컬 http 테스트용, 배포(https) 시 true
                .path("/")
                .sameSite("Lax")
                .maxAge(maxAgeSeconds)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
