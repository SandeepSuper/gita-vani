import json
import urllib.request
import re

def escape_sql(text):
    if not text:
        return ""
    return text.replace("'", "''").replace("\\", "\\\\")

STOPLIST = {
    # Pronouns
    "उसने", "इसने", "किसने", "जिसने", "हमने", "तुमने", "मैंने", "आपने", "इन्होंने", "उन्होंने", "जिन्होंने", "किन्होंने",
    "उसको", "इसको", "किसको", "जिसको", "हमको", "तुमको", "मुझको", "आपको", "इनको", "उनको", "जिनको", "किनको",
    "उससे", "इससे", "किससे", "जिससे", "हमसे", "तुमसे", "मुझसे", "आपसे", "इनसे", "उनसे", "जिनसे", "किनसे",
    "उसमें", "इसमें", "किसमें", "जिसमें", "हममें", "तुममें", "मुझमें", "आपमें", "इनमें", "उनमें", "जिनमें", "किनमें",
    "उसका", "इसका", "किसका", "जिसका", "हमका", "तुमका", "मुझका", "आपका", "इनका", "उनका", "जिनका", "किनका",
    "उसकी", "इसकी", "किसकी", "जिसकी", "हमकी", "तुमकी", "मुझकी", "आपकी", "इनकी", "उनकी", "जिनकी", "किनकी",
    "उसके", "इसके", "किसके", "जिसके", "हमके", "तुमके", "मुझके", "आपके", "इनके", "उनके", "जिनके", "किनके",
    "जिसके", "तिसके", "किसके",
    
    # Common Verbs (Infinitives/Oblique)
    "करने", "मरने", "जीने", "खाने", "पीने", "सोने", "जाने", "आने", "लेने", "देने", 
    "कहने", "सुनने", "रहने", "सहने", "बहने", "उठने", "बैठने", "चलने", "फिरने",
    "लगने", "रखने", "बनने", "रुकने", "झुकने", "गिरने", "पड़ने", "लड़ने", "डरने",
    "करने", "भरने", "हरने", "तरने", "होने", "पाने", "जानने", "मानने",
    
    # Common words
    "कैसे", "वैसे", "जैसे", "ऐसे", "सबसे", "क्योंकि", "ताकि", "जबकि", "नकि",
    "अपने", "सपने", "इतने", "उतने", "कितने", "जितने", "सामने", "दोनों", "तीनों", "चारों",
    "देखो", "रुको", "फेको", "सीखो", "लड़की", "खिड़की"
}

SUFFIXES = ["को", "से", "ने", "की", "का", "में", "पर", "के", "लिए"]

def build_vocab(verses, definitions, commentaries):
    # Collect all words to see what exists as a standalone token
    vocab = set()
    
    def add_to_vocab(txt):
        if not txt: return
        # Simple split by whitespace and punctuation roughly
        tokens = re.split(r'[\s\u0964\u0965,;:.?!"]+', txt)
        for t in tokens:
            if t: vocab.add(t)

    for v in verses:
        add_to_vocab(v.get("text", ""))
        add_to_vocab(v.get("word_meanings", ""))
    
    for k, v in definitions.items():
        add_to_vocab(v)
        
    for k, v in commentaries.items():
        add_to_vocab(v)
        
    return vocab

def clean_hindi_text(text, vocab):
    if not text: return ""
    
    # Tokenize to process word by word
    # We use a pattern that keeps delimiters to reconstruct later
    parts = re.split(r'([\s\u0964\u0965,;:.?!"]+)', text)
    
    cleaned_parts = []
    
    for p in parts:
        word = p
        
        # Check if this word needs splitting
        # It must be Hindi characters, length > 2
        # And match a suffix
        
        # Heuristic 1: Plurals with Anusvara (e.g., लड़कोंने -> लड़कों ने)
        # Matches ending in ों + suffix
        for s in SUFFIXES:
            if word.endswith("ों" + s) and word not in STOPLIST:
                 # It's overwhelmingly likely a plural noun + postposition
                 word = word[:-len(s)] + " " + s
                 break
        
        # Heuristic 2: Known Vocab Check
        # If word is like "अर्जुनको", and "अर्जुन" is in vocab, and "अर्जुनको" not in stoplist
        curr_word = word # might have been modified by Heuristic 1
        original_word = p
        
        if curr_word == original_word: # Only run if not already split
            for s in SUFFIXES:
                if curr_word.endswith(s) and len(curr_word) > len(s) + 1:
                    base = curr_word[:-len(s)]
                    
                    # CONDITIONS TO SPLIT:
                    # 1. Full word is NOT in Stoplist
                    # 2. Base word IS in Vocab (meaning we've seen it standalone)
                    # 3. Base word is not obviously a prefix like 'अ' (handled by length check > 1+len)
                    
                    if curr_word not in STOPLIST and base in vocab:
                         word = base + " " + s
                         break
        
        cleaned_parts.append(word)
        
    return "".join(cleaned_parts)



def generate_data_sql():
    verse_url = "https://raw.githubusercontent.com/gita/gita/main/data/verse.json"
    translation_url = "https://raw.githubusercontent.com/gita/gita/main/data/translation.json"
    commentary_url = "https://raw.githubusercontent.com/gita/gita/main/data/commentary.json"
    
    print("Fetching verses...")
    with urllib.request.urlopen(verse_url) as url:
        verses_data = json.loads(url.read().decode())
        
    print("Fetching translations...")
    with urllib.request.urlopen(translation_url) as url:
        translations_data = json.loads(url.read().decode())

    print("Fetching commentaries...")
    with urllib.request.urlopen(commentary_url) as url:
        commentaries_data = json.loads(url.read().decode())

    # Create maps for English and Hindi translations
    print("Processing translations and commentaries...")
    meaning_map_en = {}
    meaning_map_hi = {}
    commentary_map_en = {}
    commentary_map_hi = {}
    
    # Target authors
    target_author_en = "Swami Sivananda"
    target_author_hi = "Swami Ramsukhdas"
    # Alternative Hindi commentary if Ramsukhdas is missing or to append
    target_author_hi_alt = "Swami Chinmayananda" 

    # Process Translations
    for t in translations_data:
        vid = t.get("verse_id")
        lang = t.get("lang")
        author = t.get("authorName")
        desc = t.get("description", "")
        
        if lang == "english":
            if author == target_author_en:
                meaning_map_en[vid] = desc
            elif vid not in meaning_map_en:
                meaning_map_en[vid] = desc
        
        elif lang == "hindi":
            if author == target_author_hi:
                meaning_map_hi[vid] = desc
            elif vid not in meaning_map_hi:
                meaning_map_hi[vid] = desc

    # Process Commentaries
    for c in commentaries_data:
        vid = c.get("verse_id")
        lang = c.get("lang")
        author = c.get("authorName")
        desc = c.get("description", "")
        
        if lang == "english":
            if author == target_author_en:
                commentary_map_en[vid] = desc
        elif lang == "hindi":
            if author == target_author_hi:
                commentary_map_hi[vid] = desc
            elif author == target_author_hi_alt and vid not in commentary_map_hi:
                 commentary_map_hi[vid] = desc

    # Speaker markers (exact matches from JSON)
    markers = {
        "Dhritarashtra": ["धृतराष्ट्र उवाच", "Dhritarashtra uvacha", "dhṛitarāśhtra uvācha"],
        "Sanjaya": ["सञ्जय उवाच", "Sanjaya uvacha", "sañjaya uvācha"],
        "Arjuna": ["अर्जुन उवाच", "Arjuna uvacha", "arjuna uvācha"],
        "Krishna": ["श्रीभगवानुवाच", "Sri Bhagavan uvacha", "śhrī bhagavān uvācha", "bhagavān uvācha"],
    }

    current_speaker = "Narrator"
    
    # --- NEW: Build Vocab first ---
    print("Building vocabulary for smart cleaning...")
    vocab = build_vocab(verses_data, meaning_map_hi, commentary_map_hi)
    print(f"Vocab size: {len(vocab)}")
    
    # Pre-calculate speaker map to avoid repeated looping
    verse_speakers = {}
    for verse in verses_data:
        text = verse.get("text", "")
        transliteration = verse.get("transliteration", "")
        check_text = (text or "") + " " + (transliteration or "")
        
        detected = None
        if check_text:
             for speaker, ms in markers.items():
                for m in ms:
                    if m in check_text:
                        detected = speaker
                        break
                if detected: break
        verse_speakers[verse.get("id")] = detected

    sql_file_path = "backend/src/main/resources/data.sql"
    
    print(f"Generating {sql_file_path}...")
    with open(sql_file_path, "w", encoding="utf-8") as f:
        # Clear table first (optional, but good for data.sql)
        # f.write("DELETE FROM gita_verse;\n") # Usually data.sql is run on empty DB or with schema-creation
        
        for verse in verses_data:
            chapter = verse.get("chapter_number")
            verse_num = verse.get("verse_number")
            text = verse.get("text", "")
            transliteration = verse.get("transliteration", "")
            word_meanings = verse.get("word_meanings", "")
            verse_id = verse.get("id")
            
            # Detect Speaker
            detected_speaker = verse_speakers.get(verse_id)
            if detected_speaker:
                current_speaker = detected_speaker
            
            # Determine contents - English
            prose_meaning_en = meaning_map_en.get(verse_id, "")
            combined_meaning_en = prose_meaning_en
            if word_meanings:
                combined_meaning_en += "\n\n(Word Meanings: " + word_meanings.strip() + ")"
            
            comm_en = commentary_map_en.get(verse_id, "")
            if comm_en:
                 combined_meaning_en += "\n\nCommentary:\n" + comm_en

            # Determine contents - Hindi
            prose_meaning_hi = meaning_map_hi.get(verse_id, "")
            combined_meaning_hi = prose_meaning_hi
            
            comm_hi = commentary_map_hi.get(verse_id, "")
            if comm_hi:
                 combined_meaning_hi += "\n\nभावार्थ:\n" + comm_hi

            # MANUAL FIXES (Global String Replace for Robustness)
            MANUAL_FIXES = {
                "अर्जुनको": "अर्जुन को",
                "सेनाकी": "सेना की",
                "कपटसे": "कपट से",
                "आदिने": "आदि ने",
                "युद्धकी": "युद्ध की",
                "अपर्याप्तं": "अपर्याप्तं", # No fix needed
                "भीष्माभिरक्षितम्": "भीष्म अभिरक्षितम्", # Maybe? split sanskrit compounds? No, user said Hindi.
                "दुर्योधनस्तदा": "दुर्योधनः तदा", # Saskrit sandhi. Keep it?
            }
            # Only fix Hindi Text specific issues requested
            
            # Apply Manual Fixes
            for bad, good in MANUAL_FIXES.items():
                combined_meaning_hi = combined_meaning_hi.replace(bad, good)

            # Clean the Hindi text!
            cleaned_meaning_hi = clean_hindi_text(combined_meaning_hi, vocab)

            # Safe strings
            safe_speaker = escape_sql(current_speaker)
            safe_sanskrit = escape_sql(text)
            safe_translation = escape_sql(transliteration)
            safe_meaning_en = escape_sql(combined_meaning_en)
            safe_meaning_hi = escape_sql(cleaned_meaning_hi)
            
            # Leaving translation_hindi empty for now as we don't have a source, using meaning_hindi for the Hindi toggle
            safe_translation_hi = "" 

            insert_sql = (
                f"INSERT INTO gita_verse (chapter, verse, speaker, sanskrit_text, translation, meaning, meaning_hindi, translation_hindi) "
                f"VALUES ({chapter}, {verse_num}, '{safe_speaker}', '{safe_sanskrit}', '{safe_translation}', '{safe_meaning_en}', '{safe_meaning_hi}', '{safe_translation_hi}');\n"
            )
            f.write(insert_sql)
            
    print("Done.")

if __name__ == "__main__":
    generate_data_sql()
