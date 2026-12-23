package com.example.apisessoes.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_finish_sessions")
public class AnswerFinishSessions {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "finish_id")
    private UUID finishId;

    private String answer;

    @OneToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Information patient;
}
