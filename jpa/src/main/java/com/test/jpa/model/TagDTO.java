package com.test.jpa.model;

import com.test.jpa.entity.Tag;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagDTO {
	
	private Long seq;
	private String tag;
	
	public Tag toEntity() {
		
		return Tag.builder()
					.seq(this.seq)
					.tag(this.tag)
					.build();
	}

}
