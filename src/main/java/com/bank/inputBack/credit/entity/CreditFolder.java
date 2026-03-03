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


    @Column(nullable = false)
    private Long clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CreditType typeCredit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FolderStatus folderStatus;

    private String agency;

    // Money fields
    @Column(precision = 19, scale = 3)
    private BigDecimal requestedAmount;

    private Integer durationInMonths;

    @Column(precision = 10, scale = 4)
    private BigDecimal annualRate;

    @Column(precision = 19, scale = 3)
    private BigDecimal personalContribution;

    @Column(precision = 19, scale = 3)
    private BigDecimal estimatedMonthlyPayment;

    @Column(precision = 19, scale = 3)
    private BigDecimal netMonthlyIncome;

    @Column(precision = 19, scale = 3)
    private BigDecimal monthlyCharges;

    private Boolean step1Complete;
    private Boolean step2Complete;
    private Boolean step3Complete;

    private LocalDateTime creationDate;
    private LocalDateTime lastUpdateDate;

    @OneToMany(mappedBy = "folder", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DocumentFolder> documents = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.creationDate = LocalDateTime.now();
        this.lastUpdateDate = LocalDateTime.now();
        if (folderStatus == null) folderStatus = FolderStatus.DRAFT;
        if (step1Complete == null) step1Complete = false;
        if (step2Complete == null) step2Complete = false;
        if (step3Complete == null) step3Complete = false;
    }

    @PreUpdate
    public void preUpdate() {
        this.lastUpdateDate = LocalDateTime.now();
    }

    // Optional helpers (nice for consistency)
    public void addDocument(DocumentFolder doc) {
        documents.add(doc);
        doc.setFolder(this);
    }

    public void removeDocument(DocumentFolder doc) {
        documents.remove(doc);
        doc.setFolder(null);
    }
}
