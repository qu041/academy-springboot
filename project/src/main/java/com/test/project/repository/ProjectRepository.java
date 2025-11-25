package com.test.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.test.project.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
	
	

}
