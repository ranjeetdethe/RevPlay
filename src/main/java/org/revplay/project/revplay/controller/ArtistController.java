package org.revplay.project.revplay.controller;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.AlbumResponse;
import org.revplay.project.revplay.dto.response.ArtistProfileResponse;

import org.revplay.project.revplay.service.ArtistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping("/{id}")
    public ResponseEntity<ArtistProfileResponse> getArtistProfile(@PathVariable Long id) {
        ArtistProfileResponse profile = artistService.getArtistProfile(id);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<ArtistProfileResponse> getCurrentArtistProfile(Authentication authentication) {
        ArtistProfileResponse profile = artistService.getArtistProfileByUsername(authentication.getName());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<ArtistProfileResponse> updateProfile(
            @RequestParam(required = false) String stageName,
            @RequestParam(required = false) String bio,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String socialLinks,
            @RequestParam(required = false) MultipartFile profilePicture,
            @RequestParam(required = false) MultipartFile bannerImage,
            Authentication authentication) {

        String username = authentication.getName();
        ArtistProfileResponse response = artistService.updateProfile(username, stageName, bio, genre, socialLinks,
                profilePicture, bannerImage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<org.revplay.project.revplay.dto.response.AnalyticsDataResponse> getArtistAnalytics(
            Authentication authentication) {
        String username = authentication.getName();
        org.revplay.project.revplay.dto.response.AnalyticsDataResponse response = artistService
                .getArtistAnalytics(username);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/albums")
    public ResponseEntity<List<AlbumResponse>> getArtistAlbums(@PathVariable Long id) {
        List<AlbumResponse> albums = artistService.getArtistAlbums(id);
        return ResponseEntity.ok(albums);
    }
}
