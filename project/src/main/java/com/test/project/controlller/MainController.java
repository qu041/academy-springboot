package com.test.project.controlller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.test.project.entity.Project;
import com.test.project.repository.ProjectRepository;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MainController {

	private final ProjectRepository repo;
	
	
	@GetMapping("/")
	private String list(Model model) {
		
		List<Project> list = repo.findAll();
		
		model.addAttribute("list",list);
		
		return "list";
	}
	

}
