package com.example.gita.controller;

import com.example.gita.model.GitaVerse;
import com.example.gita.repository.GitaRepository;
import com.example.gita.service.GitaDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gita")
@RequiredArgsConstructor
public class GitaController {

    private final GitaDataService gitaDataService;
    private final GitaRepository gitaRepository;

    @GetMapping("/populate")
    public ResponseEntity<String> populateDatabase() {
        gitaDataService.populateDatabase();
        return ResponseEntity.ok("Populating database started/completed.");
    }

    @GetMapping("/krishna-arjun")
    public ResponseEntity<List<GitaVerse>> getKrishnaArjunVerses() {
        // Simple filter for verses spoken by Krishna.
        // In the future, we can ensure they are strictly "answers to Arjun",
        // but practically almost all Krishna verses in Gita are answers to Arjun.
        List<GitaVerse> verses = gitaRepository.findBySpeaker("Krishna");
        return ResponseEntity.ok(verses);
    }

    @GetMapping("/random")
    public ResponseEntity<GitaVerse> getRandomKrishnaVerse() {
        List<GitaVerse> verses = gitaRepository.findBySpeaker("Krishna");
        if (verses.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        GitaVerse randomVerse = verses.get(new java.util.Random().nextInt(verses.size()));
        return ResponseEntity.ok(randomVerse);
    }
}
