package org.stu.englishstudybyself.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "words")
public class Word {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String word;
    
    @Column(length = 2000)
    private String translation;
    
    @Column(length = 1000)
    private String phonetic;
    
    @Column(length = 5000)
    private String examples;
}
