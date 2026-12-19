# 쿠키 기반 JWT 인증 & OAuth2 소셜 로그인

HttpOnly 쿠키 기반 JWT 인증과 소셜 로그인(구글·카카오 OIDC, 네이버 OAuth2)을 Spring Boot로 구현하고, Next.js 프론트에서 실제 동작을 검증한 학습 프로젝트입니다.

> 이 프로젝트의 인증 코드를 기반으로 실제 프로젝트([BE-gachi.machugi.io](https://github.com/Cosmic-Unemployed-Kaguya/BE-gachi.machugi.io/tree/main/user))의 인증을 구현했습니다.


## 주요 진행 내용

- JWT를 **HttpOnly 쿠키**로 발급하고, 요청마다 **JWT 인증 필터**에서 검증해 `SecurityContext`에 회원 정보를 저장
- **Redis**에 Refresh Token(`RT:{idx}`)과 로그아웃한 Access Token 블랙리스트(`BL:{token}`)를 저장해 재발급·로그아웃 처리
- 구글·카카오는 **OIDC**, 네이버는 **OAuth2**로 분리 처리하고, 같은 이메일의 기존 회원에는 소셜 계정을 **연결**하는 정책 적용
- 카카오·네이버의 OIDC 지원 범위를 Discovery 문서로 비교해, 카카오만 OIDC로 전환 → [#1](https://github.com/JammySeok/cookie-jwt-oauth2-spring-test/issues/1)
- access 만료 후 로그아웃 시 refresh 쿠키가 남는 문제를 재현하고 수정 → [트러블슈팅](#트러블슈팅)
- RTR(Refresh Token Rotation)은 검토 후 미도입, 이유와 한계를 정리 → [한계와 개선 방향](#한계와-개선-방향)


## 기술 스택

#### Backend
![Java](https://img.shields.io/badge/Java%2021-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/SpringBoot%204.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![JJWT](https://img.shields.io/badge/JJWT%200.13-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

#### Frontend
![Next.js](https://img.shields.io/badge/Next.js%2016-000000?style=for-the-badge&logo=nextdotjs&logoColor=white)
![React](https://img.shields.io/badge/React%2019-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)

#### Infra
![Redis](https://img.shields.io/badge/Redis%208.2-DC382D?style=for-the-badge&logo=redis&logoColor=white)
![H2](https://img.shields.io/badge/H2-004088?style=for-the-badge)


## 프로젝트 구조

```
├── auth-be-test   # Spring Boot (인증 서버, :8080)
└── auth-fe-test   # Next.js (동작 확인용 프론트, :3000)
```

프론트는 인증 흐름을 확인하기 위한 도구입니다. `/api/*` 요청은 Next.js rewrites로 백엔드(`localhost:8080`)에 프록시되어, 브라우저 기준으로 같은 출처 요청이 됩니다.


## 실행 방법

**1. OAuth2 키 발급 및 `.env` 작성**

구글·카카오·네이버 개발자 콘솔에서 앱을 등록하고, 리디렉션 URI를 아래처럼 등록합니다.

```
http://localhost:8080/auth/oauth2/callback/google
http://localhost:8080/auth/oauth2/callback/kakao
http://localhost:8080/auth/oauth2/callback/naver
```

> 카카오는 [카카오 로그인]에서 **OpenID Connect를 활성화**해야 합니다. (미활성화 시 KOE205 에러)
> 이메일 동의항목은 비즈 앱(개인 개발자 비즈 앱 포함)에서만 설정할 수 있습니다.

`auth-be-test/.env.example`을 복사해 같은 폴더에 `.env`를 만들고, 발급받은 키를 넣습니다. (키가 없으면 서버가 시작되지 않음)

```properties
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
NAVER_CLIENT_ID=
NAVER_CLIENT_SECRET=
KAKAO_CLIENT_ID=
KAKAO_CLIENT_SECRET=
```

**2. 실행**

```bash
# Redis
cd auth-be-test
docker compose up -d

# Backend (H2 인메모리 DB라 별도 DB 준비 불필요)
./gradlew bootRun

# Frontend
cd auth-fe-test
npm install
npm run dev
```

`http://localhost:3000`에서 확인합니다.


---

## 인증 흐름

```mermaid
sequenceDiagram
    participant B as Browser
    participant F as JwtAuthenticationFilter
    participant S as AuthService
    participant R as Redis

    B->>S: POST /auth/login
    S->>R: SET RT:{idx} (14일)
    S-->>B: Set-Cookie accessToken(10분), refreshToken(14일)

    B->>F: GET /users/my (쿠키 자동 전송)
    F->>S: checkToken (서명, 만료, 블랙리스트)
    F-->>B: 통과 시 SecurityContext 저장 → 컨트롤러

    B->>S: POST /auth/reissue (refresh 쿠키)
    S->>R: GET RT:{idx} 와 비교
    S-->>B: Set-Cookie accessToken(새로 발급)

    B->>S: POST /auth/logout
    S->>R: DEL RT:{idx}, SET BL:{accessToken} (10분)
    S-->>B: Set-Cookie Max-Age=0 (두 쿠키 삭제)
```

### API

| 메서드 | 경로 | 설명 | 인증 |
|---|---|---|---|
| POST | `/auth/register` | 로컬 회원가입 | - |
| POST | `/auth/login` | 로컬 로그인, 토큰 쿠키 발급 | - |
| POST | `/auth/reissue` | refresh 쿠키로 access 재발급 | - |
| POST | `/auth/logout` | 로그아웃 (RT 삭제, 블랙리스트 등록, 쿠키 삭제) | - |
| GET | `/auth/oauth2/authorization/{google\|kakao\|naver}` | 소셜 로그인 시작 | - |
| GET | `/users/my` | 마이페이지 조회 | 필요 |
| GET | `/users/my/profile` | 프로필 조회 | 필요 |
| PUT | `/users/my/profile` | 프로필 수정 | 필요 |


## 핵심 설계

### 1. HttpOnly 쿠키로 토큰 전달
| 설정 | 값 | 이유 |
|---|---|---|
| `HttpOnly` | true | JavaScript로 토큰을 읽을 수 없음 → XSS로 토큰 탈취 방지 |
| `SameSite` | Lax | 다른 사이트에서 보낸 POST·PUT 요청에는 쿠키가 실리지 않음 → CSRF 방어 |
| `Secure` | false (로컬) | HTTPS 배포 시 true |

- 쿠키는 브라우저가 자동으로 실어 보내기 때문에 CSRF 대상이 됩니다. Spring Security의 CSRF 토큰 대신 `SameSite=Lax`로 방어하고, 상태를 바꾸는 요청(로그아웃 등)은 모두 POST로 두었습니다. GET 로그아웃은 `SameSite=Lax`로도 막을 수 없기 때문입니다.
- OAuth2 로그인은 리다이렉트로 끝나서 응답 body로 토큰을 줄 수 없는데, 쿠키 방식이라 성공 핸들러에서 그대로 `Set-Cookie`로 전달할 수 있습니다.

### 2. JWT 인증 필터
- `OncePerRequestFilter`에서 쿠키의 accessToken을 꺼내 `checkToken()`으로 검증합니다(서명, 만료, 블랙리스트).
- 검증에 통과하면 회원 idx와 권한(`ROLE_` + role)을 `SecurityContext`에 저장하고, 컨트롤러는 `@AuthenticationPrincipal`로 회원 idx를 받습니다.
- 검증에 실패해도 필터가 직접 응답하지 않고 인증 정보 없이 다음 필터로 넘깁니다. 실제로 막는 건 `SecurityConfig`의 `authenticated()`이며, 보호된 경로는 401이 됩니다.
- 필터는 `@Component` 없이 `SecurityConfig`에서 `new`로 등록해, 서블릿 필터로 중복 등록되지 않게 했습니다.

> 실제 프로젝트는 MSA 구조라 이 검증을 Envoy ext_authz로 분리했습니다. 이 레포는 단일 서버라서, 같은 검증을 Spring Security 필터 체인 안에서 처리합니다.

### 3. Redis 저장 구조
| 키 | 값 | TTL | 용도 |
|---|---|---|---|
| `RT:{idx}` | refresh token | 14일 | 재발급 시 쿠키의 토큰과 비교, 로그아웃 시 삭제 |
| `BL:{accessToken}` | `"logout"` | 10분 | 로그아웃한 access 토큰이 만료 전에 재사용되는 것을 차단 |

- 문자열만 저장하므로 별도 `RedisConfig` 없이 Spring Boot가 자동 등록하는 `StringRedisTemplate`을 사용합니다.

### 4. OIDC(구글·카카오)와 OAuth2(네이버) 분리
| | 구글 | 카카오 | 네이버 |
|---|---|---|---|
| 방식 | OIDC (`OidcUserService`) | OIDC (`OidcUserService`) | OAuth2 (`DefaultOAuth2UserService`) |
| provider 설정 | Spring 기본 제공 | `issuer-uri` (OIDC Discovery) | 엔드포인트 직접 지정 |
| 사용자 정보 | ID Token (`sub`, `email`, `name`) | ID Token (`sub`, `email`, `nickname`) | userinfo 응답 파싱 (`response.id`, `response.email`) |
| 이메일 인증 여부 | ID Token의 `email_verified` | userinfo의 `email_verified` (ID Token에는 없음) | 제공하지 않음 → 인증된 것으로 간주 |

- 네이버도 OIDC를 지원하지만, ID Token에 `sub`만 있고 userinfo가 OAuth2용 형식(`/v1/nid/me`)이라 OIDC로 바꿔도 얻는 것이 없어 OAuth2를 유지했습니다. → [#1](https://github.com/JammySeok/cookie-jwt-oauth2-spring-test/issues/1)

### 5. 소셜 계정 연결 정책
1. `provider + providerId`로 이미 연결된 소셜 계정이면 → 그 회원으로 로그인
2. 같은 이메일의 회원이 있고 provider가 **이메일 인증을 확인한 경우만** → 기존 회원에 소셜 계정 연결
3. 같은 이메일 회원은 있지만 이메일 인증이 안 된 경우 → `EMAIL_NOT_VERIFIED`로 거절 (남의 이메일로 계정을 가져가는 시나리오 방지)
4. 처음 온 회원 → 가입 후 추가 정보 입력 페이지로 이동

- 동시 콜백으로 같은 소셜 계정이 두 번 저장되지 않도록 `(provider, provider_id)`, `(user_idx, provider)` 유니크 제약을 걸었습니다.


---

## 확인한 것

프론트와 개발자 도구, `redis-cli`로 직접 확인한 결과입니다.

### 토큰 재발급
| 상황 | 결과 |
|---|---|
| access 쿠키 없이 재발급 | 성공 (refresh만으로 판단) |
| refresh 토큰 앞부분을 수정해서 재발급 | 401 `INVALID_TOKEN` |
| 수정한 refresh를 원래대로 복구 | 성공 |
| 로그아웃 후 재발급 | 401 `MISSING_TOKEN` (refresh 쿠키 삭제됨) |

### 로그아웃 블랙리스트
1. 로그인 후 accessToken 값을 복사 → 마이페이지 정상 조회
2. 로그아웃 → 쿠키 삭제 확인
3. 복사한 토큰으로 쿠키를 다시 만들어 마이페이지 요청 → **401** (토큰은 아직 만료 전)

```bash
127.0.0.1:6379> GET "BL:eyJhbGciOiJIUzM4NCJ9...."
"logout"
127.0.0.1:6379> TTL "BL:eyJhbGciOiJIUzM4NCJ9...."
(integer) 411
```

### 계정 연결과 가입 제한
| 상황 | 결과 |
|---|---|
| 로컬 가입(닉네임 홍길동) 후 같은 이메일의 구글 계정으로 로그인 | 추가 정보 입력 없이 로그인, 마이페이지 닉네임 "홍길동" → 기존 계정에 연결 |
| 소셜 가입 후 같은 이메일로 로컬 회원가입 | 409 `DUPLICATE_EMAIL` |
| 소셜 전용 계정으로 로컬 로그인 | 401 `SOCIAL_ONLY_ACCOUNT` |
| 없는 이메일 / 틀린 비밀번호 | 둘 다 401 `INVALID_CREDENTIALS` (계정 존재 여부를 드러내지 않음) |
| 이메일 형식 오류 | 400, "이메일 형식이 올바르지 않습니다." |


## 트러블슈팅

### access 만료 후 로그아웃하면 refresh 쿠키가 남는 문제

**원인**

access 쿠키는 10분 뒤 브라우저에서 삭제됩니다. 그런데 로그아웃 로직 맨 앞에 "access가 없으면 예외"라는 검사가 있어서, 그 상태로 로그아웃하면 예외가 나고 refresh 삭제·쿠키 삭제까지 진행되지 않았습니다.

**수정**

access 유무 검사를 지우고, 블랙리스트 등록만 access가 있을 때 하도록 변경했습니다. access가 없다는 건 이미 만료되어 쓸 수 없다는 뜻이라 블랙리스트에 넣을 필요도 없습니다.

**확인** (개발자 도구에서 accessToken 쿠키를 직접 삭제해 만료 상황 재현)

| | 수정 전 | 수정 후 |
|---|---|---|
| 로그아웃 | 실패 | 200 |
| refresh 쿠키 | 남음 | 삭제 |
| Redis `RT:{idx}` | 남음 | 삭제 |
| 이후 재발급 | 성공 → 로그아웃했는데 다시 로그인 상태 | 401 `MISSING_TOKEN` |


### 카카오·네이버의 OIDC 지원 여부 재검토

카카오·네이버는 OIDC를 지원하지 않는 것으로 알고 OAuth2로 구현했지만, 확인해 보니 둘 다 OIDC를 지원하고 있었습니다.

- 각 provider의 OIDC Discovery 문서(`/.well-known/openid-configuration`)를 비교
- 카카오: ID Token에 필요한 정보(`sub`, `email`, `nickname`)가 있고 userinfo도 OIDC 표준 형식 → **OIDC로 전환**
- 네이버: ID Token에 `sub`만 있고 userinfo가 OAuth2용 형식(`/v1/nid/me`) → **OAuth2 유지**

자세한 비교 내용과 테스트 결과는 [#1](https://github.com/JammySeok/cookie-jwt-oauth2-spring-test/issues/1)에 정리했습니다.


## 한계와 개선 방향

### RTR(Refresh Token Rotation) 미도입
- **검토 내용:** 재발급할 때마다 refresh도 교체하면, 탈취된 refresh의 재사용을 감지할 수 있어 보안이 올라갑니다.
- **미도입 이유:** 한 페이지에서 API 여러 개가 동시에 401을 받으면 재발급 요청도 동시에 나가는데, 먼저 처리된 요청이 refresh를 교체해서 나머지가 실패합니다. 이를 막으려면 백엔드의 grace period(교체 직후 이전 refresh를 잠시 허용)와 프론트의 재발급 요청 단일화가 필요해 구현 복잡도가 올라갑니다. `HttpOnly` + `HTTPS`로 토큰 탈취 경로 대부분을 막을 수 있어, 현재 단계에서는 오버 엔지니어링으로 판단했습니다.
- **현재 구조의 완화책:** refresh가 회원당 하나(`RT:{idx}`)라서, 진짜 사용자가 다시 로그인하면 탈취된 refresh는 무효화됩니다.

### 그 외
- **회원당 refresh 하나:** 다른 기기에서 로그인하면 이전 기기의 refresh가 덮어써져 재발급이 실패합니다. 다중 기기 로그인이 필요하면 기기별 키가 필요합니다.
- **OAuth2 인가 요청의 세션 저장:** `oauth2Login`은 기본적으로 인가 요청(state)을 HttpSession에 저장합니다. 서버가 여러 대면 콜백이 다른 서버로 갈 때 실패할 수 있어, 쿠키 기반 `AuthorizationRequestRepository`가 필요합니다.
- **에러 응답:** 커스텀 예외 없이 `ResponseStatusException`과 Spring 기본 에러 응답(`/error`)을 사용했습니다. 실무에서는 `ErrorCode` + `@RestControllerAdvice`로 응답 형식을 통일하고 `include-message`는 끕니다.
- **이메일 정규화 미적용:** 대소문자만 다른 이메일은 다른 계정으로 가입됩니다.


---

## 참고 자료
- [Spring Security - OAuth2 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html)
- [OpenID Connect Discovery 1.0](https://openid.net/specs/openid-connect-discovery-1_0.html)
- [Google - OpenID Connect](https://developers.google.com/identity/openid-connect/openid-connect)
- [카카오 로그인 설정하기](https://developers.kakao.com/docs/latest/ko/kakaologin/prerequisite)
- [네이버 로그인 API 명세](https://developers.naver.com/docs/login/devguide/devguide.md)
- [JJWT GitHub](https://github.com/jwtk/jjwt)
