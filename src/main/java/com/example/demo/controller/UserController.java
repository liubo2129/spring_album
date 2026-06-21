package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.database.entity.User;
import com.example.demo.database.mapper.UserMapper;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@Tag(name = "User", description = "Current user profile API")
public class UserController {

    private final UserMapper userMapper;
    private final UserService userService;

    public UserController(UserMapper userMapper, UserService userService) {
        this.userMapper = userMapper;
        this.userService = userService;
    }

    private User getCurrentUser(Principal principal) {
        if (principal == null) return null;
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, principal.getName()));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile", description = "Returns username, nickName, avatar, and createdAt")
    public ResponseEntity<Map<String, Object>> me(Principal principal) {
        User user = getCurrentUser(principal);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(userService.getProfile(user));
    }

    @PutMapping("/me")
    @Operation(summary = "Update profile", description = "Updates the user's nickname")
    public ResponseEntity<Map<String, Object>> updateProfile(
            Principal principal,
            @Parameter(description = "Profile fields to update") @RequestBody Map<String, String> body) {
        User user = getCurrentUser(principal);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        String nickName = body.get("nickName");
        if (nickName != null) {
            userService.updateNickName(user, nickName);
        }
        return ResponseEntity.ok(userService.getProfile(user));
    }

    @PutMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload avatar", description = "Uploads a new avatar image, saves old one to history (max 5)")
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            Principal principal,
            @Parameter(description = "Avatar image file") @RequestPart("file") MultipartFile file) {
        User user = getCurrentUser(principal);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        try {
            String avatarUrl = userService.uploadAvatar(user, file);
            return ResponseEntity.ok(Map.of("avatar", avatarUrl));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/me/avatars")
    @Operation(summary = "Get avatar history", description = "Returns the user's historical avatars (max 5)")
    public ResponseEntity<List<Map<String, Object>>> getAvatarHistory(Principal principal) {
        User user = getCurrentUser(principal);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(userService.getAvatarHistory(user.getUsername()));
    }

    @PutMapping("/me/avatars/{id}")
    @Operation(summary = "Switch avatar", description = "Switches to a historical avatar")
    public ResponseEntity<Map<String, Object>> switchAvatar(
            Principal principal,
            @Parameter(description = "Avatar history ID") @PathVariable Long id) {
        User user = getCurrentUser(principal);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        try {
            String avatarUrl = userService.switchAvatar(user, id);
            return ResponseEntity.ok(Map.of("avatar", avatarUrl));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/me/password")
    @Operation(summary = "Change password", description = "Changes the user's password (requires current password)")
    public ResponseEntity<Map<String, Object>> changePassword(
            Principal principal,
            @Parameter(description = "Password change payload with oldPassword and newPassword") @RequestBody Map<String, String> body) {
        User user = getCurrentUser(principal);
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "oldPassword and newPassword are required"));
        }

        try {
            userService.changePassword(user, oldPassword, newPassword);
            return ResponseEntity.ok(Map.of("success", true, "message", "Password changed"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
