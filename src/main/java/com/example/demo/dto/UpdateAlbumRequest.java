package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body for updating an album")
public class UpdateAlbumRequest {

    @Schema(description = "New album name", example = "Renamed Album")
    private String name;

    @Schema(description = "New album description", example = "Updated description")
    private String description;

    @Schema(description = "New cover image ID")
    private Long coverImageId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCoverImageId() {
        return coverImageId;
    }

    public void setCoverImageId(Long coverImageId) {
        this.coverImageId = coverImageId;
    }
}
