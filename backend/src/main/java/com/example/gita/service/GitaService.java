package com.example.gita.service;

import com.example.gita.model.GitaVerse;
import com.example.gita.repository.GitaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class GitaService {

    @Autowired
    private GitaRepository gitaRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final Random random = new Random();

    public GitaVerse getRandomVerse() {
        // Try to get total count from Redis
        Object cachedCount = redisTemplate.opsForValue().get("verse_count");
        Long count = null;
        if (cachedCount instanceof Number) {
            count = ((Number) cachedCount).longValue();
        }

        if (count == null) {
            count = gitaRepository.count();
            redisTemplate.opsForValue().set("verse_count", count);
        }

        if (count == 0)
            return null;

        // In a real app with large ID gaps, we'd use a better random strategy like
        // PageRequest
        // For this demo with sequential IDs (mostly), we pick a random ID.
        // Or better, fetch all IDs once and cache them.
        // For simplicity: Fetch all and pick one (efficient for small dataset)

        List<GitaVerse> allVerses = gitaRepository.findAll();
        if (allVerses.isEmpty())
            return null;

        return allVerses.get(random.nextInt(allVerses.size()));
    }
}
