package com.codekeys.auth.entite;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

import static jakarta.persistence.CascadeType.MERGE;


@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "validation")
public class Validation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private Instant activation;
    private Instant expiration;
    private Instant creation;
    @OneToOne(cascade = {MERGE, CascadeType.DETACH})
    private Utilisateur utilisateur;
}
