package com.bank.inputBack.credit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(name = "document_dossier")
public class DocumentFolder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // owning side
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dossier_id", nullable = false)
    private CreditFolder dossier;

    @Column(nullable = false)
    private String nomFichier;

    @Column(nullable = false)
    private String cheminStockage;

    private LocalDateTime dateDepot;

    @PrePersist
    public void prePersist() {
        this.dateDepot = LocalDateTime.now();
    }
}