package com.bank.inputBack.credit.service;

import com.bank.inputBack.credit.dto.CreditFolderIdResponse;
import com.bank.inputBack.credit.dto.CreditFolderRequest;
import com.bank.inputBack.credit.dto.CreditFolderResponse;
import com.bank.inputBack.credit.dto.CreditFolderStep1Request;

import java.util.List;

public interface ICreditFolderService {

    CreditFolderIdResponse createDraft(CreditFolderRequest request);

    List<CreditFolderResponse> findAll();

    CreditFolderResponse findById(Long id);

    CreditFolderResponse completeStep1(Long id, CreditFolderStep1Request request);
}
