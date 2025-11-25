package com.test.oauth2.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Getter
@ToString
@Builder
@Table(name ="tblUser")
@NoArgsConstructor
@AllArgsConstructor
public class User {
	
	@Id
	@SequenceGenerator(name="seqUserGen", allocationSize=1, sequenceName = "seqUser")
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqUserGen")
	private Long seq;
	private String username;
	private String name;
	private String email;
	private String role;
	private String provider; //google,naver,kakao
	private String providerId; //회사마다 제공하는 아이디

}
