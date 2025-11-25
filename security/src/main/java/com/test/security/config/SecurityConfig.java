package com.test.security.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		
		//<security:http> 설정
		
		//URI 허가하기
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/join", "/joinok").permitAll()
				//.requestMatchers("/images/**").permitAll()
				.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
				.requestMatchers("/member").hasRole("MEMBER")
				.requestMatchers("/admin").hasRole("ADMIN")
				.anyRequest().authenticated()
		);
		
		//개발 > CSRF 비활성화
		//http.csrf(auth -> auth.disable());
		
		//커스텀 로그인 페이지
		http.formLogin(form -> form
				.loginPage("/login") //내가 만든 로그인 페이지
				.loginProcessingUrl("/loginok") //로그인 처리 URL(action)
		);
		
		
		//예외처리(401, 403)
		http.exceptionHandling(e -> e
				.authenticationEntryPoint((request, response, accessDeniedException) -> {
					// 401(Unauthroized): 인증 실패
					// - 익명 사용자가 인증 사용자 URL에 접속
					response.sendRedirect("/login");
				})
				.accessDeniedHandler((request, response, accessDeniedException) -> {
					// 403(Forbidden): 허가 실패
					// - 인증은 했지만 권한(Role)이 없어서 발생
					response.sendRedirect("/denied");
				})
		);
		
		
		return http.build();
	}
	
	@Bean
	BCryptPasswordEncoder bCryptPasswordEncoder() {
		
		return new BCryptPasswordEncoder();
	}
	
	/*
	@Bean
	UserDetailsService userDetailService(BCryptPasswordEncoder bCryptPasswordEncoder) {
		
		UserDetails dog = User.builder()
							.username("dog")
							.password(bCryptPasswordEncoder.encode("1111"))
							.roles("MEMBER")
							.build();
		
		UserDetails tiger = User.builder()
							.username("tiger")
							.password(bCryptPasswordEncoder.encode("1111"))
							.roles("ADMIN", "MEMBER")
							.build();
		
		//인메모리
		return new InMemoryUserDetailsManager(dog, tiger);
	}
	*/
	
}














