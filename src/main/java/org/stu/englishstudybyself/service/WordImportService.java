package org.stu.englishstudybyself.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.stu.englishstudybyself.entity.Word;
import org.stu.englishstudybyself.repository.WordRepository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

@Service
public class WordImportService {
    
    @Autowired
    private WordRepository wordRepository;
    
    public int importWordsFromCsv(String filePath) throws IOException {
        int count = 0;
        
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    Word word = new Word();
                    word.setWord(parts[0].trim());
                    word.setTranslation(parts[1].trim());
                    
                    if (parts.length >= 3) {
                        word.setPhonetic(parts[2].trim());
                    }
                    
                    wordRepository.save(word);
                    count++;
                }
            }
        }
        
        return count;
    }
}
