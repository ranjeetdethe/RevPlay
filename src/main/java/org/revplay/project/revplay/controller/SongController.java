package org.revplay.project.revplay.controller;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.MessageResponse;
import org.revplay.project.revplay.dto.response.SongResponse;
import org.revplay.project.revplay.model.User;
import org.revplay.project.revplay.repository.UserRepository;
import org.revplay.project.revplay.service.SongService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

/**
 * Song REST Controller
 * Handles song CRUD operations and queries
 */
@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class SongController {

    private final SongService songService;
    private final UserRepository userRepository;
    private final org.revplay.project.revplay.service.HistoryService historyService;

    private final org.revplay.project.revplay.service.FileStorageService fileStorageService;

    @GetMapping
    public ResponseEntity<List<SongResponse>> getAllSongs(Authentication authentication) {
        Long currentUserId = getCurrentUserId(authentication);
        List<SongResponse> songs = songService.getAllPublicSongs(currentUserId);
        return ResponseEntity.ok(songs);
    }

    /**
     * GET /api/songs/{id}
     * Get song details
     */
    @GetMapping("/{id}")
    public ResponseEntity<SongResponse> getSongById(@PathVariable Long id, Authentication authentication) {
        Long currentUserId = getCurrentUserId(authentication);
        SongResponse song = songService.getSongById(id, currentUserId);
        return ResponseEntity.ok(song);
    }

    /**
     * GET /api/songs/{id}/stream
     * Stream song audio
     */
    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamSong(@PathVariable Long id) {
        // Get song details to find file path
        SongResponse song = songService.getSongById(id, null);
        String audioUrl = song.getAudioUrl();

        // Remove /uploads/ prefix to get relative path
        String fileName = audioUrl.replace("/uploads/", "");

        Resource resource = fileStorageService.loadFileAsResource(fileName);

        // Determine content type
        String contentType = "audio/mpeg"; // Default
        if (fileName.endsWith(".wav")) {
            contentType = "audio/wav";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(resource);
    }

    /**
     * GET /api/songs/search
     * Search songs by keyword
     */
    @GetMapping("/search")
    public ResponseEntity<List<SongResponse>> searchSongs(
            @RequestParam String q,
            Authentication authentication) {
        Long currentUserId = getCurrentUserId(authentication);
        List<SongResponse> songs = songService.searchSongs(q, currentUserId);
        return ResponseEntity.ok(songs);
    }

    /**
     * GET /api/songs/genre/{genre}
     * Filter songs by genre
     */
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<SongResponse>> getSongsByGenre(
            @PathVariable String genre,
            Authentication authentication) {
        Long currentUserId = getCurrentUserId(authentication);
        List<SongResponse> songs = songService.getSongsByGenre(genre, currentUserId);
        return ResponseEntity.ok(songs);
    }

    /**
     * GET /api/songs/artist/{artistId}
     * Get songs by artist
     */
    @GetMapping("/artist/{artistId}")
    public ResponseEntity<List<SongResponse>> getSongsByArtist(
            @PathVariable Long artistId,
            Authentication authentication) {
        Long currentUserId = getCurrentUserId(authentication);
        List<SongResponse> songs = songService.getSongsByArtist(artistId, currentUserId);
        return ResponseEntity.ok(songs);
    }

    /**
     * POST /api/songs
     * Upload a new song (Artists only)
     */
    @PostMapping
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<?> uploadSong(
            @RequestParam("title") String title,
            @RequestParam("genre") String genre,
            @RequestParam("duration") Integer duration,
            @RequestParam("audioFile") MultipartFile audioFile,
            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
            @RequestParam(value = "albumId", required = false) Long albumId,
            @RequestParam(value = "isPublic", required = false, defaultValue = "true") Boolean isPublic,
            Authentication authentication) {

        try {
            String username = authentication.getName();
            SongResponse response = songService.uploadSong(
                    title, genre, duration, audioFile, coverImage, albumId, isPublic, username);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error uploading song: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/songs/{id}
     * Update song (Artists only, own songs)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<?> updateSong(
            @PathVariable Long id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Boolean isPublic,
            @RequestParam(required = false) Long albumId,
            Authentication authentication) {

        try {
            String username = authentication.getName();
            SongResponse response = songService.updateSong(id, title, genre, isPublic, albumId, username);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error updating song: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/songs/{id}
     * Delete song (Artists only, own songs)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public ResponseEntity<?> deleteSong(@PathVariable Long id, Authentication authentication) {
        try {
            String username = authentication.getName();
            songService.deleteSong(id, username);
            return ResponseEntity.ok(new MessageResponse("Song deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error deleting song: " + e.getMessage()));
        }
    }

    /**
     * POST /api/songs/{id}/play
     * Increment play count
     */
    @PostMapping("/{id}/play")
    public ResponseEntity<?> playSong(@PathVariable Long id, Authentication authentication) {
        try {
            songService.incrementPlayCount(id);

            if (authentication != null && authentication.isAuthenticated()) {
                historyService.recordPlay(id, authentication.getName());
            }

            return ResponseEntity.ok(new MessageResponse("Play count updated"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    /**
     * Helper method to get current user ID
     */
    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .map(User::getId)
                .orElse(null);
    }
}
