# Spring Boot JWT 프로젝트 학습 가이드

이 가이드는 현재 JWT 구현의 아키텍처와 흐름을 설명합니다. 각 컴포넌트가 어떻게 상호작용하는지 이해하는 데 활용하세요.

## 1. 프로젝트 아키텍처 개요

이 프로젝트는 **Spring Security**와 **JWT (JSON Web Token)**를 사용하여 상태 없는(Stateless) 인증을 구현합니다.

### 주요 컴포넌트

| 컴포넌트 | 파일 경로 | 역할 |
|-----------|------|------|
| **SecurityConfig** | `config/SecurityConfig.java` | 메인 설정 파일. 세션/CSRF 비활성화 및 필터 체인 설정. |
| **JWTUtil** | `auth/JWTUtil.java` | 토큰 **생성**(서명) 및 **검증**(파싱)을 담당하는 유틸리티. |
| **LoginFilter** | `auth/LoginFilter.java` | **(구현 필요)** 로그인 요청을 가로채서 비밀번호를 검증하고 토큰을 발급. |
| **JWTFilter** | `auth/JWTFilter.java` | **(구현 필요)** 모든 요청을 가로채서 유효한 토큰인지 확인하고 인증 정보 설정. |
| **CustomUserDetailsService** | `service/CustomUserDetailsService.java` | Spring Security를 위해 DB에서 사용자 정보를 로드. |
| **Member** | `entity/Member.java` | DB에 저장되는 사용자 엔티티. |

---

## 2. 인증 흐름 (로그인)

사용자가 로그인을 시도할 때의 흐름은 다음과 같습니다:

```mermaid
sequenceDiagram
    actor User
    participant LoginFilter
    participant AuthManager
    participant UserDetailService
    participant JWTUtil
    
    User->>LoginFilter: POST /login (username, password)
    LoginFilter->>AuthManager: authenticate(token)
    AuthManager->>UserDetailService: loadUserByUsername()
    UserDetailService-->>AuthManager: UserDetails (DB User)
    AuthManager-->>LoginFilter: 인증 성공 (Authentication Success)
    LoginFilter->>JWTUtil: createJWT(username, role)
    JWTUtil-->>LoginFilter: Access Token 반환
    LoginFilter-->>User: 응답 헤더 (Authorization: Bearer ...)
```

### `LoginFilter`에서 공부/구현해야 할 내용:
1.  **`attemptAuthentication`**: 요청(JSON 또는 Form Data)에서 아이디/비밀번호를 추출하여 `AuthenticationManager`에 전달.
2.  **`successfulAuthentication`**: 로그인 성공 시 호출됨. 여기서 `JWTUtil.createJWT`를 호출하여 토큰을 생성하고 응답 헤더에 추가.
3.  **`unsuccessfulAuthentication`**: 로그인 실패 처리 (예: 401 Unauthorized 반환).

---

## 3. 인가 흐름 (리소스 요청)

사용자가 보호된 리소스(예: `/admin`)를 요청할 때의 흐름:

```mermaid
sequenceDiagram
    actor User
    participant JWTFilter
    participant JWTUtil
    participant SecurityContext
    participant Controller
    
    User->>JWTFilter: GET /admin (Header: Authorization Bearer ...)
    JWTFilter->>JWTUtil: isExpired(token)? (만료 확인)
    JWTUtil-->>JWTFilter: 유효함 / 유효하지 않음
    
    alt 토큰이 유효한 경우
        JWTFilter->>JWTUtil: getUsername(), getRole()
        JWTFilter->>SecurityContext: setAuthentication(User)
        JWTFilter->>Controller: 요청 전달 (Forward)
        Controller-->>User: 200 OK (데이터)
    else 토큰이 유효하지 않음/만료됨
        JWTFilter-->>User: 401 Unauthorized
    end
```

### `JWTFilter`에서 공부/구현해야 할 내용:
1.  **`doFilterInternal`**:
    *   `Authorization` 헤더를 가져옵니다.
    *   헤더가 `Bearer `로 시작하는지 확인합니다.
    *   순수 토큰 문자열만 추출합니다.
    *   `JWTUtil`을 사용하여 만료 여부를 확인합니다.
    *   유효하다면 `UsernamePasswordAuthenticationToken`을 생성하여 `SecurityContextHolder.getContext().setAuthentication(...)`에 설정합니다.
    *   `filterChain.doFilter()`를 호출하여 다음 단계로 진행합니다.

---

## 4. 주요 코드 분석

### `SecurityConfig.java`
현재 필터들이 **아직 등록되지 않은 상태**입니다. 구현 후에는 `filterChain` 메서드에 필터를 추가해야 합니다:

```java
// 나중에 추가될 코드 예시:
http.addFilterBefore(new JWTFilter(jwtUtil), LoginFilter.class);
http.addFilterAt(new LoginFilter(authenticationManager(configuration), jwtUtil), UsernamePasswordAuthenticationFilter.class);
```

### `JWTUtil.java`
암호화 관련 작업을 처리하는 클래스입니다.
*   **`SecretKey`**: 토큰 서명에 사용되는 키. 반드시 비밀로 유지해야 합니다.
*   **`createJWT`**: Claims(데이터) + 만료시간 + 서명을 조합하여 토큰을 생성합니다.
*   **`getClaims`**: 서명을 검증하고 데이터를 추출합니다.

---

## 5. 학습 체크리스트

- [ ] `LoginFilter`가 `AuthenticationManager`를 어떻게 사용하는지 이해하기.
- [ ] `JWTFilter`가 헤더를 파싱하고 `SecurityContext`를 설정하는 방법 이해하기.
- [ ] `JWTUtil`에서 `Jwts.builder()`와 `Jwts.parser()`의 동작 방식 복습하기.
- [ ] `SecurityConfig`에서 세션이 비활성화(`SessionCreationPolicy.STATELESS`)된 설정 확인하기.
