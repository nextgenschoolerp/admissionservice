package com.kvs.erp.admission.controller;

import com.kvs.erp.admission.config.AdmissionPerms;
import com.kvs.erp.admission.dto.ApplicantDocumentResponse;
import com.kvs.erp.admission.dto.VerifyDocumentRequest;
import com.kvs.erp.admission.enums.DocumentType;
import com.kvs.erp.admission.service.ApplicantDocumentService;
import com.kvs.core.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Controller for the applicant document vault.
 * Covers user story:
 * US-02004: Upload mandatory birth certificates and transfer records to the document vault
 * Actor: Entrance Exam Evaluator (US-02044, US-02084); School Principal (US-02024, US-02064)
 */
@RestController
@Slf4j
@RequestMapping("/api/v1/admissions")
public class ApplicantDocumentController {

    @Autowired
    private ApplicantDocumentService documentService;

    /**
     * Upload a document (birth certificate, transfer certificate, ...) to the vault (US-02004).
     *
     * @param enquiryId    the enquiry UUID
     * @param documentType the document type
     * @param file         PDF, JPEG or PNG file
     * @return 201 Created with stored document metadata
     */
    @PostMapping(value = "/enquiries/{enquiryId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize(AdmissionPerms.ENQUIRIES_2_MANAGE)
    public ResponseEntity<ApiResponse<ApplicantDocumentResponse>> uploadDocument(
            @PathVariable("enquiryId") UUID enquiryId,
            @RequestParam("documentType") DocumentType documentType,
            @RequestPart("file") MultipartFile file) {
        log.info("Request to upload {} for enquiry: {}", documentType, enquiryId);
        ApplicantDocumentResponse response = documentService.uploadDocument(enquiryId, documentType, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded to the vault successfully", response));
    }

    /**
     * List the vault documents of an enquiry.
     *
     * @param enquiryId the enquiry UUID
     * @return 200 OK with documents
     */
    @GetMapping("/enquiries/{enquiryId}/documents")
    @PreAuthorize(AdmissionPerms.EVALUATION_RUBRICS_VIEW)
    public ResponseEntity<ApiResponse<List<ApplicantDocumentResponse>>> listDocuments(
            @PathVariable("enquiryId") UUID enquiryId) {
        log.info("Request to list vault documents for enquiry: {}", enquiryId);
        return ResponseEntity.ok(ApiResponse.success(documentService.listDocuments(enquiryId)));
    }

    /**
     * Download one vault document's file (used to copy it to the student profile on enrolment).
     *
     * @param enquiryId  the enquiry UUID
     * @param documentId the document UUID
     * @return 200 OK with the file bytes
     */
    @GetMapping("/enquiries/{enquiryId}/documents/{documentId}/file")
    @PreAuthorize(AdmissionPerms.EVALUATION_RUBRICS_VIEW)
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable("enquiryId") UUID enquiryId,
            @PathVariable("documentId") UUID documentId) {
        return documentService.documentFile(enquiryId, documentId);
    }

    /**
     * Verify or reject a vault document.
     *
     * @param documentId the document UUID
     * @param request    the verification decision
     * @return 200 OK with the updated document
     */
    @PatchMapping("/documents/{documentId}/verification")
    @PreAuthorize(AdmissionPerms.DOCUMENT_FOLLOW_UPS_MANAGE)
    public ResponseEntity<ApiResponse<ApplicantDocumentResponse>> verifyDocument(
            @PathVariable("documentId") UUID documentId,
            @Valid @RequestBody VerifyDocumentRequest request) {
        log.info("Request to mark document {} as {}", documentId, request.getVerificationStatus());
        ApplicantDocumentResponse response = documentService.verifyDocument(documentId, request);
        return ResponseEntity.ok(ApiResponse.success("Document verification updated successfully", response));
    }
}
