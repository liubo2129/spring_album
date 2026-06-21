package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body for creating an album")
public class CreateAlbumRequest {

    @Schema(description = "Album name", example = "My Album")
    private String name;

    @Schema(description = "Album description", example = "A collection of photos")
    private String description;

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
}
