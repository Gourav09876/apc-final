package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserVoteRepository extends JpaRepository<UserVote, Long> {

    // This is a custom method to find a specific vote by a user for a specific menu item
    Optional<UserVote> findByUserAndMenu(User user, Menu menu);

    // This finds all votes cast by a single user
    List<UserVote> findByUser(User user);
}