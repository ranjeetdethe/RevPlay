package org.revplay.project.revplay.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaylistResponse {
    private Long id;
    private String name;
    private String description;
    private Boolean isPublic;
    private Long ownerId;
    private String ownerName;
    private Integer songCount;
    private List<SongResponse> songs;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
