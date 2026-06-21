package com.example.demo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.dto.AddImagesToAlbumRequest;
import com.example.demo.dto.AlbumDto;
import com.example.demo.dto.CreateAlbumRequest;
import com.example.demo.dto.ImageDto;
import com.example.demo.dto.UpdateAlbumRequest;
import com.example.demo.service.AlbumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/albums")
@Tag(name = "Album", description = "Album management APIs")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @PostMapping
    @Operation(summary = "Create album", description = "Creates a new album with a name and optional description")
    public ResponseEntity<AlbumDto> createAlbum(
            @Parameter(description = "Album creation payload") @RequestBody CreateAlbumRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        AlbumDto dto = albumService.createAlbum(request.getName(), request.getDescription());
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @Operation(summary = "List albums", description = "Lists albums with optional keyword search and pagination")
    public ResponseEntity<Page<AlbumDto>> listAlbums(
            @Parameter(description = "Keyword to search in album name and description") @RequestParam(required = false) String keyword,
            @Parameter(description = "Page number (1-based)") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(albumService.listAlbums(keyword, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get album by ID", description = "Returns a single album with its details")
    public ResponseEntity<AlbumDto> getAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id) {
        AlbumDto dto = albumService.getAlbum(id);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update album", description = "Updates album name, description, and/or cover image")
    public ResponseEntity<AlbumDto> updateAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @Parameter(description = "Updated album fields") @RequestBody UpdateAlbumRequest request) {
        AlbumDto dto = albumService.updateAlbum(id,
                request.getName(), request.getDescription(), request.getCoverImageId());
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete album", description = "Deletes an album and its image relations (images themselves are kept)")
    public ResponseEntity<Void> deleteAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id) {
        boolean deleted = albumService.deleteAlbum(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/images")
    @Operation(summary = "Add images to album", description = "Adds one or more images to an album by their IDs")
    public ResponseEntity<Void> addImagesToAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @Parameter(description = "List of image IDs to add") @RequestBody AddImagesToAlbumRequest request) {
        albumService.addImagesToAlbum(id, request.getImageIds());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @Operation(summary = "Remove image from album", description = "Removes a single image from an album (image itself is kept)")
    public ResponseEntity<Void> removeImageFromAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @Parameter(description = "Image ID to remove") @PathVariable Long imageId) {
        albumService.removeImageFromAlbum(id, imageId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/images")
    @Operation(summary = "Get album images", description = "Returns paginated images belonging to an album")
    public ResponseEntity<Page<ImageDto>> getAlbumImages(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @Parameter(description = "Page number (1-based)") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(albumService.getAlbumImages(id, page, size));
    }
}
