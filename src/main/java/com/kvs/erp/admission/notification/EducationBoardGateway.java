package com.kvs.erp.admission.notification;

import com.kvs.erp.admission.enums.TcVerificationResult;

import java.time.LocalDate;

/**
 * Lookup of transfer certificates in the issuing education board's registry (US-02017).
 */
public interface EducationBoardGateway {

    BoardLookupResult verifyTransferCertificate(String board, String tcNumber, String candidateName, String previousSchoolName);

    record BoardLookupResult(TcVerificationResult result, String boardReference, String issuingSchool, LocalDate issueDate,
                             String message) {
    }
}
