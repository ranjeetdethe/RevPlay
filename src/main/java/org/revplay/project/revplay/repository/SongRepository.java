package org.revplay.project.revplay.repository;

import org.revplay.project.revplay.model.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {
    List<Song> findByTitleContainingIgnoreCase(String keyword);

    List<Song> findByGenreIgnoreCase(String genre);

    List<Song> findByArtistId(Long artistId);

    List<Song> findByAlbumId(Long albumId);

    // Find public songs or songs by artist
    List<Song> findByIsPublicTrue();
}
