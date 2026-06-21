package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.database.entity.User;
import com.example.demo.database.entity.UserLoginHistory;
import com.example.demo.database.entity.UserLoginInfo;
import com.example.demo.database.mapper.UserLoginHistoryMapper;
import com.example.demo.database.mapper.UserLoginInfoMapper;
import com.example.demo.database.mapper.UserMapper;
import com.example.demo.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

@Controller
@Tag(name = "Auth", description = "User authentication APIs")
public class AuthController {

    private final UserMapper userMapper;
    private final UserLoginInfoMapper userLoginInfoMapper;
    private final UserLoginHistoryMapper userLoginHistoryMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(UserMapper userMapper,
                          UserLoginInfoMapper userLoginInfoMapper,
                          UserLoginHistoryMapper userLoginHistoryMapper,
                          BCryptPasswordEncoder passwordEncoder,
                          JwtTokenProvider jwtTokenProvider) {
        this.userMapper = userMapper;
        this.userLoginInfoMapper = userLoginInfoMapper;
        this.userLoginHistoryMapper = userLoginHistoryMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @GetMapping("/captcha")
    @Operation(summary = "Generate CAPTCHA", description = "Generates a 4-character CAPTCHA image and stores the code in session")
    public void captcha(HttpSession session, HttpServletResponse response) throws IOException {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder(4);
        Random random = new Random();
        for (int i = 0; i < 4; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        session.setAttribute("captcha", code.toString());

        int w = 110, h = 44;
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setColor(new Color(20, 25, 40));
        g.fillRect(0, 0, w, h);

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(60 + random.nextInt(30), 65 + random.nextInt(30), 80 + random.nextInt(30)));
            int x1 = random.nextInt(w);
            int y1 = random.nextInt(h);
            int x2 = random.nextInt(w);
            int y2 = random.nextInt(h);
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(x1, y1, x2, y2);
        }

        Color[] colors = {
                new Color(0xfbbf24), new Color(0x60a5fa),
                new Color(0xa78bfa), new Color(0xf472b6), new Color(0x34d399)
        };
        Font font = new Font("SansSerif", Font.BOLD, 28);
        g.setFont(font);
        for (int i = 0; i < code.length(); i++) {
            double angle = (random.nextDouble() - 0.5) * 0.5;
            int x = 10 + i * 26 + random.nextInt(6);
            int y = 32 + random.nextInt(6);
            g.setColor(colors[i % colors.length]);
            g.rotate(angle, x, y);
            g.drawString(String.valueOf(code.charAt(i)), x, y);
            g.rotate(-angle, x, y);
        }

        for (int i = 0; i < 15; i++) {
            g.setColor(new Color(255, 255, 255, 20 + random.nextInt(30)));
            int x = random.nextInt(w);
            int y = random.nextInt(h);
            int s = 1 + random.nextInt(2);
            g.fillOval(x, y, s, s);
        }

        g.dispose();

        response.setContentType("image/png");
        ImageIO.write(image, "png", response.getOutputStream());
    }

    @PostMapping("/login")
    @ResponseBody
    @Operation(summary = "User login", description = "Validates username/password/captcha, sets session on success")
    public Map<String, Object> login(
            @Parameter(description = "Login payload with username, password, and captcha") @RequestBody Map<String, String> body,
            HttpSession session,
            HttpServletRequest request) {
        String username = body.get("username");
        String password = body.get("password");
        String captcha = body.get("captcha");

        String sessionCaptcha = (String) session.getAttribute("captcha");
        session.removeAttribute("captcha");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            return Map.of("success", false, "message", "验证码错误");
        }

        String ip = request.getRemoteAddr();
        LocalDateTime now = LocalDateTime.now();

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));

        if (user != null && verifyPassword(password, user)) {
            String token = jwtTokenProvider.generateToken(username);

            UserLoginHistory history = new UserLoginHistory();
            history.setUsername(username);
            history.setLoginTime(now);
            history.setIpAddress(ip);
            history.setStatus("SUCCESS");
            userLoginHistoryMapper.insert(history);

            UserLoginInfo info = userLoginInfoMapper.selectOne(
                    new LambdaQueryWrapper<UserLoginInfo>().eq(UserLoginInfo::getUsername, username));
            if (info != null) {
                info.setFailedAttempts(0);
                info.setLastFailTime(null);
                userLoginInfoMapper.updateById(info);
            }

            return Map.of("success", true, "message", "登录成功", "token", token);
        }

        UserLoginHistory history = new UserLoginHistory();
        history.setUsername(username);
        history.setLoginTime(now);
        history.setIpAddress(ip);
        history.setStatus("FAILED");
        history.setFailReason(user == null ? "用户不存在" : "密码错误");
        userLoginHistoryMapper.insert(history);

        if (user != null) {
            UserLoginInfo info = userLoginInfoMapper.selectOne(
                    new LambdaQueryWrapper<UserLoginInfo>().eq(UserLoginInfo::getUsername, username));
            if (info == null) {
                info = new UserLoginInfo();
                info.setUsername(username);
                info.setFailedAttempts(1);
                info.setLastFailTime(now);
                userLoginInfoMapper.insert(info);
            } else {
                info.setFailedAttempts(info.getFailedAttempts() + 1);
                info.setLastFailTime(now);
                userLoginInfoMapper.updateById(info);
            }
        }

        return Map.of("success", false, "message", "用户名或密码错误");
    }

    @PostMapping("/register")
    @ResponseBody
    @Operation(summary = "User registration", description = "Creates a new user account (min 6-char password)")
    public Map<String, Object> register(
            @Parameter(description = "Registration payload with username and password") @RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Map.of("success", false, "message", "用户名和密码不能为空");
        }

        if (password.length() < 6) {
            return Map.of("success", false, "message", "密码长度不能少于6位");
        }

        User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (existing != null) {
            return Map.of("success", false, "message", "用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userMapper.insert(user);

        return Map.of("success", true, "message", "注册成功");
    }

    /**
     * Verify password with transparent BCrypt migration.
     * Tries BCrypt first; if the stored value is legacy plaintext, falls back to
     * plaintext comparison and re-hashes on success.
     */
    private boolean verifyPassword(String rawPassword, User user) {
        String storedPassword = user.getPassword();

        // Try BCrypt match
        try {
            if (passwordEncoder.matches(rawPassword, storedPassword)) {
                return true;
            }
        } catch (IllegalArgumentException e) {
            // Not a valid BCrypt hash — treat as legacy plaintext below
        }

        // Fallback: plaintext comparison for legacy passwords
        if (!storedPassword.startsWith("$2a$") && storedPassword.equals(rawPassword)) {
            // Re-hash with BCrypt
            user.setPassword(passwordEncoder.encode(rawPassword));
            userMapper.updateById(user);
            return true;
        }

        return false;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard page", description = "Forwards to the static index.html dashboard page")
    public String dashboard() {
        return "forward:/index.html";
    }
}