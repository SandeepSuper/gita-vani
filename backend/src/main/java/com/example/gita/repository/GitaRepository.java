package com.example.gita.repository;

import com.example.gita.model.GitaVerse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GitaRepository extends JpaRepository<GitaVerse, Long> {
    List<GitaVerse> findBySpeaker(String speaker);
}
