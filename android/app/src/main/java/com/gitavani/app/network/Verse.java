package com.gitavani.app.network;

public class Verse {
    private Long id;
    private Integer chapter;
    private Integer verse;
    private String sanskritText;
    private String translation;
    private String meaning;
    private String translationHindi;
    private String meaningHindi;

    public Long getId() {
        return id;
    }

    public Integer getChapter() {
        return chapter;
    }

    public Integer getVerse() {
        return verse;
    }

    public String getSanskritText() {
        return sanskritText;
    }

    public String getTranslation() {
        return translation;
    }

    public String getMeaning() {
        return meaning;
    }

    public String getTranslationHindi() {
        return translationHindi;
    }

    public String getMeaningHindi() {
        return meaningHindi;
    }
}
