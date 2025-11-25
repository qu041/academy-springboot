package com.test.jpa.model;

import com.test.jpa.entity.UserInfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDTO {
	
		private String id;
		private Integer age;
		private String address;
		private String gender;
		
		private UserInfo toEntity() {
			
			return UserInfo.builder()
								.id(this.id)
								.age(this.age)
								.address(this.address)
								.gender(this.gender)
								.build();
			
			
		}

}
