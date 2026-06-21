package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Request body for updating image metadata")
public class UpdateImageRequest {

    @Schema(description = "New image title", example = "Sunset Photo")
    private String title;

    @Schema(description = "New image description", example = "A beautiful sunset over the mountains")
    private String description;

    @Schema(description = "Replacement tag list (replaces all existing tags)")
    private List<String> tags;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
