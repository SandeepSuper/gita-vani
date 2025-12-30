package com.example.gita.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GitaVerse implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer chapter;
    private Integer verse;

    @Column(length = 100)
    private String speaker;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String sanskritText;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String translation;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String meaning;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String translationHindi;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String meaningHindi;
}
