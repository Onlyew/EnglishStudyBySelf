package org.stu.englishstudybyself.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.stu.englishstudybyself.service.WordImportService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/words")
public class WordImportController {
    
    @Autowired
    private WordImportService wordImportService;
    
    @PostMapping("/import")
    public Map<String, Object> importWords(@RequestBody Map<String, String> request) {
        String filePath = request.get("filePath");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            int count = wordImportService.importWordsFromCsv(filePath);
            response.put("success", true);
            response.put("count", count);
            response.put("message", "成功导入 " + count + " 个单词");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "导入失败：" + e.getMessage());
        }
        
        return response;
    }
}
