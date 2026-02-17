package org.revplay.project.revplay.controller;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.AlbumResponse;
import org.revplay.project.revplay.dto.response.MessageResponse;
import org.revplay.project.revplay.service.ArtistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/albums")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class AlbumController {

    private final ArtistService artistService;

    @PostMapping
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<AlbumResponse> createAlbum(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer releaseYear,
            @RequestParam(required = false) MultipartFile coverImage,
            Authentication authentication) {

        String username = authentication.getName();
        AlbumResponse response = artistService.createAlbum(name, description, releaseYear, coverImage, username);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<AlbumResponse> updateAlbum(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer releaseYear,
            @RequestParam(required = false) MultipartFile coverImage,
            Authentication authentication) {

        String username = authentication.getName();
        AlbumResponse response = artistService.updateAlbum(id, name, description, releaseYear, coverImage, username);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<MessageResponse> deleteAlbum(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        artistService.deleteAlbum(id, username);
        return ResponseEntity.ok(new MessageResponse("Album deleted successfully"));
    }
}
