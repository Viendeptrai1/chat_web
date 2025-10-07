package com.vienphan.chat_web.controller;

import com.vienphan.chat_web.entity.User;
import com.vienphan.chat_web.security.JwtUtil;
import com.vienphan.chat_web.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

@Controller
public class WebAuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/web/login")
    @ResponseBody
    public Map<String, Object> webLogin(@RequestParam String username, 
                                       @RequestParam String password,
                                       HttpServletResponse response) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);
            
            // Update user online status
            userService.updateOnlineStatus(username, true);
            
            // Set token as cookie
            Cookie tokenCookie = new Cookie("authToken", token);
            tokenCookie.setHttpOnly(true);
            tokenCookie.setPath("/");
            tokenCookie.setMaxAge(24 * 60 * 60); // 24 hours
            response.addCookie(tokenCookie);
            
            result.put("success", true);
            result.put("message", "Đăng nhập thành công");
            result.put("user", Map.of(
                "username", userDetails.getUsername(),
                "authorities", userDetails.getAuthorities()
            ));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Tên đăng nhập hoặc mật khẩu không đúng");
        }
        
        return result;
    }
    
    @PostMapping("/web/register")
    @ResponseBody
    public Map<String, Object> webRegister(@RequestParam String username,
                                          @RequestParam String password,
                                          @RequestParam String email,
                                          @RequestParam String fullName) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            User user = userService.registerUser(username, password, email, fullName);
            result.put("success", true);
            result.put("message", "Đăng ký thành công! Vui lòng đăng nhập.");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return result;
    }
    
    @PostMapping("/web/logout")
    @ResponseBody
    public Map<String, Object> webLogout(@CookieValue(value = "authToken", defaultValue = "") String token,
                                        HttpServletResponse response) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (!token.isEmpty()) {
                String username = jwtUtil.extractUsername(token);
                userService.updateOnlineStatus(username, false);
            }
            
            // Remove cookie
            Cookie tokenCookie = new Cookie("authToken", "");
            tokenCookie.setHttpOnly(true);
            tokenCookie.setPath("/");
            tokenCookie.setMaxAge(0);
            response.addCookie(tokenCookie);
            
            result.put("success", true);
            result.put("message", "Đăng xuất thành công");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Lỗi đăng xuất");
        }
        
        return result;
    }
}
