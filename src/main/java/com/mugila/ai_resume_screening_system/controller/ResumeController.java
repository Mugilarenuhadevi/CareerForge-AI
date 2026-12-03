package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.Resume;
import com.mugila.ai_resume_screening_system.repository.ResumeRepository;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.RecruiterService;
import com.mugila.ai_resume_screening_system.service.ResumeAnalysisService;
import com.mugila.ai_resume_screening_system.service.ResumeService;
import com.mugila.ai_resume_screening_system.service.SkillGapService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/*
 * Access rules
 *   upload / latest / save          : any logged-in user (own data only)
 *   update / delete                 : the owner (or ADMIN)
 *   skill-gap / decision / analyze  : the owner, or HR / ADMIN
 *   all / ranking                   : HR / ADMIN (SecurityConfig)
 */
@RestController
@RequestMapping("/resume")
@CrossOrigin(origins = "*")
public class ResumeController {

    private static final Logger log =
            LoggerFactory.getLogger(ResumeController.class);

    private final ResumeService resumeService;
    private final ResumeRepository resumeRepository;
    private final SkillGapService skillGapService;
    private final RecruiterService recruiterService;
    private final ResumeAnalysisService resumeAnalysisService;
    private final CurrentUser currentUser;

    public ResumeController(
            ResumeService resumeService,
            ResumeRepository resumeRepository,
            SkillGapService skillGapService,
            RecruiterService recruiterService,
            ResumeAnalysisService resumeAnalysisService,
            CurrentUser currentUser) {

        this.resumeService = resumeService;
        this.resumeRepository = resumeRepository;
        this.skillGapService = skillGapService;
        this.recruiterService = recruiterService;
        this.resumeAnalysisService = resumeAnalysisService;
        this.currentUser = currentUser;
    }


    // =====================================================
    // UPLOAD RESUME (PDF)
    // =====================================================

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws Exception {

        User owner = currentUser.user(authentication);

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a Resume PDF.");
        }

        // Only the bare file name, never a path sent by the client
        String originalFileName = "resume.pdf";

        if (file.getOriginalFilename() != null
                && !file.getOriginalFilename().isBlank()) {

            originalFileName = Paths.get(file.getOriginalFilename())
                    .getFileName().toString();
        }

        if (!originalFileName.toLowerCase().endsWith(".pdf")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF resumes are allowed.");
        }

        // A real PDF starts with "%PDF-"
        byte[] content = file.getBytes();

        if (content.length < 5
                || !new String(content, 0, 5, StandardCharsets.ISO_8859_1)
                .equals("%PDF-")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This file is not a valid PDF.");
        }

        String uploadDir =
                System.getProperty("user.dir")
                        + File.separator
                        + "uploads"
                        + File.separator;

        File directory = new File(uploadDir);

        if (!directory.exists() && !directory.mkdirs()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to create upload directory.");
        }

        // Server-generated name: no collisions, no path tricks
        String storedName = UUID.randomUUID() + ".pdf";
        String filePath = uploadDir + storedName;

        file.transferTo(new File(filePath));

        String resumeText = resumeService.extractText(filePath);

        if (resumeText == null || resumeText.trim().isEmpty()) {
            new File(filePath).delete();

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to extract text from this PDF. "
                            + "Please upload a text-based PDF resume.");
        }

        List<String> extractedSkills =
                resumeService.extractSkills(resumeText);

        int score = resumeService.calculateScore(resumeText);

        List<String> missingSkills =
                skillGapService.findMissingSkills(extractedSkills);

        String suggestions =
                resumeService.generateSuggestions(missingSkills);

        Resume resume = new Resume();
        resume.setOwnerEmail(owner.getEmail());
        resume.setName(owner.getName());
        resume.setEmail(owner.getEmail());
        resume.setResumeFileName(originalFileName);
        resume.setFilePath(filePath);
        resume.setSkills(String.join(", ", extractedSkills));
        resume.setScore(score);
        resume.setMissingSkills(String.join(", ", missingSkills));
        resume.setSuggestions(suggestions);

        Resume savedResume = resumeRepository.save(resume);

        // Log ids and numbers only - never the resume text
        log.info("Resume {} uploaded by {} (score {}, {} skills)",
                savedResume.getId(), owner.getEmail(),
                score, extractedSkills.size());

        return ResponseEntity.ok(savedResume);
    }


    // =====================================================
    // LATEST RESUME OF THE LOGGED-IN USER
    // =====================================================

    @GetMapping("/latest")
    public ResponseEntity<?> getLatestResume(
            Authentication authentication) {

        Resume resume =
                resumeRepository.findTopByOwnerEmailOrderByIdDesc(
                        currentUser.email(authentication));

        if (resume == null) {
            return ResponseEntity.noContent().build();
        }

        resumeService.prepareResumeAnalysis(resume);

        return ResponseEntity.ok(resume);
    }


    // =====================================================
    // SAVE / UPDATE / DELETE
    // =====================================================

    @PostMapping("/save")
    public Resume saveResume(
            @RequestBody Resume resume,
            Authentication authentication) {

        User owner = currentUser.user(authentication);

        resume.setId(null);                       // always a new record
        resume.setOwnerEmail(owner.getEmail());   // always the caller

        return resumeService.saveResume(resume);
    }

    @PutMapping("/update/{id}")
    public Resume updateResume(
            @PathVariable Long id,
            @RequestBody Resume resume,
            Authentication authentication) {

        loadAuthorized(id, authentication, false);

        return resumeService.updateResume(id, resume);
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, String> deleteResume(
            @PathVariable Long id,
            Authentication authentication) {

        loadAuthorized(id, authentication, false);

        resumeService.deleteResume(id);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Deleted Successfully");

        return response;
    }


    // =====================================================
    // HR / ADMIN LISTS (role enforced in SecurityConfig)
    // =====================================================

    @GetMapping("/all")
    public List<Resume> getAllResumes() {
        return resumeService.getAllResumes();
    }

    @GetMapping("/ranking")
    public List<Resume> getRanking() {
        return resumeService.getRankedResumes();
    }


    // =====================================================
    // SCORE OF A SKILL LIST
    // =====================================================

    @GetMapping("/score")
    public int getScore(
            @RequestParam String skills) {

        return resumeService.calculateScore(skills);
    }


    // =====================================================
    // PER-RESUME ANALYSIS  (owner, or HR / ADMIN)
    // =====================================================

    @GetMapping("/skill-gap/{id}")
    public ResponseEntity<List<String>> getSkillGap(
            @PathVariable Long id,
            Authentication authentication) {

        Resume resume = loadAuthorized(id, authentication, true);

        if (resume.getMissingSkills() != null
                && !resume.getMissingSkills().isBlank()) {

            return ResponseEntity.ok(splitList(resume.getMissingSkills()));
        }

        List<String> resumeSkills = splitList(resume.getSkills());

        return ResponseEntity.ok(
                skillGapService.findMissingSkills(resumeSkills));
    }

    @GetMapping("/decision/{id}")
    public ResponseEntity<String> getRecruiterDecision(
            @PathVariable Long id,
            Authentication authentication) {

        Resume resume = loadAuthorized(id, authentication, true);

        int score = resume.getScore() == null ? 0 : resume.getScore();

        return ResponseEntity.ok(recruiterService.getDecision(score));
    }

    /** Returns the text extracted from the PDF. */
    @GetMapping("/analyze/{id}")
    public ResponseEntity<String> analyzeResume(
            @PathVariable Long id,
            Authentication authentication) {

        loadAuthorized(id, authentication, true);

        return ResponseEntity.ok(resumeService.analyzeResume(id));
    }

    /** Ollama-based AI analysis of the resume (503 if Ollama is not running). */
    @GetMapping("/ai-analysis/{id}")
    public ResponseEntity<Map<String, String>> aiAnalysis(
            @PathVariable Long id,
            Authentication authentication) {

        Resume resume = loadAuthorized(id, authentication, true);

        String text = resumeService.extractText(resume.getFilePath());

        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "The resume file is no longer available. "
                            + "Please upload it again.");
        }

        String analysis = resumeAnalysisService.analyzeResume(text);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("analysis", analysis);

        return ResponseEntity.ok(response);
    }


    // =====================================================
    // HELPERS
    // =====================================================

    /**
     * Loads a resume and makes sure the caller may use it.
     * @param allowRecruiters true: HR/ADMIN may also read it
     *                        false: only the owner or ADMIN
     */
    private Resume loadAuthorized(
            Long id,
            Authentication authentication,
            boolean allowRecruiters) {

        Resume resume = resumeService.getResumeById(id);

        if (resume == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not found");
        }

        String email = currentUser.email(authentication);

        boolean owner = resume.getOwnerEmail() != null
                && resume.getOwnerEmail().equalsIgnoreCase(email);

        boolean allowed = owner
                || currentUser.hasRole(authentication, "ADMIN")
                || (allowRecruiters
                && currentUser.hasRole(authentication, "HR"));

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this resume.");
        }

        return resume;
    }

    private List<String> splitList(String value) {

        if (value == null || value.isBlank()) {
            return List.of();
        }

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
