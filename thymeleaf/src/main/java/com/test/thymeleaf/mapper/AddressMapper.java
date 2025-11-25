package com.test.thymeleaf.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.test.thymeleaf.dto.AddressDTO;

@Mapper
public interface AddressMapper {

	AddressDTO get(int seq);

	List<String> names();

	List<AddressDTO> list();

	
	
	

}
