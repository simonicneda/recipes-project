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

    @Column(nullable = false, unique = true)
    private String email;

    // čuva se heširana lozinka, nikad prava
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    // postaje true tek kad korisnik potvrdi mejl
    @Column(nullable = false)
    private boolean enabled = false;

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
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
}