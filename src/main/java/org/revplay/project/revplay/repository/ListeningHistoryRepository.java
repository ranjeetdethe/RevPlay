package org.revplay.project.revplay.repository;

import org.revplay.project.revplay.model.ListeningHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListeningHistoryRepository extends JpaRepository<ListeningHistory, Long> {
    List<ListeningHistory> findByUserIdOrderByPlayedAtDesc(Long userId);

    List<ListeningHistory> findByUserIdOrderByPlayedAtDesc(Long userId, Pageable pageable);

    void deleteByUserId(Long userId);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(DISTINCT h.user.id) FROM ListeningHistory h WHERE h.song.artist.id = :artistId")
    Long countDistinctListenersByArtistId(Long artistId);

    @org.springframework.data.jpa.repository.Query("SELECT h.song.id, COUNT(h) as playCount FROM ListeningHistory h WHERE h.song.artist.id = :artistId GROUP BY h.song.id ORDER BY playCount DESC")
    List<Object[]> findTopSongsByArtistId(Long artistId, Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT DATE(h.playedAt) as date, COUNT(h) as count FROM ListeningHistory h WHERE h.song.artist.id = :artistId AND h.playedAt >= :startDate GROUP BY DATE(h.playedAt) ORDER BY date ASC")
    List<Object[]> findDailyPlaysByArtistId(Long artistId, java.time.LocalDateTime startDate);
}
