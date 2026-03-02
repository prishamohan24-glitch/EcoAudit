package com.ecoaudit.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "users") // "user" is a reserved keyword in some SQL dialects
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Username is no longer unique, it's just a display name
    @Column(nullable = false)
    private String username;

    // --- NEW/MODIFIED ---
    // Email is now the unique identifier
    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    // We can add more fields here later, like companyName

    // This links the User to their data entries
    // mappedBy = "user" means the 'user' field in OperationalData owns the relationship
    // cascade = CascadeType.ALL means if a user is deleted, all their data is also deleted.
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OperationalData> operationalDataList;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }
}
