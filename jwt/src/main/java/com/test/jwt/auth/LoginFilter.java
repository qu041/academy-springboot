package com.test.jwt.auth;

import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.test.jwt.dto.CustomUserDetails;
import com.test.jwt.entity.RefreshToken;
import com.test.jwt.repository.RefreshTokenRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

//1. 사용자 /login > ID/PWD 전송
//2. LoginFilter 개입
//3. AuthenticationManager에게 인증을 위임
//4. 인증성공 > JWTUtil 사용 > 토큰 발급
//5. 인증실패 > 예외 발생
public class LoginFilter extends UsernamePasswordAuthenticationFilter {

	private final AuthenticationManager authManager; // 인증담당
	private final JWTUtil jwtUtil; // 토큰 담당
	
	private final RefreshTokenRepository repo;

	public LoginFilter(AuthenticationManager authManager, JWTUtil jwtUtil, RefreshTokenRepository repo, Long refreshExpiredMs) {
		this.authManager = authManager;
		this.jwtUtil = jwtUtil;
		this.repo = repo;
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException {

		// 사용자가 입력한 ID/PW
		String username = obtainUsername(request);
		String password = obtainPassword(request);

		System.out.println("username: " + username);

		// 위의 정보를 AuthenticationManager에 전달 + DTO
		// 스프링 시큐리티에서 username과 password를 검증하기 위해서는 token에 담아야 함
		UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, password,
				null);

		// AuthenticationManager에게 인증해달라고 요청
		return authManager.authenticate(authToken);

	}

	// attemptAuthentication()의 결과 중 인증(ID/PW) 성공했을 때 호출됨
	// 로그인 성공시 실행하는 메소드 (여기서 JWT를 발급하면 됨)
	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
			Authentication authResult) throws IOException, ServletException {

		// JWT 발급
		// - 인증된 인증객체에서 아이디 권한을 꺼내는 작업
		CustomUserDetails customUserDetails = (CustomUserDetails) authResult.getPrincipal();

		String username = customUserDetails.getUsername();

		// 권한 꺼내기
		Collection<? extends GrantedAuthority> authorities = authResult.getAuthorities();
		Iterator<? extends GrantedAuthority> iterator = authorities.iterator();
		GrantedAuthority auth = iterator.next(); // ROLE_MEMBER 객체

		String role = auth.getAuthority(); // ROLE_MEMBER 문자열

		// 토큰 생성 (application.yml에 설정된 시간 사용)
		String accessToken = jwtUtil.createAccessToken(username, role);
		

		// 응답 헤더에 토큰 추가
		// "Bearer" + 토큰 > 값
		response.setHeader("Authorization", "Bearer " + accessToken);
		
		//JWT 토큰 생성 > 리프레시 토큰 생성
		String refreshToken = jwtUtil.createRefreshToken(username, role);
		
		//a. 리프레시 토큰 > DB에 저장
		RefreshToken refreshEntity = new RefreshToken(username,refreshToken);
		repo.save(refreshEntity); //insert or 재로그인시 update -> save : insert + update
		
		//b. 리프레시 토큰 > 클라이언트에 반환
		//- HttpOnly 쿠키로 반환 (***보안)
		Cookie cookie = new Cookie("refresh_cookie",refreshToken);
		
		cookie.setMaxAge((int)(jwtUtil.getRefreshExpiredMs() / 1000)); //초
		cookie.setHttpOnly(true); //자바스크립트가 이 쿠키 열람 불가
		cookie.setPath("/"); //사이트 전체에서 사용
		//cookie.setSecure(true); //쿠키값 암호화 (HTTPS에서만 가능) -> https 사용시
		
		
		 response.addCookie(cookie);
		
		
	}

	// 로그인 실패시 실행하는 메소드
	@Override
	protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException failed) throws IOException, ServletException {

		// 로그인 실패시 401 응답 코드 반환
		response.setStatus(401);
	}

}
