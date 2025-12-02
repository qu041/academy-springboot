package com.test.k8s.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MainController {

	@GetMapping("/")
	public String index() {
		
		return "Hostname: "+ System.getenv("HOSTNAME");
	}
	//오토 스케일링
	@GetMapping("/work")
	public String work() {
		
		double x = 0.000001;
		
		//cpu 부하를 주기
		for (int i = 0; i<10000000; i++) {
			x += Math.sqrt(x); 
		}
		
		return "Working..";
	}
	
	
}
