package org.revplay.project.revplay.controller;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.MessageResponse;
import org.revplay.project.revplay.dto.response.SongResponse;
import org.revplay.project.revplay.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/toggle/{songId}")
    public ResponseEntity<?> toggleFavorite(@PathVariable Long songId, Authentication authentication) {
        String username = authentication.getName();
        favoriteService.toggleFavorite(songId, username);
        return ResponseEntity.ok(new MessageResponse("Favorite toggled successfully"));
    }

    @GetMapping
    public ResponseEntity<List<SongResponse>> getUserFavorites(Authentication authentication) {
        String username = authentication.getName();
        List<SongResponse> favorites = favoriteService.getUserFavorites(username);
        return ResponseEntity.ok(favorites);
    }
}
