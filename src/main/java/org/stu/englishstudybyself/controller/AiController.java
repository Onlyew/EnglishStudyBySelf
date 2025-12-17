package org.stu.englishstudybyself.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.stu.englishstudybyself.service.OllamaService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    
    private static final Logger log = LoggerFactory.getLogger(AiController.class);
    
    @Autowired
    private OllamaService ollamaService;
    
    @PostMapping("/correct-grammar")
    public Map<String, Object> correctGrammar(@RequestBody Map<String, String> request) {
        log.info("收到语法纠错请求: {}", request);
        String sentence = request.get("sentence");
        log.info("待纠错句子: {}", sentence);
        String result = ollamaService.correctGrammar(sentence);
        
        Map<String, Object> response = new HashMap<>();
        try {
            // 尝试解析JSON
            if (result.contains("\"original\"") && result.contains("\"corrected\"")) {
                int start = result.indexOf("{");
                int end = result.lastIndexOf("}") + 1;
                if (start >= 0 && end > start) {
                    String jsonStr = result.substring(start, end);
                    // 简单解析
                    String original = extractJsonValue(jsonStr, "original");
                    String corrected = extractJsonValue(jsonStr, "corrected");
                    
                    response.put("original", original.isEmpty() ? sentence : original);
                    response.put("corrected", corrected.isEmpty() ? result : corrected);
                } else {
                    response.put("original", sentence);
                    response.put("corrected", result);
                }
            } else {
                response.put("original", sentence);
                response.put("corrected", result);
            }
        } catch (Exception e) {
            response.put("original", sentence);
            response.put("corrected", result);
        }
        
        log.info("返回结果: {}", response);
        return response;
    }
    
    @GetMapping("/explain/{word}")
    public Map<String, String> explainWord(@PathVariable String word) {
        log.info("收到单词讲解请求: {}", word);
        String explanation = ollamaService.explainWord(word);
        
        Map<String, String> response = new HashMap<>();
        response.put("word", word);
        response.put("explanation", explanation);
        
        log.info("返回单词讲解结果，字数: {}", explanation.length());
        return response;
    }
    
    @GetMapping("/example/{word}")
    public Map<String, String> getExample(@PathVariable String word) {
        log.info("收到例句查询请求: {}", word);
        String result = ollamaService.generateExample(word);
        
        Map<String, String> response = new HashMap<>();
        response.put("example", result);
        
        log.info("返回例句结果，字数: {}", result.length());
        return response;
    }
    
    @PostMapping("/generate-example")
    public Map<String, Object> generateExample(@RequestBody Map<String, String> request) {
        log.info("收到例句生成请求: {}", request);
        String word = request.get("word");
        String result = ollamaService.generateExample(word);
        
        Map<String, Object> response = new HashMap<>();
        try {
            // 尝试解析JSON
            if (result.contains("\"sentence\"") && result.contains("\"translation\"")) {
                int start = result.indexOf("{");
                int end = result.lastIndexOf("}") + 1;
                if (start >= 0 && end > start) {
                    String jsonStr = result.substring(start, end);
                    String sentence = extractJsonValue(jsonStr, "sentence");
                    String translation = extractJsonValue(jsonStr, "translation");
                    
                    response.put("sentence", sentence.isEmpty() ? result : sentence);
                    response.put("translation", translation.isEmpty() ? "" : translation);
                } else {
                    response.put("sentence", result);
                    response.put("translation", "");
                }
            } else {
                response.put("sentence", result);
                response.put("translation", "");
            }
        } catch (Exception e) {
            response.put("sentence", result);
            response.put("translation", "");
        }
        
        log.info("返回例句生成结果: {}", response);
        return response;
    }
    
    @PostMapping("/translate")
    public Map<String, String> translate(@RequestBody Map<String, String> request) {
        log.info("收到翻译请求: {}", request);
        String text = request.get("text");
        String direction = request.get("direction");
        log.info("待翻译文本: {}, 翻译方向: {}", text, direction);
        
        String result;
        if (direction != null && !direction.equals("auto")) {
            result = ollamaService.translateDirected(text, direction);
        } else {
            result = ollamaService.translate(text);
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("result", result);
        
        log.info("返回翻译结果: {}", response);
        return response;
    }
    
    @PostMapping("/conversation")
    public Map<String, String> conversation(@RequestBody Map<String, String> request) {
        log.info("收到对话练习请求: {}", request);
        String message = request.get("message");
        String context = request.getOrDefault("context", "");
        
        String response = ollamaService.conversationPractice(message, context);
        
        Map<String, String> result = new HashMap<>();
        result.put("response", response);
        
        log.info("返回对话练习结果: {}", result);
        return result;
    }
    
    @PostMapping("/free-chat")
    public Map<String, String> freeChat(@RequestBody Map<String, String> request) {
        log.info("收到自由对话请求: {}", request);
        String message = request.get("message");
        String context = request.getOrDefault("context", "");
        log.info("用户消息: {}, 上下文长度: {}", message, context.length());
        
        String response = ollamaService.freeChat(message, context);
        
        Map<String, String> result = new HashMap<>();
        result.put("response", response);
        
        log.info("返回对话结果，字数: {}", response.length());
        return result;
    }
    
    private String extractJsonValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\"";
            int keyIndex = json.indexOf(searchKey);
            if (keyIndex < 0) return "";
            
            int colonIndex = json.indexOf(":", keyIndex);
            if (colonIndex < 0) return "";
            
            int startQuote = json.indexOf("\"", colonIndex);
            if (startQuote < 0) return "";
            
            int endQuote = json.indexOf("\"", startQuote + 1);
            if (endQuote < 0) return "";
            
            return json.substring(startQuote + 1, endQuote);
        } catch (Exception e) {
            return "";
        }
    }
}
