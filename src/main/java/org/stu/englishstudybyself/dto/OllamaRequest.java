package org.stu.englishstudybyself.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OllamaRequest {
    
    private String model;
    
    private String prompt;
    
    @Builder.Default
    private Boolean stream = false;
    
    private Integer temperature;
    
    // 上下文数组，用于保持对话连续性
    private int[] context;
}
