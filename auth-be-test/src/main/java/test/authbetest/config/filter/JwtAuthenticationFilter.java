package test.authbetest.config.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.WebUtils;
import test.authbetest.model.dto.response.CheckTokenRes;
import test.authbetest.service.AuthService;

import java.io.IOException;
import java.util.List;

/**
 * 쿠키의 accessToken을 검증해 SecurityContext에 회원 정보를 저장하는 필터
 * - 실제 프로젝트에서 Envoy ext_authz(ExtAuthzFilter)가 하던 검증을 Spring Security 필터 체인 안에서 처리
 * - 검증 실패 시 직접 응답하지 않고 인증 정보 없이 다음 필터로 넘김
 *   → 보호된 경로는 SecurityConfig의 authenticated()와 entry point가 401로 막음
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String ACCESS_TOKEN_COOKIE = "accessToken";

    private final AuthService authService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Cookie cookie = WebUtils.getCookie(request, ACCESS_TOKEN_COOKIE);

        if (cookie != null) {
            try {
                CheckTokenRes checkRes = authService.checkToken(cookie.getValue());  // 서명, 만료, 블랙리스트 검증
                setAuthentication(request, Long.valueOf(checkRes.idx()), checkRes.role());
            } catch (ResponseStatusException e) {
                // 토큰 만료, 위조, 블랙리스트 -> 인증 정보 없이 진행
                SecurityContextHolder.clearContext();
                log.debug("[JwtFilter] 토큰 검증 실패: {}", e.getReason());
            }
        }

        filterChain.doFilter(request, response);  // 다음 필터(최종적으로 컨트롤러)로 진행
    }

    /**
     * SecurityContext에 인증 정보 저장
     * - principal: 회원 idx (컨트롤러에서 @AuthenticationPrincipal Long으로 받음)
     * - authorities: "ROLE_" + role (hasRole("ADMIN") 같은 권한 검사에 사용)
     */
    private void setAuthentication(HttpServletRequest request, Long userIdx, String role) {

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userIdx,
                null,  // 인증이 끝난 상태라 비밀번호 불필요
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));  // IP 등 요청 정보 (로그용)

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }
}
