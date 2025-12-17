package org.stu.englishstudybyself.dto;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class OllamaResponse {
    
    private String model;
    
    @JsonProperty("created_at")
    private String createdAt;
    
    private String response;
    
    private Boolean done;
    
    @JsonProperty("total_duration")
    private Long totalDuration;
    
    // 上下文数组，用于下次对话时传入保持连续性
    private int[] context;
}
