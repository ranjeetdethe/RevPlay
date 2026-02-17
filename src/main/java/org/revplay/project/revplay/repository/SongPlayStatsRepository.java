package org.revplay.project.revplay.repository;

import org.revplay.project.revplay.model.SongPlayStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SongPlayStatsRepository extends JpaRepository<SongPlayStats, Long> {
    Optional<SongPlayStats> findBySongIdAndDate(Long songId, LocalDate date);

    List<SongPlayStats> findBySongId(Long songId);

    List<SongPlayStats> findByDate(LocalDate date);
}
