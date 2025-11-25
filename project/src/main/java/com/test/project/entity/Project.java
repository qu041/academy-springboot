package com.test.project.entity;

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
@NoArgsConstructor
@AllArgsConstructor
@Table(name ="tblProject")
public class Project {
	
	@Id
	@SequenceGenerator(name="seqProjectGen", allocationSize=1, sequenceName = "seqProject")
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqProjectGen")
	private Long seq;
	
	private String data;
	
	private Integer num;

	

}
