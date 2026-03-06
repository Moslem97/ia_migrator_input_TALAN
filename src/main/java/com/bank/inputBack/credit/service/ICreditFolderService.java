package com.bank.inputBack.credit.service;

import com.bank.inputBack.credit.dto.BankActionRefuserRequest;
import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;
import com.bank.inputBack.credit.dto.CreditFolderStep2Request;

import java.util.List;

public interface ICreditFolderService {

    CreditFolderIdResponse createDraft(CreditFolderRequest request);

    List<CreditFolderResponse> findAll();

    CreditFolderResponse findById(Long id);

    CreditFolderResponse completeStep1(Long id, CreditFolderStep1Request request);

    CreditFolderResponse completeStep2(Long id, CreditFolderStep2Request request);

    CreditFolderResponse submitFolder(Long id);

    CreditFolderResponse demarrerTraitement(Long id);

    CreditFolderResponse valider(Long id);

    CreditFolderResponse refuser(Long id, BankActionRefuserRequest request);

    CreditFolderResponse annuler(Long id);

    List<CreditFolderResponse> findByClientId(Long clientId);
}
