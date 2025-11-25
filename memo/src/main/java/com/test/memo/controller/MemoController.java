package com.test.memo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MemoController {
	
	@GetMapping("/")
	public String index() {
		return "index";
	}

}
