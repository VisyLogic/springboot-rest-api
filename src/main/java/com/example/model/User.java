package com.example.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "User entity representing a user in the system")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique identifier for the user", example = "1")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "User's full name", example = "John Doe")
    private String name;

    @Column(nullable = false, unique = true)
    @Schema(description = "User's email address", example = "john@example.com")
    private String email;

    @Column(nullable = false)
    @Schema(description = "User's phone number", example = "1234567890")
    private String phone;

    @Column(length = 500)
    @Schema(description = "User's address", example = "123 Main St, City, State")
    private String address;

    public User(Object o, String aliceWilliams, String mail, String number, String s) {
    }
}

