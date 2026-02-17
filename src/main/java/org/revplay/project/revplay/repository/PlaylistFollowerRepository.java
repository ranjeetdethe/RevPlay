package org.revplay.project.revplay.repository;

import org.revplay.project.revplay.model.PlaylistFollower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlaylistFollowerRepository extends JpaRepository<PlaylistFollower, Long> {
    Optional<PlaylistFollower> findByUserIdAndPlaylistId(Long userId, Long playlistId);

    boolean existsByUserIdAndPlaylistId(Long userId, Long playlistId);

    java.util.List<PlaylistFollower> findByUserId(Long userId);
}
