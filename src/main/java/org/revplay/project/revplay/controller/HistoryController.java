package org.revplay.project.revplay.controller;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.SongResponse;
import org.revplay.project.revplay.service.HistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping
    public ResponseEntity<List<SongResponse>> getUserHistory(Authentication authentication) {
        String username = authentication.getName();
        List<SongResponse> history = historyService.getUserHistory(username);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/add")
    public ResponseEntity<org.revplay.project.revplay.dto.response.MessageResponse> addToHistory(
            @RequestParam Long songId, Authentication authentication) {
        String username = authentication.getName();
        historyService.recordPlay(songId, username);
        return ResponseEntity.ok(new org.revplay.project.revplay.dto.response.MessageResponse("Recorded play"));
    }

    @DeleteMapping
    public ResponseEntity<org.revplay.project.revplay.dto.response.MessageResponse> clearHistory(
            Authentication authentication) {
        String username = authentication.getName();
        historyService.clearHistory(username);
        return ResponseEntity
                .ok(new org.revplay.project.revplay.dto.response.MessageResponse("History cleared successfully"));
    }
}
