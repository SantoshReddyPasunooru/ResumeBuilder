package com.vibecode.vibecode.profile;

public record ProfileRequest(
        String firstName,
        String lastName,
        String gender,
        String streetAddress,
        String city,
        String state,
        String country,
        String race,
        String disabled,
        String protectedVeteran
) {}
