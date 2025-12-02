package com.test.jwt.auth;

import java.io.IOException;

import org.springframework.security.core.Authentication;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.test.jwt.dto.CustomUserDetails;
import com.test.jwt.entity.Member;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class JWTFilter extends OncePerRequestFilter {
	
	private final JWTUtil jwtUtil;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		//토큰 존재 여부 & "Beaer" 접두어 유무
		String authorization = request.getHeader("Authorization");
		
		if (authorization == null || !authorization.startsWith("Bearer")) {
			System.out.println("JWTFilter >>>>>  JWT Token Invaild");
			
			//인증되지 않은 사용자 > 익명
			filterChain.doFilter(request, response);
			return;
		}
		
		//정상적인 토큰
		String token = authorization.split(" ")[1]; //Bearer 제거
		
		//토큰  > username과 role을 추출 > 스프링 시큐리티 인증 객체 생성
		String username = null;
		String role = null;
		
		try {
			
			username = jwtUtil.getUsername(token);
			role = jwtUtil.getRole(token);
			
		} catch (Exception e) {
			
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); //401에러
			return;
			
		}
		
		//토큰도 정상 + username, role 확보 > 시큐리티 처리
		//a. Member 엔티티
		//b. CustomUserDetails(+Member) 인증 객체
		//c. 시큐리티에 적용
		
		Member member = Member.builder()
							.username(username)
							.role(role)
							.password("temp...") //무의미함/ 꺼낼일이 없음/ 안넣어도 됨
							.build();
		
		CustomUserDetails customUserDetails = new CustomUserDetails(member);
		
		Authentication authentication =  new UsernamePasswordAuthenticationToken(customUserDetails,null,customUserDetails.getAuthorities());
		
		//시큐리티 작업 공간
		SecurityContextHolder.getContext().setAuthentication(authentication);
		
		filterChain.doFilter(request, response);
		
		
		
		
	}
	
	


	
	

}
