package org.stu.englishstudybyself.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "word")
public class Word {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 100)
    private String word;
    
    @Column(name = "phonetic_uk", length = 50)
    private String phoneticUk;
    
    @Column(name = "phonetic_us", length = 50)
    private String phoneticUs;
    
    @Column(columnDefinition = "TEXT")
    private String translation;
    
    @Column(columnDefinition = "TEXT")
    private String definition;
    
    @Column
    private Integer level;
    
    @Column(name = "collins_star")
    private Integer collinsStar;
    
    @Column(name = "is_oxford3000")
    private Integer isOxford3000;
    
    @Column
    private Integer frequency;
    
    @Column(name = "example_sentence", columnDefinition = "TEXT")
    private String exampleSentence;
    
    @Column(name = "word_root", length = 200)
    private String wordRoot;
    
    @Column(name = "word_exchange", length = 200)
    private String wordExchange;
    
    @Column(name = "audio_url_uk", length = 500)
    private String audioUrlUk;
    
    @Column(name = "audio_url_us", length = 500)
    private String audioUrlUs;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
