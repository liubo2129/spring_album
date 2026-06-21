package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.database.entity.Image;
import com.example.demo.database.entity.ImageTagRel;
import com.example.demo.database.entity.Tag;
import com.example.demo.database.mapper.AlbumImageRelMapper;
import com.example.demo.database.mapper.ImageMapper;
import com.example.demo.database.mapper.ImageTagRelMapper;
import com.example.demo.database.mapper.TagMapper;
import com.example.demo.dto.ImageDto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageService {

    private final ImageMapper imageMapper;
    private final TagMapper tagMapper;
    private final ImageTagRelMapper imageTagRelMapper;
    private final AlbumImageRelMapper albumImageRelMapper;
    private final StorageService storageService;

    public ImageService(ImageMapper imageMapper,
                        TagMapper tagMapper,
                        ImageTagRelMapper imageTagRelMapper,
                        AlbumImageRelMapper albumImageRelMapper,
                        StorageService storageService) {
        this.imageMapper = imageMapper;
        this.tagMapper = tagMapper;
        this.imageTagRelMapper = imageTagRelMapper;
        this.albumImageRelMapper = albumImageRelMapper;
        this.storageService = storageService;
    }

    @Transactional
    public ImageDto uploadImage(MultipartFile file, String title, String description, List<String> tagNames) {
        String objectKey = storageService.upload(file);

        Image image = new Image();
        image.setUrl(objectKey);
        image.setOriginalName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
        image.setFileSize(file.getSize());
        image.setContentType(file.getContentType() != null ? file.getContentType() : "");
        image.setTitle(title != null ? title : "");
        image.setDescription(description);
        imageMapper.insert(image);

        List<Tag> tags = resolveTags(tagNames);
        for (Tag tag : tags) {
            ImageTagRel rel = new ImageTagRel();
            rel.setImageId(image.getId());
            rel.setTagId(tag.getId());
            imageTagRelMapper.insert(rel);
        }

        return toDto(image, tags);
    }

    public Page<ImageDto> searchImages(String keyword, List<String> tagNames, String mode, int page, int size) {
        Page<Image> pageParam = new Page<>(page, size);

        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasTags = tagNames != null && !tagNames.isEmpty();

        IPage<Image> imagePage;
        if (hasKeyword || hasTags) {
            imagePage = imageMapper.searchImages(pageParam, keyword, tagNames, mode,
                    hasTags ? tagNames.size() : 0);
        } else {
            imagePage = imageMapper.selectPage(pageParam,
                    new LambdaQueryWrapper<Image>().orderByDesc(Image::getCreatedAt));
        }

        List<ImageDto> dtos = imagePage.getRecords().stream()
                .map(img -> toDto(img, getTagsForImage(img.getId())))
                .collect(Collectors.toList());

        Page<ImageDto> resultPage = new Page<>(imagePage.getCurrent(), imagePage.getSize(), imagePage.getTotal());
        resultPage.setRecords(dtos);
        return resultPage;
    }

    public ImageDto getImage(Long imageId) {
        Image image = imageMapper.selectById(imageId);
        if (image == null) {
            return null;
        }
        return toDto(image, getTagsForImage(imageId));
    }

    @Transactional
    public ImageDto updateImage(Long imageId, String title, String description, List<String> tagNames) {
        Image image = imageMapper.selectById(imageId);
        if (image == null) {
            return null;
        }

        if (title != null) {
            image.setTitle(title);
        }
        if (description != null) {
            image.setDescription(description);
        }
        imageMapper.updateById(image);

        if (tagNames != null) {
            imageTagRelMapper.deleteByImageId(imageId);
            List<Tag> tags = resolveTags(tagNames);
            for (Tag tag : tags) {
                ImageTagRel rel = new ImageTagRel();
                rel.setImageId(imageId);
                rel.setTagId(tag.getId());
                imageTagRelMapper.insert(rel);
            }
        }

        return toDto(image, getTagsForImage(imageId));
    }

    @Transactional
    public boolean deleteImage(Long imageId) {
        Image image = imageMapper.selectById(imageId);
        if (image == null) {
            return false;
        }
        storageService.delete(image.getUrl());
        imageTagRelMapper.deleteByImageId(imageId);
        albumImageRelMapper.deleteByImageId(imageId);
        imageMapper.deleteById(imageId);
        return true;
    }

    public List<Tag> getAllTags() {
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>().orderByAsc(Tag::getName));
    }

    public List<Tag> getHotTags(int limit) {
        return tagMapper.findHotTags(limit);
    }

    @Transactional
    public List<Tag> resolveTags(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return Collections.emptyList();
        }

        List<Tag> result = new ArrayList<>();
        for (String rawName : tagNames) {
            String name = rawName.trim();
            if (name.isEmpty()) {
                continue;
            }

            Tag tag = tagMapper.selectOne(
                    new LambdaQueryWrapper<Tag>().eq(Tag::getName, name));
            if (tag == null) {
                tag = new Tag();
                tag.setName(name);
                tagMapper.insert(tag);
            }
            result.add(tag);
        }
        return result;
    }

    private List<Tag> getTagsForImage(Long imageId) {
        return imageTagRelMapper.findTagsByImageId(imageId);
    }

    private ImageDto toDto(Image image, List<Tag> tags) {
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
