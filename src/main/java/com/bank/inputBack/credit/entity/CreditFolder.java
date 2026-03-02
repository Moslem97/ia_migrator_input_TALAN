package com.bank.inputBack.credit.entity;

import com.bank.inputBack.credit.enums.CreditType;
import com.bank.inputBack.credit.enums.FolderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(name = "dossier_credit")
public class CreditFolder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // If Client is in another module, keep it as clientId (simple + safe)
    @Column(nullable = false)
    private Long clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CreditType typeCredit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FolderStatus statutDossier;

    private String agence;

    // Money fields
    @Column(precision = 19, scale = 3)
    private BigDecimal montantDemande;

    private Integer dureeMois;

    @Column(precision = 10, scale = 4)
    private BigDecimal tauxAnnuel;

    @Column(precision = 19, scale = 3)
    private BigDecimal apportPersonnel;

    @Column(precision = 19, scale = 3)
    private BigDecimal mensualiteEstimee;

    @Column(precision = 19, scale = 3)
    private BigDecimal revenuMensuelNet;

    @Column(precision = 19, scale = 3)
    private BigDecimal chargesMensuelles;

    private Boolean etape1Complete;
    private Boolean etape2Complete;
    private Boolean etape3Complete;

    private LocalDateTime dateCreation;
    private LocalDateTime dateMiseAJour;

    @OneToMany(mappedBy = "dossier", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DocumentDossier> documents = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.dateCreation = LocalDateTime.now();
        this.dateMiseAJour = LocalDateTime.now();
        if (statutDossier == null) statutDossier = StatutDossier.BROUILLON;
        if (etape1Complete == null) etape1Complete = false;
        if (etape2Complete == null) etape2Complete = false;
        if (etape3Complete == null) etape3Complete = false;
    }

    @PreUpdate
    public void preUpdate() {
        this.dateMiseAJour = LocalDateTime.now();
    }

    // Optional helpers (nice for consistency)
    public void addDocument(DocumentDossier doc) {
        documents.add(doc);
        doc.setDossier(this);
    }

    public void removeDocument(DocumentDossier doc) {
        documents.remove(doc);
        doc.setDossier(null);
    }
}
