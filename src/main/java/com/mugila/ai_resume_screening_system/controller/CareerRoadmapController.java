package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.model.CareerRoadmap;
import com.mugila.ai_resume_screening_system.repository.CareerRoadmapRepository;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.CareerRoadmapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/roadmap")
@CrossOrigin(origins = "*")
public class CareerRoadmapController {

    @Autowired
    private CareerRoadmapService careerRoadmapService;

    @Autowired
    private CareerRoadmapRepository careerRoadmapRepository;

    @Autowired
    private CurrentUser currentUser;

    @PostMapping("/generate")
    public CareerRoadmap generateRoadmap(
            @RequestParam("skills") String skills,
            Authentication authentication) {

        return careerRoadmapService.generateRoadmap(
                skills, currentUser.email(authentication));
    }

    // Latest roadmap of the logged-in user.
    // A fixed path wins over RoadmapController's "/roadmap/{role}".
    @GetMapping("/latest")
    public ResponseEntity<CareerRoadmap> latest(
            Authentication authentication) {

        CareerRoadmap roadmap =
                careerRoadmapRepository.findTopByOwnerEmailOrderByIdDesc(
                        currentUser.email(authentication));

        if (roadmap == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(roadmap);
    }
}
