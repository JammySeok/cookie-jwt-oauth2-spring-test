package test.authbetest.util;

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

    public static void deleteCookie(HttpServletResponse response, String name) {

        ResponseCookie cookie = ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)  // 0으로 설정 (브라우저에서 삭제)
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
