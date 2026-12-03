package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.model.Roadmap;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/roadmap")
public class RoadmapController {


    @GetMapping("/{role}")
    public Roadmap getRoadmap(
            @PathVariable String role){

        Roadmap roadmap = new Roadmap();

        roadmap.setRole(role);

        roadmap.setSkills(
                "Java, Spring Boot, React, SQL, Docker, AWS"
        );

        return roadmap;
    }

}