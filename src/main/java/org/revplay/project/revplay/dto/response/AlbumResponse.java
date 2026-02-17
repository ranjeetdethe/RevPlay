package org.revplay.project.revplay.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlbumResponse {
    private Long id;
    private String name;
    private String description;
    private String coverImage;
    private Integer releaseYear;
    private Integer songCount;
    private Long artistId;
    private String artistName;
    private LocalDateTime createdAt;
}
