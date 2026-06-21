package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Request body for uploading an image (metadata)")
public class UploadImageRequest {

    @Schema(description = "Image URL (alternative to file upload)")
    private String url;

    @Schema(description = "Image title", example = "My Photo")
    private String title;

    @Schema(description = "Tags to assign to the image")
    private List<String> tags;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
