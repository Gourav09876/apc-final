package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {
    // This will find all suggestions submitted by a specific user
    List<Suggestion> findBySubmittedBy(String username);
}