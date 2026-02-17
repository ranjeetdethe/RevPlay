package org.revplay.project.revplay.service;

import lombok.RequiredArgsConstructor;
import org.revplay.project.revplay.dto.response.AlbumResponse;
import org.revplay.project.revplay.dto.response.ArtistProfileResponse;

import org.revplay.project.revplay.exception.ResourceNotFoundException;
import org.revplay.project.revplay.exception.UnauthorizedException;
import org.revplay.project.revplay.model.Album;
import org.revplay.project.revplay.model.ArtistProfile;
import org.revplay.project.revplay.model.User;
import org.revplay.project.revplay.repository.AlbumRepository;
import org.revplay.project.revplay.repository.ArtistProfileRepository;
import org.revplay.project.revplay.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistProfileRepository artistProfileRepository;
    private final AlbumRepository albumRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final org.revplay.project.revplay.repository.ListeningHistoryRepository listeningHistoryRepository;

    @Transactional(readOnly = true)
    public org.revplay.project.revplay.dto.response.AnalyticsDataResponse getArtistAnalytics(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist profile not found", "userId", user.getId()));
        Long artistId = profile.getId();

        // 1. Total Plays (from profile aggregation or sum of songs)
        // Calculating from History is more accurate for date ranges, but for ALL TIME,
        // song.playCount is updated.
        // Let's rely on song sum for "Total Plays".
        // Actually, let's use the History table for consistency with "Unique
        // Listeners".
        // But wait, History is limited to 50 per user?
        // Oh, wait. In Phase 5 I implemented "Limit history to last 50 entries" PER
        // USER.
        // This means broad analytics based on history will be INACCURATE for older
        // data.
        // Crap.
        //
        // Correct approach given the "50 limit constraint":
        // - "Total Plays": Use `Song.playCount`. This is incremented on every play and
        // never deleted.
        // - "Top Songs": Use `Song.playCount` and sort.
        // - "Unique Listeners": This can ONLY be approximate based on current history
        // table.
        // - "Daily Plays": This can ONLY be based on current history table (last 50 per
        // user).
        //
        // Since I cannot change the "50 limit" requirement now (it was implemented), I
        // must note this limitation.
        // However, for "Analytics", maybe I shouldn't have limited the history table if
        // I wanted full analytics.
        // But the requirement in Phase 5 was "History".

        // Strategy: Use Song.playCount for "Total Plays".
        // Use Song.playCount for "Top Songs".
        // Use History repository for "Recent Daily Plays" (it works for recent
        // activity) and "Recent Unique Listeners".

        Long totalPlays = profile.getUploadedSongs().stream()
                .mapToLong(org.revplay.project.revplay.model.Song::getPlayCount)
                .sum();

        // Unique Listeners (Last 50 songs per user window)
        Long uniqueListeners = listeningHistoryRepository.countDistinctListenersByArtistId(artistId);

        // Top 5 Songs (All Time)
        List<org.revplay.project.revplay.dto.response.AnalyticsDataResponse.SongPlayStat> topSongs = profile
                .getUploadedSongs().stream()
                .sorted((s1, s2) -> s2.getPlayCount().compareTo(s1.getPlayCount()))
                .limit(5)
                .map(s -> org.revplay.project.revplay.dto.response.AnalyticsDataResponse.SongPlayStat.builder()
                        .songId(s.getId())
                        .title(s.getTitle())
                        .playCount(s.getPlayCount())
                        .build())
                .collect(Collectors.toList());

        // Daily Plays (based on available history)
        // Let's look at last 30 days
        java.time.LocalDateTime thirtyDaysAgo = java.time.LocalDateTime.now().minusDays(30);
        List<Object[]> dailyStats = listeningHistoryRepository.findDailyPlaysByArtistId(artistId, thirtyDaysAgo);

        java.util.Map<String, Long> dailyPlaysMap = new java.util.LinkedHashMap<>();
        for (Object[] row : dailyStats) {
            // row[0] is Date or String depending on DB. H2/MySQL returns Date or String.
            String dateStr = row[0].toString();
            Long count = ((Number) row[1]).longValue();
            dailyPlaysMap.put(dateStr, count);
        }

        return org.revplay.project.revplay.dto.response.AnalyticsDataResponse.builder()
                .totalPlays(totalPlays)
                .uniqueListeners(uniqueListeners)
                .topSongs(topSongs)
                .dailyPlays(dailyPlaysMap)
                .build();
    }

    @Transactional(readOnly = true)
    public ArtistProfileResponse getArtistProfile(Long artistId) {
        ArtistProfile profile = artistProfileRepository.findById(artistId)
                .orElseThrow(() -> new ResourceNotFoundException("Artist", "id", artistId));
        return mapToArtistResponse(profile);
    }

    @Transactional(readOnly = true)
    public ArtistProfileResponse getArtistProfileByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist profile not found for user: " + username));
        return mapToArtistResponse(profile);
    }

    @Transactional
    public ArtistProfileResponse updateProfile(String username, String stageName, String bio, String genre,
            String socialLinks,
            MultipartFile profilePicture, MultipartFile bannerImage) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ArtistProfile profile = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist profile", "userId", user.getId()));

        if (stageName != null)
            profile.setStageName(stageName);
        if (bio != null)
            profile.setBio(bio);
        if (genre != null)
            profile.setGenre(genre);
        if (socialLinks != null)
            profile.setSocialLinks(socialLinks);

        if (profilePicture != null && !profilePicture.isEmpty()) {
            fileStorageService.validateImageFile(profilePicture);
            String path = fileStorageService.storeImageFile(profilePicture, user.getId());
            profile.setProfilePicture("/uploads/" + path);
        }

        if (bannerImage != null && !bannerImage.isEmpty()) {
            fileStorageService.validateImageFile(bannerImage);
            String path = fileStorageService.storeImageFile(bannerImage, user.getId());
            profile.setBannerImage("/uploads/" + path);
        }

        profile = artistProfileRepository.save(profile);
        return mapToArtistResponse(profile);
    }

    @Transactional
    public AlbumResponse createAlbum(String name, String description, Integer releaseYear,
            MultipartFile coverImage, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ArtistProfile artist = artistProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist profile not found"));

        String coverPath = null;
        if (coverImage != null && !coverImage.isEmpty()) {
            fileStorageService.validateImageFile(coverImage);
            coverPath = fileStorageService.storeImageFile(coverImage, user.getId());
            coverPath = "/uploads/" + coverPath;
        }

        Album album = Album.builder()
                .name(name)
                .description(description)
                .releaseYear(releaseYear)
                .coverImage(coverPath)
                .artist(artist)
                .build();

        album = albumRepository.save(album);
        return mapToAlbumResponse(album);
    }

    @Transactional
    public AlbumResponse updateAlbum(Long albumId, String name, String description,
            Integer releaseYear, MultipartFile coverImage, String username) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album", "id", albumId));

        if (!album.getArtist().getUser().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only update your own albums");
        }

        if (name != null)
            album.setName(name);
        if (description != null)
            album.setDescription(description);
        if (releaseYear != null)
            album.setReleaseYear(releaseYear);

        if (coverImage != null && !coverImage.isEmpty()) {
            fileStorageService.validateImageFile(coverImage);
            String path = fileStorageService.storeImageFile(coverImage, album.getArtist().getUser().getId());
            album.setCoverImage("/uploads/" + path);
        }

        album = albumRepository.save(album);
        return mapToAlbumResponse(album);
    }

    @Transactional
    public void deleteAlbum(Long albumId, String username) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album", "id", albumId));

        if (!album.getArtist().getUser().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only delete your own albums");
        }

        albumRepository.delete(album);
    }

    @Transactional(readOnly = true)
    public List<AlbumResponse> getArtistAlbums(Long artistId) {
        return albumRepository.findByArtistId(artistId).stream()
                .map(this::mapToAlbumResponse)
                .collect(Collectors.toList());
    }

    private ArtistProfileResponse mapToArtistResponse(ArtistProfile profile) {
        return ArtistProfileResponse.builder()
                .id(profile.getId())
                .stageName(profile.getStageName())
                .bio(profile.getBio())
                .genre(profile.getGenre())
                .profilePicture(profile.getProfilePicture())
                .bannerImage(profile.getBannerImage())
                .socialLinks(profile.getSocialLinks())
                .totalPlays(profile.getTotalPlays())
                .albumCount(profile.getAlbums() != null ? profile.getAlbums().size() : 0)
                .songCount(profile.getUploadedSongs() != null ? profile.getUploadedSongs().size() : 0)
                .build();
    }

    private AlbumResponse mapToAlbumResponse(Album album) {
        return AlbumResponse.builder()
                .id(album.getId())
                .name(album.getName())
                .description(album.getDescription())
                .coverImage(album.getCoverImage())
                .releaseYear(album.getReleaseYear())
                .songCount(album.getSongs() != null ? album.getSongs().size() : 0)
                .artistId(album.getArtist().getId())
                .artistName(album.getArtist().getStageName())
                .createdAt(album.getCreatedAt())
                .build();
    }
}
