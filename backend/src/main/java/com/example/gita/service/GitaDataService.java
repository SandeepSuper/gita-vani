package com.example.gita.service;

import com.example.gita.model.GitaVerse;
import com.example.gita.repository.GitaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class GitaDataService {

    private final GitaRepository gitaVerseRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // markers for speaker identification
    private static final String DHRITARAASHTRA_UVACHA = "धृतराष्ट्र उवाच";
    private static final String SANJAYA_UVACHA = "सञ्जय उवाच";
    private static final String ARJUNA_UVACHA = "अर्जुन उवाच";
    private static final String SHRI_BHAGAVAN_UVACHA = "श्रीभगवानुवाच";

    @Transactional
    public void populateDatabase() {
        String jsonUrl = "https://raw.githubusercontent.com/gita/gita/master/data/verse.json";
        try {
            log.info("Fetching Gita data from {}", jsonUrl);
            JsonNode rootNode = objectMapper.readTree(new URL(jsonUrl));

            if (rootNode.isArray()) {
                List<GitaVerse> versesToSave = new ArrayList<>();
                String currentSpeaker = "Narrator"; // Default catch-all, start of Ch1 is Dhritarashtra usually but
                                                    // verse 1.1 has the marker.

                // The JSON is likely a flat list of all verses.
                // We need to iterate carefully.
                // Note: The markers are usually IN the text of the verse itself or preceding
                // it.
                // Based on the 'text' field seen in planning: "धृतराष्ट्र
                // उवाच\n\nधर्मक्षेत्रे..."

                for (JsonNode node : rootNode) {
                    GitaVerse verse = new GitaVerse();
                    verse.setChapter(node.get("chapter_number").asInt());
                    verse.setVerse(node.get("verse_number").asInt());
                    verse.setSanskritText(node.get("text").asText());
                    verse.setTranslation(node.get("transliteration").asText()); // using transliteration as translation
                                                                                // placeholder for now or checking other
                                                                                // fields if available
                    // The sample showed 'word_meanings'. It didn't explicitly show English
                    // translation in that chunk,
                    // but we can map what we have.
                    // Wait, the user wants "Krishna give Arjun answer". We need the meaningful
                    // translation.
                    // The chunk showed: "word_meanings". "meaning" was not populated in the chunk 0
                    // example but might be in others.
                    // Let's use 'meaning' field if present, otherwise 'word_meanings'.
                    if (node.has("meaning")) {
                        verse.setMeaning(node.get("meaning").asText());
                    } else if (node.has("word_meanings")) {
                        verse.setMeaning(node.get("word_meanings").asText());
                    }

                    // Speaker detection
                    String text = verse.getSanskritText();
                    String transliteration = verse.getTranslation(); // transliteration

                    if (text != null) {
                        if (text.contains(DHRITARAASHTRA_UVACHA)) {
                            currentSpeaker = "Dhritarashtra";
                        } else if (text.contains(SANJAYA_UVACHA)) {
                            currentSpeaker = "Sanjaya";
                        } else if (text.contains(ARJUNA_UVACHA)) {
                            currentSpeaker = "Arjuna";
                        } else if (text.contains(SHRI_BHAGAVAN_UVACHA)) {
                            currentSpeaker = "Krishna";
                        }
                    }

                    // Fallback using transliteration if Sanskrit detection fails (sometimes encoded
                    // differently)
                    if (transliteration != null) {
                        String lowerTrans = transliteration.toLowerCase();
                        if (lowerTrans.contains("dhṛitarāśhtra uvācha"))
                            currentSpeaker = "Dhritarashtra";
                        else if (lowerTrans.contains("sañjaya uvācha"))
                            currentSpeaker = "Sanjaya";
                        else if (lowerTrans.contains("arjuna uvācha"))
                            currentSpeaker = "Arjuna";
                        else if (lowerTrans.contains("śhrī bhagavān uvācha")
                                || lowerTrans.contains("shri bhagavan uvacha"))
                            currentSpeaker = "Krishna";
                    }

                    verse.setSpeaker(currentSpeaker);
                    versesToSave.add(verse);
                }

                gitaVerseRepository.saveAll(versesToSave);
                log.info("Successfully saved {} verses.", versesToSave.size());
            }

        } catch (Exception e) {
            log.error("Error populating Gita database", e);
            throw new RuntimeException("Failed to populate data", e);
        }
    }
}
