package com.vibecode.vibecode.profile;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/profiles")
// Beginner note: allow the frontend (on any localhost port) to call these APIs with cookies.
@CrossOrigin(originPatterns = "http://localhost:*", allowCredentials = "true")
public class ProfileController {
    private final ProfileRepository profileRepository;

    public ProfileController(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileResponse> createProfile(
            @RequestPart("profile") ProfileRequest request,
            @RequestPart("resume") MultipartFile resume,
            HttpSession session
    ) throws IOException {
        // Beginner note: we store the userId in the session after login.
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ProfileResponse(null, false, "Please log in first."));
        }

        // Beginner note: only check the profile id so we do not load the resume file.
        Optional<Long> existingProfileId = profileRepository.findProfileIdByUserId(userId);
        if (existingProfileId.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ProfileResponse(existingProfileId.get(), false, "Profile already exists."));
        }

        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setFirstName(request.firstName());
        profile.setLastName(request.lastName());
        profile.setGender(request.gender());
        profile.setStreetAddress(request.streetAddress());
        profile.setCity(request.city());
        profile.setState(request.state());
        profile.setCountry(request.country());
        profile.setRace(request.race());
        profile.setDisabledStatus(request.disabled());
        profile.setProtectedVeteranStatus(request.protectedVeteran());

        if (resume != null && !resume.isEmpty()) {
            profile.setResumeFileName(resume.getOriginalFilename());
            profile.setResumeContentType(resume.getContentType());
            profile.setResumeData(resume.getBytes());
        }

        Profile saved = profileRepository.save(profile);
        return ResponseEntity.ok(new ProfileResponse(saved.getId(), true, "Profile saved."));
    }

    @GetMapping("/{id}/resume")
    @Transactional
    public ResponseEntity<byte[]> downloadResume(@PathVariable("id") Long id, HttpSession session) {
        Optional<Profile> profile = profileRepository.findById(id);
        if (profile.isEmpty() || profile.get().getResumeData() == null) {
            return ResponseEntity.notFound().build();
        }

        Profile existing = profile.get();
        // Beginner note: only the owner of the profile can download the resume.
        Long userId = (Long) session.getAttribute("userId");
        // Beginner note: Profile is a class, so we use getUserId().
        if (userId == null || !userId.equals(existing.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        existing.getResumeContentType() == null
                                ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                                : existing.getResumeContentType()
                ))
                .header("Content-Disposition",
                        "inline; filename=\"" + (existing.getResumeFileName() == null
                                ? "resume"
                                : existing.getResumeFileName()) + "\"")
                .body(existing.getResumeData());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileDetailResponse> getProfile(@PathVariable("id") Long id, HttpSession session) {
        Optional<ProfileDetailView> profile = profileRepository.findDetailById(id);
        if (profile.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ProfileDetailView existing = profile.get();
        // Beginner note: only the owner of the profile can view the details.
        Long userId = (Long) session.getAttribute("userId");
        // Beginner note: ProfileDetailView is a record, so we use userId() (not getUserId()).
        if (userId == null || !userId.equals(existing.userId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        String resumeUrl = existing.resumeFileName() == null ? null : "/api/profiles/" + existing.id() + "/resume";
        ProfileDetailResponse response = new ProfileDetailResponse(
                existing.id(),
                existing.firstName(),
                existing.lastName(),
                existing.gender(),
                existing.streetAddress(),
                existing.city(),
                existing.state(),
                existing.country(),
                existing.race(),
                existing.disabledStatus(),
                existing.protectedVeteranStatus(),
                existing.resumeFileName(),
                existing.resumeContentType(),
                resumeUrl
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileDetailResponse> getMyProfile(HttpSession session) {
        // Beginner note: read the userId from the session to find their profile.
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<ProfileDetailView> profile = profileRepository.findDetailByUserId(userId);
        if (profile.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ProfileDetailView existing = profile.get();
        String resumeUrl = existing.resumeFileName() == null ? null : "/api/profiles/" + existing.id() + "/resume";
        ProfileDetailResponse response = new ProfileDetailResponse(
                existing.id(),
                existing.firstName(),
                existing.lastName(),
                existing.gender(),
                existing.streetAddress(),
                existing.city(),
                existing.state(),
                existing.country(),
                existing.race(),
                existing.disabledStatus(),
                existing.protectedVeteranStatus(),
                existing.resumeFileName(),
                existing.resumeContentType(),
                resumeUrl
        );
        return ResponseEntity.ok(response);
    }

    public record ProfileResponse(Long id, boolean created, String message) {}

    public record ProfileDetailResponse(
            Long id,
            String firstName,
            String lastName,
            String gender,
            String streetAddress,
            String city,
            String state,
            String country,
            String race,
            String disabledStatus,
            String protectedVeteranStatus,
            String resumeFileName,
            String resumeContentType,
            String resumeUrl
    ) {}
}
