package org.revplay.project.revplay.service;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.SongResponse;
import org.revplay.project.revplay.exception.ResourceNotFoundException;
import org.revplay.project.revplay.model.ListeningHistory;
import org.revplay.project.revplay.model.Song;
import org.revplay.project.revplay.model.User;
import org.revplay.project.revplay.repository.ListeningHistoryRepository;
import org.revplay.project.revplay.repository.SongRepository;
import org.revplay.project.revplay.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HistoryService {

        private final ListeningHistoryRepository historyRepository;
        private final UserRepository userRepository;
        private final SongRepository songRepository;

        @Transactional
        public void recordPlay(Long songId, String username) {
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Song song = songRepository.findById(songId)
                                .orElseThrow(() -> new ResourceNotFoundException("Song", "id", songId));

                ListeningHistory history = ListeningHistory.builder()
                                .user(user)
                                .song(song)
                                .playedAt(LocalDateTime.now())
                                .build();

                historyRepository.save(history);

                // Limit history to last 50 entries
                List<ListeningHistory> userHistory = historyRepository.findByUserIdOrderByPlayedAtDesc(user.getId());
                if (userHistory.size() > 50) {
                        List<ListeningHistory> toRemove = userHistory.subList(50, userHistory.size());
                        historyRepository.deleteAll(toRemove);
                }
        }

        public List<SongResponse> getUserHistory(String username) {
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                // We can use Pageable here if we want strict limit on read as well,
                // but we are enforcing on write so full list is max 50.
                List<ListeningHistory> history = historyRepository.findByUserIdOrderByPlayedAtDesc(user.getId());

                return history.stream()
                                .map(h -> mapToSongResponse(h.getSong(), user.getId(), h.getPlayedAt()))
                                .collect(Collectors.toList());
        }

        @Transactional
        public void clearHistory(String username) {
                User user = userRepository.findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                historyRepository.deleteByUserId(user.getId());
        }

        private SongResponse mapToSongResponse(Song song, Long currentUserId, LocalDateTime playedAt) {
                // Here we could add PlayedAt to response if DTO supported it, but re-using
                // SongResponse for list
                // is good enough for now.
                return SongResponse.builder()
                                .id(song.getId())
                                .title(song.getTitle())
                                .genre(song.getGenre())
                                .durationSeconds(song.getDurationSeconds())
                                .audioUrl(song.getAudioUrl())
                                .coverArt(song.getCoverArt())
                                .isPublic(song.getIsPublic())
                                .playCount(song.getPlayCount())
                                .uploadedAt(song.getUploadedAt()) // This field is technically wrong context here
                                                                  // (should be play time)
                                                                  // but ok for display
                                .artistId(song.getArtist().getId())
                                .artistName(song.getArtist().getStageName())
                                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                                .albumName(song.getAlbum() != null ? song.getAlbum().getName() : null)
                                .build();
        }
}
