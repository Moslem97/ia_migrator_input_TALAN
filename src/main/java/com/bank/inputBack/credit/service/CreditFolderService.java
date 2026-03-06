package com.bank.inputBack.credit.service;

import com.bank.inputBack.client.repository.ClientRepository;
import com.bank.inputBack.common.exception.ConflictException;
import com.bank.inputBack.common.exception.ResourceNotFoundException;
import com.bank.inputBack.credit.dto.BankActionRefuserRequest;
import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;
import com.bank.inputBack.credit.dto.CreditFolderStep2Request;
import com.bank.inputBack.credit.entity.CreditFolder;
import com.bank.inputBack.credit.enums.FolderStatus;
import com.bank.inputBack.credit.repository.CreditFolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditFolderService implements ICreditFolderService {

    private static final String DOSSIER_NOT_FOUND = "Dossier crédit introuvable avec l'id : ";

    private final CreditFolderRepository creditFolderRepository;
    private final ClientRepository clientRepository;

    @Override
    @Transactional
    public CreditFolderIdResponse createDraft(CreditFolderRequest request) {
        Long clientId = request.getClientId();
        if (clientId == null) {
            throw new ResourceNotFoundException("L'identifiant du client est obligatoire");
        }
        if (!clientRepository.existsById(clientId)) {
            throw new ResourceNotFoundException("Client introuvable avec l'id : " + clientId);
        }

        CreditFolder folder = CreditFolder.builder()
                .clientId(clientId)
                .typeCredit(request.getTypeCredit())
                .folderStatus(FolderStatus.DRAFT)
                .agency(request.getAgency())
                .requestedAmount(request.getRequestedAmount())
                .durationInMonths(request.getDurationInMonths())
                .annualRate(request.getAnnualRate())
                .personalContribution(request.getPersonalContribution())
                .netMonthlyIncome(request.getNetMonthlyIncome())
                .monthlyCharges(request.getMonthlyCharges())
                .build();
        CreditFolder saved = creditFolderRepository.save(folder);
        return CreditFolderIdResponse.builder()
                .id(saved.getId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CreditFolderResponse> findAll() {
        return creditFolderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CreditFolderResponse findById(Long id) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));
        return toResponse(folder);
    }

    @Override
    @Transactional
    public CreditFolderResponse completeStep1(Long id, CreditFolderStep1Request request) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));

        folder.setClientId(request.getClientId());
        folder.setTypeCredit(request.getTypeCredit());
        folder.setStep1Complete(true);

        CreditFolder updated = creditFolderRepository.save(folder);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public CreditFolderResponse completeStep2(Long id, CreditFolderStep2Request request) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));

        folder.setRequestedAmount(request.getRequestedAmount());
        folder.setDurationInMonths(request.getDurationInMonths());
        folder.setAnnualRate(request.getAnnualRate());
        folder.setPersonalContribution(request.getPersonalContribution());
        folder.setNetMonthlyIncome(request.getNetMonthlyIncome());
        folder.setMonthlyCharges(request.getMonthlyCharges());
        folder.setStep2Complete(true);

        CreditFolder updated = creditFolderRepository.save(folder);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public CreditFolderResponse submitFolder(Long id) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));

        if (folder.getFolderStatus() != FolderStatus.DRAFT) {
            throw new ConflictException(
                    "Impossible de soumettre : le dossier n'est pas en statut DRAFT (statut actuel : "
                    + folder.getFolderStatus() + ")");
        }

        if (!Boolean.TRUE.equals(folder.getStep1Complete())
                || !Boolean.TRUE.equals(folder.getStep2Complete())
                || !Boolean.TRUE.equals(folder.getStep3Complete())) {
            throw new ConflictException(
                    "Impossible de soumettre : toutes les étapes doivent être complètes");
        }

        if (folder.getDocuments() == null || folder.getDocuments().isEmpty()) {
            throw new ConflictException(
                    "Impossible de soumettre : au moins un document est requis");
        }

        folder.setFolderStatus(FolderStatus.SUBMITTED);
        CreditFolder updated = creditFolderRepository.save(folder);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public CreditFolderResponse demarrerTraitement(Long id) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));

        if (folder.getFolderStatus() != FolderStatus.SUBMITTED) {
            throw new ConflictException(
                    "Impossible de démarrer le traitement : le dossier doit être en statut SUBMITTED (statut actuel : "
                    + folder.getFolderStatus() + ")");
        }

        folder.setFolderStatus(FolderStatus.IN_PROGRESS);
        return toResponse(creditFolderRepository.save(folder));
    }

    @Override
    @Transactional
    public CreditFolderResponse valider(Long id) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));

        if (folder.getFolderStatus() != FolderStatus.IN_PROGRESS) {
            throw new ConflictException(
                    "Impossible de valider : le dossier doit être en statut IN_PROGRESS (statut actuel : "
                    + folder.getFolderStatus() + ")");
        }

        folder.setFolderStatus(FolderStatus.APPROVED);
        return toResponse(creditFolderRepository.save(folder));
    }

    @Override
    @Transactional
    public CreditFolderResponse refuser(Long id, BankActionRefuserRequest request) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));

        if (folder.getFolderStatus() != FolderStatus.IN_PROGRESS) {
            throw new ConflictException(
                    "Impossible de refuser : le dossier doit être en statut IN_PROGRESS (statut actuel : "
                    + folder.getFolderStatus() + ")");
        }

        folder.setFolderStatus(FolderStatus.REJECTED);
        folder.setMotifRefus(request.getMotif());
        return toResponse(creditFolderRepository.save(folder));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CreditFolderResponse> findByClientId(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResourceNotFoundException("Client introuvable avec l'id : " + clientId);
        }
        return creditFolderRepository.findByClientId(clientId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CreditFolderResponse annuler(Long id) {
        CreditFolder folder = creditFolderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        DOSSIER_NOT_FOUND + id));

        if (folder.getFolderStatus() == FolderStatus.APPROVED
                || folder.getFolderStatus() == FolderStatus.REJECTED
                || folder.getFolderStatus() == FolderStatus.CANCELLED) {
            throw new ConflictException(
                    "Impossible d'annuler : le dossier est en statut " + folder.getFolderStatus());
        }

        folder.setFolderStatus(FolderStatus.CANCELLED);
        return toResponse(creditFolderRepository.save(folder));
    }

  
    private CreditFolderResponse toResponse(CreditFolder folder) {
        return CreditFolderResponse.builder()
                .id(folder.getId())
                .clientId(folder.getClientId())
                .typeCredit(folder.getTypeCredit())
                .folderStatus(folder.getFolderStatus())
                .agency(folder.getAgency())
                .requestedAmount(folder.getRequestedAmount())
                .durationInMonths(folder.getDurationInMonths())
                .annualRate(folder.getAnnualRate())
                .personalContribution(folder.getPersonalContribution())
                .estimatedMonthlyPayment(folder.getEstimatedMonthlyPayment())
                .netMonthlyIncome(folder.getNetMonthlyIncome())
                .monthlyCharges(folder.getMonthlyCharges())
                .step1Complete(folder.getStep1Complete())
                .step2Complete(folder.getStep2Complete())
                .step3Complete(folder.getStep3Complete())
                .motifRefus(folder.getMotifRefus())
                .creationDate(folder.getCreationDate())
                .lastUpdateDate(folder.getLastUpdateDate())
                .build();
    }
}
