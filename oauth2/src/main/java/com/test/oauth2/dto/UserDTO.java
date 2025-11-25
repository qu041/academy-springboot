package com.test.oauth2.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
	
	private Long seq;
	private String username;
	private String name;
	private String email;
	private String role;
	private String provider; //google,naver,kakao
	private String providerId; //회사마다 제공하는 아이디

}
