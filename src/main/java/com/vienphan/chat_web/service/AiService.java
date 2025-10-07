package com.vienphan.chat_web.service;

import com.vienphan.chat_web.dto.ChatMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${ai.api.key:your-api-key-here}")
    private String apiKey;
    
    @Value("${ai.api.url:https://api.groq.com/v1/chat/completions}")
    private String apiUrl;
    
    public String getAiResponse(String userMessage) {
        try {
            // For now, return a mock response
            // Later, replace with actual API call
            return getMockAiResponse(userMessage);
            
            // Uncomment below for actual API integration
            // return callActualAiApi(userMessage);
        } catch (Exception e) {
            return "Xin lỗi, tôi không thể trả lời lúc này. Vui lòng thử lại sau.";
        }
    }
    
    private String getMockAiResponse(String userMessage) {
        // Mock responses for demonstration
        String lowerMessage = userMessage.toLowerCase();
        
        if (lowerMessage.contains("xin chào") || lowerMessage.contains("hello")) {
            return "Xin chào! Tôi là AI Assistant. Tôi có thể giúp gì cho bạn?";
        } else if (lowerMessage.contains("giúp") || lowerMessage.contains("help")) {
            return "Tôi có thể giúp bạn với các câu hỏi về sản phẩm, dịch vụ, hoặc bất kỳ thông tin nào bạn cần. Bạn muốn hỏi gì?";
        } else if (lowerMessage.contains("cảm ơn") || lowerMessage.contains("thank")) {
            return "Không có gì! Tôi rất vui được giúp đỡ bạn. Có gì khác tôi có thể hỗ trợ không?";
        } else if (lowerMessage.contains("tạm biệt") || lowerMessage.contains("bye")) {
            return "Tạm biệt! Chúc bạn một ngày tốt lành. Hẹn gặp lại!";
        } else {
            return "Đây là phản hồi AI cho: \"" + userMessage + "\". Trong thực tế, đây sẽ là phản hồi từ AI model thật.";
        }
    }
    
    private String callActualAiApi(String userMessage) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "llama3-8b-8192");
        requestBody.put("messages", new Object[]{
            Map.of("role", "system", "content", "Bạn là một AI assistant hữu ích. Trả lời bằng tiếng Việt."),
            Map.of("role", "user", "content", userMessage)
        });
        requestBody.put("max_tokens", 1000);
        requestBody.put("temperature", 0.7);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, request, Map.class);
            Map<String, Object> responseBody = response.getBody();
            
            if (responseBody != null && responseBody.containsKey("choices")) {
                Object[] choices = (Object[]) responseBody.get("choices");
                if (choices.length > 0) {
                    Map<String, Object> choice = (Map<String, Object>) choices[0];
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    return (String) message.get("content");
                }
            }
        } catch (Exception e) {
            System.err.println("Error calling AI API: " + e.getMessage());
        }
        
        return "Xin lỗi, tôi không thể trả lời lúc này.";
    }
}
