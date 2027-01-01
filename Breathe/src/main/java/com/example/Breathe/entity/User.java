package com.example.Breathe.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "user")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String username;
    private String email;
    private String password;
    //Those two annotations tell JPA/Hibernate to store your enum fields as readable text instead of numeric ordinals
    @Enumerated(EnumType.STRING)
    private Role role;
    @Enumerated(EnumType.STRING)
    private AuthProvider provider;

    // Guarantees every newly created User gets an audit timestamp without repeating user.setCreatedAt(LocalDateTime.now()) everywhere.
    private LocalDateTime createdAt;
    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); }


// @PrePersist is a JPA lifecycle callback annotation.
// Whwnever ne user be created and saved before inseting the data in db it gets called and
//set value of time on inderting this data then gets saved without it u have to call it evertime
//(user.setCreatedAt(LocalDateTime.now()); this does the job automatically
//does not run when you update an existing row, so createdAt stays fixed forever for that use @PreUpdate on updating sets the new time value


// @PostPersist: after the INSERT
//@PostUpdate: after the UPDATE
//@PreRemove / @PostRemove: around a DELETE
//@PostLoad: after the entity is loaded from the DB
}
