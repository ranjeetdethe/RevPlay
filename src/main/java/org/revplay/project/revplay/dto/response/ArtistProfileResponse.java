package org.revplay.project.revplay.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArtistProfileResponse {
    private Long id;
    private String stageName;
    private String bio;
    private String genre;
    private String profilePicture;
    private String bannerImage;
    private String socialLinks;
    private Long totalPlays;
    private Integer albumCount;
    private Integer songCount;
}
