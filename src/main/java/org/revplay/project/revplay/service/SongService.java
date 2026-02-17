package org.revplay.project.revplay.service;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.SongResponse;
import org.revplay.project.revplay.exception.ResourceNotFoundException;
import org.revplay.project.revplay.exception.UnauthorizedException;
import org.revplay.project.revplay.model.Album;
import org.revplay.project.revplay.model.ArtistProfile;
import org.revplay.project.revplay.model.Song;
import org.revplay.project.revplay.model.User;
import org.revplay.project.revplay.repository.AlbumRepository;
import org.revplay.project.revplay.repository.ArtistProfileRepository;
import org.revplay.project.revplay.repository.FavoriteRepository;
import org.revplay.project.revplay.repository.SongRepository;
import org.revplay.project.revplay.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Song Service
 * Business logic for song management
 */
@Service
@RequiredArgsConstructor
public class SongService {

    private final SongRepository songRepository;
    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final FavoriteRepository favoriteRepository;
    private final FileStorageService fileStorageService;

    /**
     * Upload a new song (Artists only)
     */
    @Transactional
    public SongResponse uploadSong(String title, String genre, Integer duration,
            MultipartFile audioFile, MultipartFile coverImage,
            Long albumId, Boolean isPublic, String username) {

        // Get artist user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Retrieve or create ArtistProfile
        ArtistProfile artistProfile = artistProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    ArtistProfile newProfile = ArtistProfile.builder()
                            .user(user)
                            .stageName(user.getUsername()) // Default to username
                            .build();
                    return artistProfileRepository.save(newProfile);
                });

        // Validate and store audio file
        fileStorageService.validateAudioFile(audioFile);
        String audioUrl = fileStorageService.storeAudioFile(audioFile, user.getId());

        // Store cover image if provided
        String coverArt = null;
        if (coverImage != null && !coverImage.isEmpty()) {
            fileStorageService.validateImageFile(coverImage);
            coverArt = fileStorageService.storeImageFile(coverImage, user.getId());
        }

        // Get album if specified
        Album album = null;
        if (albumId != null) {
            album = albumRepository.findById(albumId)
                    .orElseThrow(() -> new ResourceNotFoundException("Album", "id", albumId));

            // Verify album belongs to artist
            if (!album.getArtist().getId().equals(artistProfile.getId())) {
                throw new UnauthorizedException("You can only add songs to your own albums");
            }
        }

        // Create song
        Song song = Song.builder()
                .title(title)
                .genre(genre)
                .durationSeconds(duration)
                .audioUrl("/uploads/" + audioUrl)
                .coverArt(coverArt != null ? "/uploads/" + coverArt : null)
                .isPublic(isPublic != null ? isPublic : true)
                .artist(artistProfile)
                .album(album)
                .build();

        song = songRepository.save(song);

        return mapToResponse(song, null);
    }

    /**
     * Get all public songs
     */
    public List<SongResponse> getAllPublicSongs(Long currentUserId) {
        return songRepository.findByIsPublicTrue().stream()
                .map(song -> mapToResponse(song, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * Get song by ID
     */
    public SongResponse getSongById(Long id, Long currentUserId) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Song", "id", id));
        return mapToResponse(song, currentUserId);
    }

    /**
     * Search songs by title
     */
    public List<SongResponse> searchSongs(String keyword, Long currentUserId) {
        return songRepository.findByTitleContainingIgnoreCase(keyword).stream()
                .filter(Song::getIsPublic)
                .map(song -> mapToResponse(song, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * Get songs by genre
     */
    public List<SongResponse> getSongsByGenre(String genre, Long currentUserId) {
        return songRepository.findByGenreIgnoreCase(genre).stream()
                .filter(Song::getIsPublic)
                .map(song -> mapToResponse(song, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * Get songs by artist
     */
    public List<SongResponse> getSongsByArtist(Long artistId, Long currentUserId) {
        return songRepository.findByArtistId(artistId).stream()
                .map(song -> mapToResponse(song, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * Update song
     */
    @Transactional
    public SongResponse updateSong(Long id, String title, String genre, Boolean isPublic,
            Long albumId, String username) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Song", "id", id));

        // Verify ownership
        if (!song.getArtist().getUser().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only edit your own songs");
        }

        // Update fields
        if (title != null)
            song.setTitle(title);
        if (genre != null)
            song.setGenre(genre);
        if (isPublic != null)
            song.setIsPublic(isPublic);

        if (albumId != null) {
            Album album = albumRepository.findById(albumId)
                    .orElseThrow(() -> new ResourceNotFoundException("Album", "id", albumId));
            song.setAlbum(album);
        }

        song = songRepository.save(song);
        return mapToResponse(song, null);
    }

    /**
     * Delete song
     */
    @Transactional
    public void deleteSong(Long id, String username) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Song", "id", id));

        // Verify ownership
        if (!song.getArtist().getUser().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only delete your own songs");
        }

        songRepository.delete(song);
    }

    /**
     * Increment play count
     */
    @Transactional
    public void incrementPlayCount(Long songId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResourceNotFoundException("Song", "id", songId));
        song.setPlayCount(song.getPlayCount() + 1);
        songRepository.save(song);
    }

    /**
     * Map Song entity to SongResponse DTO
     */
    private SongResponse mapToResponse(Song song, Long currentUserId) {
        boolean isFavorite = false;
        if (currentUserId != null) {
            isFavorite = favoriteRepository.existsByUserIdAndSongId(currentUserId, song.getId());
        }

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
                .artistName(song.getArtist().getStageName()) // Use stage name
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .albumName(song.getAlbum() != null ? song.getAlbum().getName() : null)
                .isFavorite(isFavorite)
                .build();
    }
}
