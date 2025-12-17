package org.stu.englishstudybyself.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.stu.englishstudybyself.service.WordImportService;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin/word")
public class WordImportController {
    
    @Autowired
    private WordImportService wordImportService;
    
    @GetMapping("/import")
    public Map<String, Object> importWords() {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("开始导入单词...");
            wordImportService.importFromCSV("data/ecdict.csv");
            result.put("success", true);
            result.put("message", "单词导入成功");
            return result;
        } catch (Exception e) {
            log.error("导入失败", e);
            result.put("success", false);
            result.put("message", "导入失败: " + e.getMessage());
            return result;
        }
    }
    
    @GetMapping("/import-test")
    public Map<String, Object> importTestWords() {
        Map<String, Object> result = new HashMap<>();
        try {
            log.info("开始导入测试单词...");
            wordImportService.importFromCSV("data/test_words_500.csv");
            result.put("success", true);
            result.put("message", "测试单词导入成功");
            return result;
        } catch (Exception e) {
            log.error("导入失败", e);
            result.put("success", false);
            result.put("message", "导入失败: " + e.getMessage());
            return result;
        }
    }
}
