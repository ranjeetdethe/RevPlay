package org.revplay.project.revplay.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.request.PlaylistRequest;
import org.revplay.project.revplay.dto.response.MessageResponse;
import org.revplay.project.revplay.dto.response.PlaylistResponse;
import org.revplay.project.revplay.service.PlaylistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class PlaylistController {

    private final PlaylistService playlistService;

    @PostMapping
    public ResponseEntity<PlaylistResponse> createPlaylist(@Valid @RequestBody PlaylistRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        PlaylistResponse response = playlistService.createPlaylist(request, username);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PlaylistResponse>> getUserPlaylists(Authentication authentication) {
        String username = authentication.getName();
        List<PlaylistResponse> playlists = playlistService.getUserPlaylists(username);
        return ResponseEntity.ok(playlists);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponse> getPlaylistById(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        PlaylistResponse response = playlistService.getPlaylistById(id, username);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/songs")
    public ResponseEntity<PlaylistResponse> addSongToPlaylist(
            @PathVariable Long id,
            @RequestParam Long songId,
            Authentication authentication) {
        String username = authentication.getName();
        PlaylistResponse response = playlistService.addSongToPlaylist(id, songId, username);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<MessageResponse> removeSongFromPlaylist(
            @PathVariable Long id,
            @PathVariable Long songId,
            Authentication authentication) {
        String username = authentication.getName();
        playlistService.removeSongFromPlaylist(id, songId, username);
        return ResponseEntity.ok(new MessageResponse("Song removed from playlist"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deletePlaylist(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        playlistService.deletePlaylist(id, username);
        return ResponseEntity.ok(new MessageResponse("Playlist deleted successfully"));
    }

    @PostMapping("/{id}/follow")
    public ResponseEntity<MessageResponse> followPlaylist(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        playlistService.followPlaylist(id, username);
        return ResponseEntity.ok(new MessageResponse("Playlist followed successfully"));
    }

    @DeleteMapping("/{id}/follow")
    public ResponseEntity<MessageResponse> unfollowPlaylist(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        playlistService.unfollowPlaylist(id, username);
        return ResponseEntity.ok(new MessageResponse("Playlist unfollowed successfully"));
    }

    @GetMapping("/followed")
    public ResponseEntity<List<PlaylistResponse>> getFollowedPlaylists(Authentication authentication) {
        String username = authentication.getName();
        List<PlaylistResponse> playlists = playlistService.getFollowedPlaylists(username);
        return ResponseEntity.ok(playlists);
    }

    @PutMapping("/{id}/songs/reorder")
    public ResponseEntity<MessageResponse> reorderPlaylist(@PathVariable Long id, @RequestBody List<Long> songIds,
            Authentication authentication) {
        String username = authentication.getName();
        playlistService.reorderPlaylist(id, songIds, username);
        return ResponseEntity.ok(new MessageResponse("Playlist reordered successfully"));
    }
}
