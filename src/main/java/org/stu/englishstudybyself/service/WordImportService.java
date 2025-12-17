package org.stu.englishstudybyself.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.stu.englishstudybyself.entity.Word;
import org.stu.englishstudybyself.repository.WordRepository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class WordImportService {
    
    @Autowired
    private WordRepository wordRepository;
    
    @Transactional
    public void importFromCSV(String fileName) {
        log.info("开始导入单词数据: {}", fileName);
        
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            
            String line;
            boolean isFirstLine = true;
            int importCount = 0;
            int skipCount = 0;
            List<Word> batchWords = new ArrayList<>();
            
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                try {
                    Word word = parseCSVLine(line);
                    if (word != null && !wordRepository.existsByWord(word.getWord())) {
                        batchWords.add(word);
                        importCount++;
                        
                        if (batchWords.size() >= 50) {
                            wordRepository.saveAll(batchWords);
                            batchWords.clear();
                            log.info("已导入 {} 个单词", importCount);
                        }
                    } else {
                        skipCount++;
                    }
                } catch (Exception e) {
                    log.error("解析行出错: {}", line, e);
                }
            }
            
            if (!batchWords.isEmpty()) {
                wordRepository.saveAll(batchWords);
            }
            
            log.info("导入完成! 成功: {}, 跳过: {}", importCount, skipCount);
            
        } catch (IOException e) {
            log.error("读取文件失败", e);
            throw new RuntimeException("导入失败", e);
        }
    }
    
    private Word parseCSVLine(String line) {
        String[] fields = parseCSV(line);
        if (fields.length < 4 || fields[0].isEmpty()) {
            return null;
        }
        
        Word word = new Word();
        word.setWord(fields[0].trim());
        
        if (fields.length > 1 && !fields[1].isEmpty()) {
            word.setPhoneticUs(fields[1].trim());
        }
        
        if (fields.length > 2 && !fields[2].isEmpty()) {
            word.setDefinition(fields[2].trim());
        }
        
        if (fields.length > 3 && !fields[3].isEmpty()) {
            word.setTranslation(fields[3].trim());
        }
        
        if (fields.length > 5 && !fields[5].isEmpty()) {
            word.setCollinsStar(parseInt(fields[5]));
        }
        
        if (fields.length > 6 && !fields[6].isEmpty()) {
            word.setIsOxford3000(parseInt(fields[6]));
        }
        
        if (fields.length > 9 && !fields[9].isEmpty()) {
            word.setFrequency(parseInt(fields[9]));
        }
        
        if (fields.length > 10 && !fields[10].isEmpty()) {
            word.setWordExchange(fields[10].trim());
        }
        
        word.setLevel(calculateLevel(word));
        
        word.setAudioUrlUs("https://dict.youdao.com/dictvoice?audio=" + word.getWord() + "&type=2");
        word.setAudioUrlUk("https://dict.youdao.com/dictvoice?audio=" + word.getWord() + "&type=1");
        
        return word;
    }
    
    private String[] parseCSV(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        
        return result.toArray(new String[0]);
    }
    
    private Integer calculateLevel(Word word) {
        int collins = word.getCollinsStar() != null ? word.getCollinsStar() : 0;
        boolean isOxford = word.getIsOxford3000() != null && word.getIsOxford3000() == 1;
        
        if (collins >= 4 && isOxford) {
            return 1;
        } else if (collins >= 3 || isOxford) {
            return 2;
        } else if (collins >= 2) {
            return 3;
        } else if (collins >= 1) {
            return 4;
        } else {
            return 5;
        }
    }
    
    private Integer parseInt(String str) {
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
