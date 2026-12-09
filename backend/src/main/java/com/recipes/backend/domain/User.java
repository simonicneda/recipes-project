package com.recipes.backend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String profileImage;
    private String region;

    @Column(length = 500)
    private String bio;

    public User() {}

    public User(String username, String profileImage, String region, String bio) {
        this.username = username;
        this.profileImage = profileImage;
        this.region = region;
        this.bio = bio;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
}