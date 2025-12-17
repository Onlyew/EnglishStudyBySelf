package org.stu.englishstudybyself.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.stu.englishstudybyself.config.OllamaConfig;
import org.stu.englishstudybyself.config.PromptTemplateConfig;
import org.stu.englishstudybyself.dto.OllamaRequest;
import org.stu.englishstudybyself.dto.OllamaResponse;

@Service
public class OllamaService {
    
    @Autowired
    private OllamaConfig ollamaConfig;
    
    @Autowired
    private RestTemplate restTemplate;
    
    private String chat(String prompt) {
        String url = ollamaConfig.getBaseUrl() + "/api/generate";
        
        OllamaRequest request = new OllamaRequest();
        request.setModel(ollamaConfig.getModel());
        request.setPrompt(prompt);
        request.setStream(false);
        request.setTemperature(0.7);
        
        try {
            OllamaResponse response = restTemplate.postForObject(url, request, OllamaResponse.class);
            return response != null ? response.getResponse() : "抱歉，AI暂时无法回复。";
        } catch (Exception e) {
            e.printStackTrace();
            return "抱歉，服务暂时不可用：" + e.getMessage();
        }
    }
    
    public String correctGrammar(String sentence) {
        String prompt = String.format(PromptTemplateConfig.GRAMMAR_CORRECTION, sentence);
        return chat(prompt);
    }
    
    public String explainWord(String word) {
        String prompt = String.format(PromptTemplateConfig.WORD_EXPLANATION, word);
        return chat(prompt);
    }
    
    public String generateExample(String word) {
        String prompt = String.format(PromptTemplateConfig.EXAMPLE_GENERATION, word);
        return chat(prompt);
    }
    
    public String translate(String text) {
        String prompt = String.format(PromptTemplateConfig.TRANSLATION_MODE, text);
        return chat(prompt);
    }
    
    public String translateDirected(String text, String direction) {
        String directionText;
        
        switch (direction) {
            case "ja-zh":
                directionText = "日语 → 中文";
                break;
            case "en-zh":
                directionText = "英语 → 中文";
                break;
            case "zh-en":
                directionText = "中文 → 英语";
                break;
            case "zh-ja":
                directionText = "中文 → 日语";
                break;
            default:
                return translate(text);
        }
        
        String prompt = String.format(PromptTemplateConfig.DIRECTED_TRANSLATION_TEMPLATE, 
                directionText, directionText, text);
        return chat(prompt);
    }
    
    public String conversationPractice(String message, String context) {
        String prompt = String.format(PromptTemplateConfig.CONVERSATION_PRACTICE, context, message);
        return chat(prompt);
    }
    
    public String freeChat(String message, String context) {
        String prompt = String.format(PromptTemplateConfig.FREE_CHAT_MODE, message);
        return chat(prompt);
    }
    
    public String chatWithFilter(String userPrompt) {
        String lowerPrompt = userPrompt.toLowerCase().trim();
        
        if (lowerPrompt.contains("现在是自由对话时间") || lowerPrompt.contains("自由聊天")) {
            String cleanedPrompt = userPrompt.replaceAll("现在是自由对话时间[，。,.]?", "").trim();
            if (cleanedPrompt.isEmpty()) {
                cleanedPrompt = "你好";
            }
            String prompt = String.format(PromptTemplateConfig.FREE_CHAT_MODE, cleanedPrompt);
            return chat(prompt);
        }
        
        if (lowerPrompt.contains("现在是翻译时间") || lowerPrompt.contains("翻译模式")) {
            String cleanedPrompt = userPrompt.replaceAll("现在是翻译时间[，。,.]?", "").trim();
            if (cleanedPrompt.isEmpty()) {
                return "翻译模式已开启。请输入需要翻译的内容。";
            }
            String prompt = String.format(PromptTemplateConfig.TRANSLATION_MODE, cleanedPrompt);
            return chat(prompt);
        }
        
        String fullPrompt = PromptTemplateConfig.getSystemPrompt() + "\n\n用户问题：" + userPrompt + "\n\n你的回答：";
        return chat(fullPrompt);
    }
}
