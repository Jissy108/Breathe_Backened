package com.example.Breathe.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String token;             // random UUID

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
// With lazy when u need user only then query is ran if not like need expiry date
// then Hibernate runs it only and queries accordingly & puts  lightweight placeholder (proxy) in private User user;.
// The moment you call something like refreshToken.getUser().getEmail(), Hibernate fires a second query: SELECT * FROM user WHERE id = ?.
// With EAGER (the default for @ManyToOne): Hibernate would always fetch the full User row (via a JOIN or a second SELECT) every single time you load a RefreshToken—even if you never use user or are just deleting an expired token.

    private Instant expiryDate;
}