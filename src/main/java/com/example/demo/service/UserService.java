package com.example.demo.service;

import com.example.demo.database.entity.User;
import com.example.demo.database.entity.UserAvatarHistory;
import com.example.demo.database.mapper.UserAvatarHistoryMapper;
import com.example.demo.database.mapper.UserMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final UserAvatarHistoryMapper avatarHistoryMapper;
    private final StorageService storageService;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper,
                       UserAvatarHistoryMapper avatarHistoryMapper,
                       StorageService storageService,
                       BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.avatarHistoryMapper = avatarHistoryMapper;
        this.storageService = storageService;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, Object> getProfile(User user) {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("username", user.getUsername());
        profile.put("nickName", user.getNickName() != null ? user.getNickName() : "");
        profile.put("avatar", user.getAvatar() != null && !user.getAvatar().isEmpty()
                ? storageService.getPresignedUrl(user.getAvatar()) : "");
        profile.put("createdAt", user.getCreatedAt());
        return profile;
    }

    public void updateNickName(User user, String nickName) {
        user.setNickName(nickName != null ? nickName.trim() : "");
        userMapper.updateById(user);
    }

    @Transactional
    public String uploadAvatar(User user, MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        String objectKey = storageService.upload(file);

        // Save old avatar to history
        String oldAvatar = user.getAvatar();
        if (oldAvatar != null && !oldAvatar.isEmpty()) {
            addToHistory(user.getUsername(), oldAvatar);
        }

        // Update current avatar
        user.setAvatar(objectKey);
        userMapper.updateById(user);

        return storageService.getPresignedUrl(objectKey);
    }

    public List<Map<String, Object>> getAvatarHistory(String username) {
        List<UserAvatarHistory> historyList = avatarHistoryMapper.findByUsername(username);
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserAvatarHistory h : historyList) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", h.getId());
            item.put("url", storageService.getPresignedUrl(h.getAvatarKey()));
            item.put("createdAt", h.getCreatedAt());
            result.add(item);
        }
        return result;
    }

    @Transactional
    public String switchAvatar(User user, Long historyId) {
        UserAvatarHistory history = avatarHistoryMapper.selectById(historyId);
        if (history == null || !history.getUsername().equals(user.getUsername())) {
            throw new IllegalArgumentException("Avatar history not found");
        }

        String newAvatarKey = history.getAvatarKey();

        // Only switch if different
        if (!newAvatarKey.equals(user.getAvatar())) {
            // Save current avatar to history
            String currentAvatar = user.getAvatar();
            if (currentAvatar != null && !currentAvatar.isEmpty()) {
                addToHistory(user.getUsername(), currentAvatar);
            }

            user.setAvatar(newAvatarKey);
            userMapper.updateById(user);
        }

        return storageService.getPresignedUrl(newAvatarKey);
    }

    @Transactional
    public void changePassword(User user, String oldPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    private void addToHistory(String username, String avatarKey) {
        // Don't add duplicate
        List<UserAvatarHistory> existing = avatarHistoryMapper.findByUsername(username);
        for (UserAvatarHistory h : existing) {
            if (h.getAvatarKey().equals(avatarKey)) {
                return;
            }
        }

        // Trim to max 4 before adding (so result is max 5)
        int count = avatarHistoryMapper.countByUsername(username);
        while (count >= 5) {
            avatarHistoryMapper.deleteOldest(username);
            count--;
        }

        UserAvatarHistory history = new UserAvatarHistory();
        history.setUsername(username);
        history.setAvatarKey(avatarKey);
        avatarHistoryMapper.insert(history);
    }
}
