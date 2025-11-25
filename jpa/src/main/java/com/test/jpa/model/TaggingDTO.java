package com.test.jpa.model;

import com.test.jpa.entity.Tagging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaggingDTO {
	
	private Long seq;
	private Long tagSeq;
	private Long boardSeq;
	
	public Tagging toEntity() {
		
		return Tagging.builder()
						.seq(this.seq)
						//.tag(this.tagSeq)
						//.board(this.boardSeq)
						.build();
		
	}

}
