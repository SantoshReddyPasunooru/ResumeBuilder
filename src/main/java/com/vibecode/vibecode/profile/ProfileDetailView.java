package com.vibecode.vibecode.profile;

// Beginner note: this is a lightweight view of a profile without the resume bytes.
public record ProfileDetailView(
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
        Long userId
) {}
