package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.database.entity.Album;
import com.example.demo.database.entity.AlbumImageRel;
import com.example.demo.database.entity.Image;
import com.example.demo.database.mapper.AlbumImageRelMapper;
import com.example.demo.database.mapper.AlbumMapper;
import com.example.demo.database.mapper.ImageMapper;
import com.example.demo.database.mapper.ImageTagRelMapper;
import com.example.demo.dto.AlbumDto;
import com.example.demo.dto.ImageDto;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlbumService {

    private final AlbumMapper albumMapper;
    private final AlbumImageRelMapper albumImageRelMapper;
    private final ImageMapper imageMapper;
    private final ImageTagRelMapper imageTagRelMapper;
    private final StorageService storageService;

    public AlbumService(AlbumMapper albumMapper,
                        AlbumImageRelMapper albumImageRelMapper,
                        ImageMapper imageMapper,
                        ImageTagRelMapper imageTagRelMapper,
                        StorageService storageService) {
        this.albumMapper = albumMapper;
        this.albumImageRelMapper = albumImageRelMapper;
        this.imageMapper = imageMapper;
        this.imageTagRelMapper = imageTagRelMapper;
        this.storageService = storageService;
    }

    @Transactional
    public AlbumDto createAlbum(String name, String description) {
        Album album = new Album();
        album.setName(name);
        album.setDescription(description);
        albumMapper.insert(album);
        return toDto(album);
    }

    @Transactional
    public AlbumDto updateAlbum(Long albumId, String name, String description, Long coverImageId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            return null;
        }
        if (name != null) {
            album.setName(name);
        }
        if (description != null) {
            album.setDescription(description);
        }
        if (coverImageId != null) {
            album.setCoverImageId(coverImageId);
        }
        albumMapper.updateById(album);
        return toDto(album);
    }

    @Transactional
    public boolean deleteAlbum(Long albumId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            return false;
        }
        albumImageRelMapper.deleteByAlbumId(albumId);
        albumMapper.deleteById(albumId);
        return true;
    }

    @Transactional
    public void addImagesToAlbum(Long albumId, List<Long> imageIds) {
        for (Long imageId : imageIds) {
            AlbumImageRel existing = albumImageRelMapper.selectOne(
                    new LambdaQueryWrapper<AlbumImageRel>()
                            .eq(AlbumImageRel::getAlbumId, albumId)
                            .eq(AlbumImageRel::getImageId, imageId));
            if (existing == null) {
                AlbumImageRel rel = new AlbumImageRel();
                rel.setAlbumId(albumId);
                rel.setImageId(imageId);
                albumImageRelMapper.insert(rel);
            }
        }
    }

    @Transactional
    public void removeImageFromAlbum(Long albumId, Long imageId) {
        albumImageRelMapper.delete(
                new LambdaQueryWrapper<AlbumImageRel>()
                        .eq(AlbumImageRel::getAlbumId, albumId)
                        .eq(AlbumImageRel::getImageId, imageId));
    }

    public AlbumDto getAlbum(Long albumId) {
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            return null;
        }
        return toDto(album);
    }

    public Page<AlbumDto> listAlbums(String keyword, int page, int size) {
        Page<Album> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Album> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                    .like(Album::getName, keyword)
                    .or()
                    .like(Album::getDescription, keyword));
        }
        wrapper.orderByDesc(Album::getUpdatedAt);
        IPage<Album> albumPage = albumMapper.selectPage(pageParam, wrapper);

        List<AlbumDto> dtos = albumPage.getRecords().stream()
                .map(this::toDto)
                .toList();

        Page<AlbumDto> resultPage = new Page<>(albumPage.getCurrent(), albumPage.getSize(), albumPage.getTotal());
        resultPage.setRecords(dtos);
        return resultPage;
    }

    public Page<ImageDto> getAlbumImages(Long albumId, int page, int size) {
        Page<Image> pageParam = new Page<>(page, size);
        IPage<Image> imagePage = albumImageRelMapper.findImagesByAlbumId(pageParam, albumId);

        List<ImageDto> dtos = imagePage.getRecords().stream()
                .map(img -> {
                    List<com.example.demo.database.entity.Tag> tags =
                            imageTagRelMapper.findTagsByImageId(img.getId());
                    return toImageDto(img, tags);
                })
                .toList();

        Page<ImageDto> resultPage = new Page<>(imagePage.getCurrent(), imagePage.getSize(), imagePage.getTotal());
        resultPage.setRecords(dtos);
        return resultPage;
    }

    private AlbumDto toDto(Album album) {
        AlbumDto dto = new AlbumDto();
        dto.setId(album.getId());
        dto.setName(album.getName());
        dto.setDescription(album.getDescription());
        dto.setCoverImageId(album.getCoverImageId());
        dto.setImageCount(albumImageRelMapper.countByAlbumId(album.getId()));
        dto.setCreatedAt(album.getCreatedAt());
        dto.setUpdatedAt(album.getUpdatedAt());

        if (album.getCoverImageId() != null) {
            Image cover = imageMapper.selectById(album.getCoverImageId());
            if (cover != null) {
                dto.setCoverImageUrl(storageService.getPresignedUrl(cover.getUrl()));
            }
        }
        return dto;
    }

    private ImageDto toImageDto(Image image, List<com.example.demo.database.entity.Tag> tags) {
        ImageDto dto = new ImageDto();
        dto.setId(image.getId());
        dto.setUrl(storageService.getPresignedUrl(image.getUrl()));
        dto.setOriginalName(image.getOriginalName());
        dto.setFileSize(image.getFileSize());
        dto.setContentType(image.getContentType());
        dto.setTitle(image.getTitle());
        dto.setDescription(image.getDescription());
        dto.setCreatedAt(image.getCreatedAt());
        dto.setTags(tags != null ? tags : Collections.emptyList());
        return dto;
    }
}
