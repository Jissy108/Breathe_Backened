package com.example.Breathe.entity;

import jakarta.persistence.*;

@Entity
@Table(name ="default_ques")
public class defaultQues {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    private long ques_id;
    private String ans;
}
