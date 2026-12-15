package test.authbetest.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import test.authbetest.config.filter.JwtAuthenticationFilter;
import test.authbetest.oauth2.handler.OAuth2FailureHandler;
import test.authbetest.oauth2.handler.OAuth2SuccessHandler;
import test.authbetest.oauth2.service.CustomOAuth2UserService;
import test.authbetest.oauth2.service.CustomOidcUserService;
import test.authbetest.service.AuthService;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            CustomOAuth2UserService customOAuth2UserService,
            CustomOidcUserService customOidcUserService,
            OAuth2SuccessHandler oAuth2SuccessHandler,
            OAuth2FailureHandler oAuth2FailureHandler,
            AuthService authService
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)  // 쿠키 방식이라 CSRF 대상이지만 SameSite=Lax로 방어하므로 비활성화
                .formLogin(AbstractHttpConfigurer::disable)  // 프론트가 따로 있으니 폼로그인 활성화할 필요 없음 (CSR)
                .httpBasic(AbstractHttpConfigurer::disable)  // Basic 방식 사용하지 않아서 비활성화 (쿠키 기반 JWT 사용)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // 세션을 활성화하지 않음 (JWT 사용)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))  // todo. (개발용) H2 console frameset 사용. 운영시 삭제

                // OAuth2 설정
                .oauth2Login(oauth2 -> oauth2
                        // 로그인: /auth/oauth2/authorization/{registrationId}
                        .authorizationEndpoint(endpoint -> endpoint.baseUri("/auth/oauth2/authorization"))
                        // 콜백: /auth/oauth2/callback/{registrationId}
                        .redirectionEndpoint(endpoint -> endpoint.baseUri("/auth/oauth2/callback/*"))
                        // 사용자 정보 -> 우리 회원으로 변환
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService)
                                .oidcUserService(customOidcUserService))
                        // 성공 및 실패 동작
                        .successHandler(oAuth2SuccessHandler)  // 성공
                        .failureHandler(oAuth2FailureHandler)  // 실패
                )

                // 인증 되지 않은 API 요청은 로그인 페이지로 리다이렉트하지 않고 401 페이지
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                // JWT 인증 필터: 컨트롤러 전에 쿠키의 accessToken 검증
                .addFilterBefore(new JwtAuthenticationFilter(authService), UsernamePasswordAuthenticationFilter.class)

                // 페이지 접근 설정
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()  // 인증 관련은 전부 통과
                        .requestMatchers("/error").permitAll()  // 예외 응답(/error)이 인증에 막히지 않도록
                        .requestMatchers("/h2-console/**").permitAll()  // todo. (개발용) H2 console. 운영시 삭제
                        .anyRequest().authenticated()  // 나머지는 인증해준 유저만
                );

        return http.build();
    }
}