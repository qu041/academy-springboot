package com.test.jsp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TestContoroller {
	
	@GetMapping("/test.do")
	public String test() {
		
		//ViewResolver(servlet-context.xml)
		//- "/WEB-INF/views/"
		//- ".jsp"
		return "test";
	}
}
