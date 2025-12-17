package org.stu.englishstudybyself.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.stu.englishstudybyself.service.OllamaService;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/ai")
public class AiController {
    
    @Autowired
    private OllamaService ollamaService;
    
    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String prompt = request.get("prompt");
            String response = ollamaService.chatWithFilter(prompt);
            result.put("success", true);
            result.put("response", response);
        } catch (Exception e) {
            log.error("AI对话失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/correct-grammar")
    public Map<String, Object> correctGrammar(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String sentence = request.get("sentence");
            String corrected = ollamaService.correctGrammar(sentence);
            result.put("success", true);
            result.put("original", sentence);
            result.put("corrected", corrected);
        } catch (Exception e) {
            log.error("语法纠错失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/example/{word}")
    public Map<String, Object> generateExample(@PathVariable String word) {
        Map<String, Object> result = new HashMap<>();
        try {
            String example = ollamaService.generateExample(word);
            result.put("success", true);
            result.put("word", word);
            result.put("example", example);
        } catch (Exception e) {
            log.error("生成例句失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/explain/{word}")
    public Map<String, Object> explainWord(@PathVariable String word) {
        Map<String, Object> result = new HashMap<>();
        try {
            String explanation = ollamaService.explainWord(word);
            result.put("success", true);
            result.put("word", word);
            result.put("explanation", explanation);
        } catch (Exception e) {
            log.error("单词讲解失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/conversation")
    public Map<String, Object> practiceConversation(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String message = request.get("message");
            String context = request.get("context");
            String response = ollamaService.practiceConversation(message, context);
            result.put("success", true);
            result.put("response", response);
        } catch (Exception e) {
            log.error("对话练习失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/translate")
    public Map<String, Object> translate(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String text = request.get("text");
            String direction = request.get("direction");
            
            String translation;
            if (direction != null && !direction.isEmpty()) {
                translation = ollamaService.translateDirected(text, direction);
            } else {
                translation = ollamaService.translate(text);
            }
            
            result.put("success", true);
            result.put("original", text);
            result.put("translation", translation);
        } catch (Exception e) {
            log.error("翻译失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/free-chat")
    public Map<String, Object> freeChat(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String message = request.get("message");
            String context = request.get("context");
            String response = ollamaService.freeChat(message, context);
            result.put("success", true);
            result.put("response", response);
        } catch (Exception e) {
            log.error("自由对话失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
