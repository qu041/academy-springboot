package com.test.oauth2.config;

import java.io.IOException;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.test.oauth2.dto.CustomOAuth2User;
import com.test.oauth2.entity.User;
import com.test.oauth2.repository.UserRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CustomOAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {
	
	private final UserRepository repo;
	
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
				
		 	CustomOAuth2User customOAuth2User = (CustomOAuth2User)authentication.getPrincipal();
		 	
		 	String username = customOAuth2User.getUsername();
		 	
		 	Optional<User> user = repo.findByUsername(username);
		 	
		 	if (user.isPresent()) {
		 		//이미등록된사람
		 		response.sendRedirect("/");
		 	} else {
		 		//처음온사람 > 추가 정보 입력 페이지
		 		 response.sendRedirect("/join");
		 	}
		 	
	
	}
		
	

}
