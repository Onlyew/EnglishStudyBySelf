package org.stu.englishstudybyself.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.stu.englishstudybyself.config.OllamaConfig;
import org.stu.englishstudybyself.config.PromptTemplateConfig;
import org.stu.englishstudybyself.dto.OllamaRequest;
import org.stu.englishstudybyself.dto.OllamaResponse;

@Slf4j
@Service
public class OllamaService {
    
    @Autowired
    private OllamaConfig ollamaConfig;
    
    @Autowired
    private RestTemplate restTemplate;
    
    public String chat(String prompt) {
        return chat(prompt, null);
    }
    
    public String chat(String prompt, Integer temperature) {
        try {
            OllamaRequest request = OllamaRequest.builder()
                    .model(ollamaConfig.getModel())
                    .prompt(prompt)
                    .stream(false)
                    .temperature(temperature)
                    .build();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<OllamaRequest> entity = new HttpEntity<>(request, headers);
            
            String url = ollamaConfig.getBaseUrl() + "/api/generate";
            log.info("调用Ollama API: {}", url);
            
            OllamaResponse response = restTemplate.postForObject(
                    url, 
                    entity, 
                    OllamaResponse.class
            );
            
            if (response != null && response.getResponse() != null) {
                log.info("AI响应成功，耗时: {}ms", response.getTotalDuration() / 1_000_000);
                return response.getResponse();
            }
            
            return "AI响应为空";
            
        } catch (Exception e) {
            log.error("调用Ollama失败", e);
            return "AI服务暂时不可用: " + e.getMessage();
        }
    }
    
    public String correctGrammar(String sentence) {
        String prompt = String.format(PromptTemplateConfig.GRAMMAR_CORRECTION_TEMPLATE, sentence);
        return chat(prompt);
    }
    
    public String generateExample(String word) {
        String prompt = String.format(PromptTemplateConfig.EXAMPLE_GENERATION_TEMPLATE, word);
        return chat(prompt);
    }
    
    public String explainWord(String word) {
        String prompt = String.format(PromptTemplateConfig.WORD_EXPLANATION_TEMPLATE, word);
        return chat(prompt);
    }
    
    public String practiceConversation(String userMessage, String context) {
        String contextInfo = "";
        if (context != null && !context.isEmpty()) {
            contextInfo = "【对话历史】\n" + context + "\n\n";
        }
        String prompt = String.format(PromptTemplateConfig.CONVERSATION_PRACTICE_TEMPLATE, contextInfo, userMessage);
        return chat(prompt);
    }
    
    public boolean isEnglishLearningRelated(String question) {
        String prompt = String.format(PromptTemplateConfig.TOPIC_FILTER, question);
        String result = chat(prompt);
        return result != null && result.trim().toUpperCase().startsWith("YES");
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
        
        if (!isEnglishLearningRelated(userPrompt)) {
            return "抱歉，我是英语学习助手，只能回答英语学习相关的问题。让我们继续学习英语吧！有什么英语问题我可以帮你解答的吗？\n\n💡 提示：\n- 说「现在是自由对话时间」可以自由聊天\n- 说「现在是翻译时间」可以使用翻译功能";
        }
        
        String fullPrompt = PromptTemplateConfig.SYSTEM_ROLE + "\n\n用户问题：" + userPrompt + "\n\n你的回答：";
        return chat(fullPrompt);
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
    
    public String freeChat(String message, String context) {
        // 使用自由对话提示词模板，包含上下文
        String contextInfo = "";
        if (context != null && !context.isEmpty()) {
            contextInfo = "【对话历史（最近20轮）】\n" + context + "\n\n";
        }
        String prompt = contextInfo + String.format(PromptTemplateConfig.FREE_CHAT_MODE, message);
        return chat(prompt);
    }
}
