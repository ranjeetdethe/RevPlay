package org.revplay.project.revplay.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsDataResponse {
    private Long totalPlays;
    private Long uniqueListeners;
    private List<SongPlayStat> topSongs;
    private Map<String, Long> dailyPlays; // Date string -> Count

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SongPlayStat {
        private Long songId;
        private String title;
        private Long playCount;
    }
}
