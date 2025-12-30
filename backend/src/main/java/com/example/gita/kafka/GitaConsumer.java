package com.example.gita.kafka;

import com.example.gita.config.KafkaConfig;
import com.example.gita.model.GitaVerse;
import com.example.gita.service.GitaService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Service;

@Service
public class GitaConsumer {

    @Autowired
    private GitaService gitaService;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaConfig.REQUEST_TOPIC)
    @SendTo
    public String listen(String request) throws JsonProcessingException {
        if ("GET_RANDOM_VERSE".equals(request)) {
            GitaVerse verse = gitaService.getRandomVerse();
            return objectMapper.writeValueAsString(verse);
        }
        return null;
    }
}
