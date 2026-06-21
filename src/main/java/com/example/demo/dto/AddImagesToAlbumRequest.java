package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Request body for adding images to an album")
public class AddImagesToAlbumRequest {

    @Schema(description = "List of image IDs to add to the album", example = "[1, 2, 3]")
    private List<Long> imageIds;

    public List<Long> getImageIds() {
        return imageIds;
    }

    public void setImageIds(List<Long> imageIds) {
        this.imageIds = imageIds;
    }
}
