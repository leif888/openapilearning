package com.leif.controller;

import com.leif.dto.JwtAuthenticationRequest;
import com.leif.dto.JwtAuthenticationResponse;
import com.leif.entity.User;
import com.leif.repository.UserRepository;
import com.leif.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin
@Tag(name = "认证", description = "用户认证相关接口")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录并获取JWT Token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功，返回JWT Token",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = JwtAuthenticationResponse.class))}),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误")
    })
    public ResponseEntity<?> login(@Valid @RequestBody JwtAuthenticationRequest authenticationRequest) {
        System.out.println("收到登录请求，用户名: " + authenticationRequest.getUsername());
        System.out.println("收到登录请求，密码: " + authenticationRequest.getPassword());
        
        try {
            // 使用AuthenticationManager进行认证
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authenticationRequest.getUsername(), 
                    authenticationRequest.getPassword()
                )
            );
            System.out.println("认证成功");
        } catch (Exception e) {
            System.out.println("认证失败: " + e.getMessage());
            e.printStackTrace();
            
            // 认证失败，返回401错误
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("status", 401);
            errorResponse.put("error", "Unauthorized");
            errorResponse.put("message", "用户名或密码错误");
            errorResponse.put("path", "/api/v1/auth/login");
            return ResponseEntity.status(401).body(errorResponse);
        }
        
        try {
            // 生成JWT Token
            final UserDetails userDetails = userDetailsService.loadUserByUsername(authenticationRequest.getUsername());
            final String token = jwtUtil.generateToken(userDetails.getUsername());
            
            return ResponseEntity.ok(new JwtAuthenticationResponse(token));
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("status", 500);
            errorResponse.put("error", "Internal Server Error");
            errorResponse.put("message", "服务器内部错误");
            errorResponse.put("path", "/api/v1/auth/login");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "注册新用户")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "注册成功，返回JWT Token",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = JwtAuthenticationResponse.class))}),
            @ApiResponse(responseCode = "400", description = "用户名已存在或不符合要求")
    })
    public ResponseEntity<?> register(@Valid @RequestBody JwtAuthenticationRequest authenticationRequest) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername(authenticationRequest.getUsername()).isPresent()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("status", 400);
            errorResponse.put("error", "Bad Request");
            errorResponse.put("message", "用户名已存在");
            errorResponse.put("path", "/api/v1/auth/register");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        try {
            // 创建新用户
            User user = new User();
            user.setUsername(authenticationRequest.getUsername());
            user.setEmail(authenticationRequest.getUsername() + "@example.com"); // 简化处理，实际应该有邮箱字段
            user.setPassword(passwordEncoder.encode(authenticationRequest.getPassword())); // 使用密码编码器加密密码
            
            User savedUser = userRepository.save(user);
            
            // 生成JWT Token
            final String token = jwtUtil.generateToken(savedUser.getUsername());
            
            return ResponseEntity.ok(new JwtAuthenticationResponse(token));
        } catch (Exception e) {
            System.out.println("Token生成失败: " + e.getMessage());
            e.printStackTrace();
            
            // 返回统一格式的错误响应
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("status", 500);
            errorResponse.put("error", "Internal Server Error");
            errorResponse.put("message", "注册失败: " + e.getMessage());
            errorResponse.put("path", "/api/v1/auth/register");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}