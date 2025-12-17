package org.stu.englishstudybyself.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OllamaResponse {
    private String model;
    
    @JsonProperty("created_at")
    private String createdAt;
    
    private String response;
    
    private Boolean done;
    
    @JsonProperty("total_duration")
    private Long totalDuration;
    
    private int[] context;
}
