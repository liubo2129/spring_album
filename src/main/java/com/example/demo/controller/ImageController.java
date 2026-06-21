package com.example.demo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.database.entity.Tag;
import com.example.demo.dto.ImageDto;
import com.example.demo.dto.UpdateImageRequest;
import com.example.demo.service.ImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Image", description = "Image management APIs")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload image", description = "Uploads an image file to storage with optional title, description, and tags")
    public ResponseEntity<ImageDto> uploadImage(
            @Parameter(description = "Image file to upload") @RequestPart("file") MultipartFile file,
            @Parameter(description = "Image title") @RequestParam(defaultValue = "") String title,
            @Parameter(description = "Image description") @RequestParam(required = false) String description,
            @Parameter(description = "Tags to assign to the image") @RequestParam(required = false) List<String> tags) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        ImageDto dto = imageService.uploadImage(file, title, description, tags);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/images")
    @Operation(summary = "Search images", description = "Searches images by keyword and/or tags with pagination. Tag mode can be 'and' or 'or'.")
    public ResponseEntity<Page<ImageDto>> searchImages(
            @Parameter(description = "Keyword to search in title and description") @RequestParam(required = false) String keyword,
            @Parameter(description = "Tag names to filter by") @RequestParam(required = false) List<String> tags,
            @Parameter(description = "Tag filter mode: 'and' (all tags must match) or 'or' (any tag matches)") @RequestParam(defaultValue = "or") String mode,
            @Parameter(description = "Page number (1-based)") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        Page<ImageDto> result = imageService.searchImages(keyword, tags, mode, page, size);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/images/{id}")
    @Operation(summary = "Get image by ID", description = "Returns a single image with its tags")
    public ResponseEntity<ImageDto> getImage(
            @Parameter(description = "Image ID") @PathVariable Long id) {
        ImageDto dto = imageService.getImage(id);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/images/{id}")
    @Operation(summary = "Update image metadata", description = "Updates title, description, and tags of an existing image")
    public ResponseEntity<ImageDto> updateImage(
            @Parameter(description = "Image ID") @PathVariable Long id,
            @Parameter(description = "Updated image metadata") @RequestBody UpdateImageRequest request) {
        ImageDto dto = imageService.updateImage(id,
                request.getTitle(), request.getDescription(), request.getTags());
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/images/{id}")
    @Operation(summary = "Delete image", description = "Deletes an image from storage and database, including tag and album relations")
    public ResponseEntity<Void> deleteImage(
            @Parameter(description = "Image ID") @PathVariable Long id) {
        boolean deleted = imageService.deleteImage(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/tags")
    @Operation(summary = "List all tags", description = "Returns all tags sorted by name ascending")
    public ResponseEntity<List<Tag>> getAllTags() {
        return ResponseEntity.ok(imageService.getAllTags());
    }

    @GetMapping("/tags/hot")
    @Operation(summary = "Get hot tags", description = "Returns tags ranked by usage count, limited to the top N")
    public ResponseEntity<List<Tag>> getHotTags(
            @Parameter(description = "Maximum number of tags to return") @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(imageService.getHotTags(limit));
    }
}
