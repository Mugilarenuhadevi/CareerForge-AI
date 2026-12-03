package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.model.CareerRoadmap;
import com.mugila.ai_resume_screening_system.repository.CareerRoadmapRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CareerRoadmapService {

    @Autowired
    private CareerRoadmapRepository repository;

    @Autowired
    private OllamaService ollamaService;

    public CareerRoadmap generateRoadmap(String skills, String ownerEmail){

        if (skills == null || skills.isBlank()) {
            throw new IllegalArgumentException("Skills are required");
        }

        CareerRoadmap roadmap = new CareerRoadmap();

        roadmap.setOwnerEmail(ownerEmail);

        roadmap.setSkills(skills.length() > 1000 ? skills.substring(0, 1000) : skills);

        String prompt = """
You are an Expert Software Career Mentor.

A student knows these skills:

%s

Generate a career roadmap.

Return ONLY in this format.

DAY30:
<30 day roadmap>

DAY60:
<60 day roadmap>

DAY90:
<90 day roadmap>

PROJECTS:
<Recommended Projects>

COURSES:
<Recommended Courses>

CERTIFICATIONS:
<Recommended Certifications>

Do not return anything else.
""".formatted(skills);

        String aiResponse = ollamaService.askAI(prompt);

        System.out.println(aiResponse);

        roadmap.setDay30Plan(
                extract(aiResponse,"DAY30:","DAY60:")
        );

        roadmap.setDay60Plan(
                extract(aiResponse,"DAY60:","DAY90:")
        );

        roadmap.setDay90Plan(
                extract(aiResponse,"DAY90:","PROJECTS:")
        );

        roadmap.setRecommendedProjects(
                extract(aiResponse,"PROJECTS:","COURSES:")
        );

        roadmap.setRecommendedCourses(
                extract(aiResponse,"COURSES:","CERTIFICATIONS:")
        );

        roadmap.setCertifications(
                extract(aiResponse,"CERTIFICATIONS:",null)
        );

        return repository.save(roadmap);

    }

    private String extract(String text,String start,String end){

        int startIndex=text.indexOf(start);

        if(startIndex==-1)
            return "";

        startIndex+=start.length();

        if(end==null){

            return text.substring(startIndex).trim();

        }

        int endIndex=text.indexOf(end,startIndex);

        if(endIndex==-1){

            return text.substring(startIndex).trim();

        }

        return text.substring(startIndex,endIndex).trim();

    }

}