package org.revplay.project.revplay.service;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.SongResponse;
import org.revplay.project.revplay.exception.ResourceNotFoundException;
import org.revplay.project.revplay.model.Favorite;
import org.revplay.project.revplay.model.Song;
import org.revplay.project.revplay.model.User;
import org.revplay.project.revplay.repository.FavoriteRepository;
import org.revplay.project.revplay.repository.SongRepository;
import org.revplay.project.revplay.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;

    @Transactional
    public void toggleFavorite(Long songId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResourceNotFoundException("Song", "id", songId));

        Optional<Favorite> existingFavorite = favoriteRepository.findByUserIdAndSongId(user.getId(), songId);

        if (existingFavorite.isPresent()) {
            favoriteRepository.delete(existingFavorite.get());
        } else {
            Favorite favorite = Favorite.builder()
                    .user(user)
                    .song(song)
                    .build();
            favoriteRepository.save(favorite);
        }
    }

    public List<SongResponse> getUserFavorites(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Favorite> favorites = favoriteRepository.findByUserIdOrderByAddedAtDesc(user.getId());

        return favorites.stream()
                .map(fav -> mapToSongResponse(fav.getSong(), user.getId()))
                .collect(Collectors.toList());
    }

    // Helper to map Song to SongResponse (duplicate of SongService logic, could be
    // refactored to a mapper)
    private SongResponse mapToSongResponse(Song song, Long currentUserId) {
        // Since we are listing favorites, isFavorite is always true
        boolean isFavorite = true;

        return SongResponse.builder()
                .id(song.getId())
                .title(song.getTitle())
                .genre(song.getGenre())
                .durationSeconds(song.getDurationSeconds())
                .audioUrl(song.getAudioUrl())
                .coverArt(song.getCoverArt())
                .isPublic(song.getIsPublic())
                .playCount(song.getPlayCount())
                .uploadedAt(song.getUploadedAt())
                .artistId(song.getArtist().getId())
                .artistName(song.getArtist().getStageName())
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .albumName(song.getAlbum() != null ? song.getAlbum().getName() : null)
                .isFavorite(isFavorite)
                .build();
    }
}
