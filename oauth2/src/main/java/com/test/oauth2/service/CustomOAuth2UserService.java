package com.test.oauth2.service;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.test.oauth2.dto.CustomOAuth2User;
import com.test.oauth2.dto.GoogleResponse;
import com.test.oauth2.dto.UserDTO;

@Service
//@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
	
	//private final UserRepository repo;
	
	//
	
	//리소스 서버(구글)로부터 받아온 개인정보 > 인증객체
	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		// TODO Auto-generated method stub
		
		OAuth2User oAuth2User = super.loadUser(userRequest);
		System.out.println("구글로부터 받아온 개인정보>>>>" + oAuth2User);
		//구글로부터 받아온 개인정보>>>>Name: [116275341882841695677], Granted Authorities: [[OAUTH2_USER, SCOPE_https://www.googleapis.com/auth/userinfo.email, SCOPE_https://www.googleapis.com/auth/userinfo.profile, SCOPE_openid]], User Attributes: [{sub=116275341882841695677, name=guyun, given_name=guyun, picture=https://lh3.googleusercontent.com/a/ACg8ocKBhQyi7Xv2XgxjRkGgSsnVchuzkngpNJ8io4TZ0OYJO7d0bU4=s96-c, email=aprilfoolgy.0609@gmail.com, email_verified=true}]
		
		
		//구글 개인정보 > 파싱
		GoogleResponse oauth2Response = new GoogleResponse(oAuth2User.getAttributes());
		
		//- google hong
		//- naver hong
		String username = oauth2Response.getProvider() + " " + oauth2Response.getProviderId();
		
		System.out.println("username >>>>" + username);
		
		UserDTO userDTO = UserDTO.builder()
							.username(username)
							.name(oauth2Response.getName())
							.role("ROLE_MEMBER")
							.email(oauth2Response.getEmail())
							.provider(oauth2Response.getProvider())
							.providerId(oauth2Response.getProviderId())
							.build();
		
		
		return new CustomOAuth2User(userDTO);
	}

}
