package com.vibecode.vibecode.profile;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    // Beginner note: find a profile that belongs to a specific user.
    Optional<Profile> findByUserId(Long userId);

    // Beginner note: this query only fetches the profile id (not the resume file).
    @Query("select p.id from Profile p where p.userId = :userId")
    Optional<Long> findProfileIdByUserId(@Param("userId") Long userId);

    // Beginner note: this query fetches profile details without the resume bytes.
    @Query("""
            select new com.vibecode.vibecode.profile.ProfileDetailView(
                p.id,
                p.firstName,
                p.lastName,
                p.gender,
                p.streetAddress,
                p.city,
                p.state,
                p.country,
                p.race,
                p.disabledStatus,
                p.protectedVeteranStatus,
                p.resumeFileName,
                p.resumeContentType,
                p.userId
            )
            from Profile p
            where p.id = :id
            """)
    Optional<ProfileDetailView> findDetailById(@Param("id") Long id);

    // Beginner note: this query fetches profile details for the logged-in user.
    @Query("""
            select new com.vibecode.vibecode.profile.ProfileDetailView(
                p.id,
                p.firstName,
                p.lastName,
                p.gender,
                p.streetAddress,
                p.city,
                p.state,
                p.country,
                p.race,
                p.disabledStatus,
                p.protectedVeteranStatus,
                p.resumeFileName,
                p.resumeContentType,
                p.userId
            )
            from Profile p
            where p.userId = :userId
            """)
    Optional<ProfileDetailView> findDetailByUserId(@Param("userId") Long userId);
}
