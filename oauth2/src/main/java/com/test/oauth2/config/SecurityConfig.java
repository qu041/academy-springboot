package com.test.oauth2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.test.oauth2.service.CustomOAuth2UserService;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
	
	private final CustomOAuth2UserService customOAuth2UserService;
	private final CustomOAuth2LoginSuccessHandler customOAuth2LoginSuccessHandler;
	
	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
				
		//CSRF 비활성
		http.csrf(auth -> auth.disable());
		
		//Form Login > 사용안함
		http.formLogin(auth -> auth.disable());
		
		//기본인증
		http.httpBasic(auth -> auth.disable());
		
		//허가 URL
		http.authorizeHttpRequests(auth -> auth
					.requestMatchers("/","/login/**", "/oauth2/**").permitAll()
					.anyRequest().authenticated()
				);
		
        //OAuth2
        http.oauth2Login(auth -> auth
                .loginPage("/login")
                .userInfoEndpoint(config -> config.userService(customOAuth2UserService))
        );
        
        //회원 정보 확인 >  DB 추가 입력
        http.oauth2Login(auth -> auth
        			.successHandler(customOAuth2LoginSuccessHandler)
        		);
        
        //로그아웃 추가
        http.logout(auth -> auth
        			.logoutUrl("/logout")
        			.logoutSuccessUrl("/")
        			.invalidateHttpSession(true)
        			.deleteCookies("JSESSIONID")
        		);
		
		return http.build();
	}
}