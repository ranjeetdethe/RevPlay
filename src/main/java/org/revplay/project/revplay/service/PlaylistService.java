package org.revplay.project.revplay.service;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.request.PlaylistRequest;
import org.revplay.project.revplay.dto.response.PlaylistResponse;
import org.revplay.project.revplay.dto.response.SongResponse;
import org.revplay.project.revplay.exception.ResourceNotFoundException;
import org.revplay.project.revplay.exception.UnauthorizedException;
import org.revplay.project.revplay.model.*;
import org.revplay.project.revplay.repository.PlaylistRepository;
import org.revplay.project.revplay.repository.SongRepository;
import org.revplay.project.revplay.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.revplay.project.revplay.model.PlaylistFollower;
import org.revplay.project.revplay.repository.PlaylistFollowerRepository;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;
    private final PlaylistFollowerRepository playlistFollowerRepository;

    @Transactional
    public PlaylistResponse createPlaylist(PlaylistRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Playlist playlist = Playlist.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .owner(user)
                .build();

        playlist = playlistRepository.save(playlist);
        return mapToResponse(playlist);
    }

    public List<PlaylistResponse> getUserPlaylists(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return playlistRepository.findByOwnerId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public PlaylistResponse getPlaylistById(Long id, String username) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist", "id", id));

        // Check visibility
        if (!playlist.getIsPublic() && !playlist.getOwner().getUsername().equals(username)) {
            throw new UnauthorizedException("You do not have permission to view this playlist");
        }

        return mapToResponse(playlist);
    }

    @Transactional
    public PlaylistResponse addSongToPlaylist(Long playlistId, Long songId, String username) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist", "id", playlistId));

        if (!playlist.getOwner().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only modify your own playlists");
        }

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResourceNotFoundException("Song", "id", songId));

        // Create PlaylistSong linkage
        PlaylistSong playlistSong = PlaylistSong.builder()
                .playlist(playlist)
                .song(song)
                .addedAt(java.time.LocalDateTime.now())
                .order(playlist.getSongs().size())
                .build();

        playlist.getSongs().add(playlistSong);
        playlist.setUpdatedAt(java.time.LocalDateTime.now()); // Update timestamp
        playlistRepository.save(playlist);

        return mapToResponse(playlist);
    }

    @Transactional
    public void removeSongFromPlaylist(Long playlistId, Long songId, String username) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist", "id", playlistId));

        if (!playlist.getOwner().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only modify your own playlists");
        }

        playlist.getSongs().removeIf(ps -> ps.getSong().getId().equals(songId));
        playlistRepository.save(playlist);
    }

    @Transactional
    public void deletePlaylist(Long id, String username) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist", "id", id));

        if (!playlist.getOwner().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only delete your own playlists");
        }

        playlistRepository.delete(playlist);
    }

    @Transactional
    public void followPlaylist(Long playlistId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist", "id", playlistId));

        if (!playlist.getIsPublic()) {
            throw new UnauthorizedException("Cannot follow private playlist");
        }

        if (playlist.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot follow your own playlist");
        }

        if (playlistFollowerRepository.existsByUserIdAndPlaylistId(user.getId(), playlistId)) {
            throw new RuntimeException("Already following this playlist");
        }

        PlaylistFollower follower = PlaylistFollower.builder()
                .user(user)
                .playlist(playlist)
                .build();

        playlistFollowerRepository.save(follower);
    }

    @Transactional
    public void unfollowPlaylist(Long playlistId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        PlaylistFollower follower = playlistFollowerRepository.findByUserIdAndPlaylistId(user.getId(), playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Not following this playlist"));

        playlistFollowerRepository.delete(follower);
    }

    public List<PlaylistResponse> getFollowedPlaylists(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return playlistFollowerRepository.findByUserId(user.getId()).stream()
                .map(pf -> mapToResponse(pf.getPlaylist()))
                .collect(Collectors.toList());
    }

    @Transactional
    public void reorderPlaylist(Long playlistId, List<Long> songIds, String username) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist", "id", playlistId));

        if (!playlist.getOwner().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only modify your own playlists");
        }

        List<PlaylistSong> currentSongs = playlist.getSongs();

        // Create a map for quick lookup of existing payload songs
        // Assuming unique songs in playlist for simplicity of this logic
        // If multiple same songs exist, this basic logic effectively reorders "groups"
        // of that song or picks one.
        // For a robust implementation we would need PlaylistSong IDs.
        // We will assume songIds passed match the PlaylistSong.song.id logic.

        // Optimized approach:
        // Iterate through the requested order.
        // For each song ID, find the matching PlaylistSong entry.
        // Update its order index.

        for (int i = 0; i < songIds.size(); i++) {
            Long songId = songIds.get(i);
            int finalIndex = i;

            // Find the song in current list.
            // Note: This matches the FIRST occurrence of the song if duplicates exist.
            currentSongs.stream()
                    .filter(ps -> ps.getSong().getId().equals(songId))
                    .forEach(ps -> ps.setOrder(finalIndex));
        }

        playlistRepository.save(playlist);
    }

    private PlaylistResponse mapToResponse(Playlist playlist) {
        // Handle null songs list just in case
        List<PlaylistSong> playlistSongs = playlist.getSongs() != null ? playlist.getSongs() : List.of();

        List<SongResponse> songs = playlistSongs.stream()
                .sorted(Comparator.comparingInt(ps -> ps.getOrder() != null ? ps.getOrder() : 0))
                .map(ps -> mapSongToResponse(ps.getSong()))
                .collect(Collectors.toList());

        return PlaylistResponse.builder()
                .id(playlist.getId())
                .name(playlist.getName())
                .description(playlist.getDescription())
                .isPublic(playlist.getIsPublic())
                .ownerId(playlist.getOwner().getId())
                .ownerName(playlist.getOwner().getUsername())
                .songCount(songs.size())
                .songs(songs)
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .build();
    }

    // Extracted from SongService logic (simplified here as we don't need full
    // favorite check inside playlist view usually, or can add later)
    private SongResponse mapSongToResponse(Song song) {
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
                .build();
    }
}
