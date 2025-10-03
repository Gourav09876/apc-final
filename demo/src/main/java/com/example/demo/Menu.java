
// package com.example.demo;

// import jakarta.persistence.Entity;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;
// import jakarta.persistence.Table;

// @Entity
// @Table(name = "menu_items")
// public class Menu {

//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;

//     private String name;
//     private int likes = 0;
//     private int dislikes = 0;
    
//     // This field was missing
//     private String dayOfWeek;

//     // --- Getters and Setters ---
    
//     public Long getId() {
//         return id;
//     }

//     public void setId(Long id) {
//         this.id = id;
//     }

//     public String getName() {
//         return name;
//     }

//     public void setName(String name) {
//         this.name = name;
//     }

//     public int getLikes() {
//         return likes;
//     }

//     public void setLikes(int likes) {
//         this.likes = likes;
//     }

//     public int getDislikes() {
//         return dislikes;
//     }

//     public void setDislikes(int dislikes) {
//         this.dislikes = dislikes;
//     }
    
//     // Getter and Setter for the new field
//     public String getDayOfWeek() {
//         return dayOfWeek;
//     }

//     public void setDayOfWeek(String dayOfWeek) {
//         this.dayOfWeek = dayOfWeek;
//     }
// }
package com.example.demo;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "menu_items")
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int likes = 0;
    private int dislikes = 0;

    @Column(nullable = false)
    private String dayOfWeek;

    // --- THIS IS THE CRITICAL LINE ---
    // It tells the database to automatically delete all votes for this item when the item itself is deleted.
    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserVote> votes;

    // Getters and Setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
    public int getDislikes() { return dislikes; }
    public void setDislikes(int dislikes) { this.dislikes = dislikes; }
    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public Set<UserVote> getVotes() { return votes; }
    public void setVotes(Set<UserVote> votes) { this.votes = votes; }
}

