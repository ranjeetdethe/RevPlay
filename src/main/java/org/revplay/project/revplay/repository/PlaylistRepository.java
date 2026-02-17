package org.revplay.project.revplay.repository;

import org.revplay.project.revplay.model.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    List<Playlist> findByOwnerId(Long ownerId);

    List<Playlist> findByNameContainingIgnoreCase(String name);

    // Find public playlists
    List<Playlist> findByIsPublicTrue();
}
