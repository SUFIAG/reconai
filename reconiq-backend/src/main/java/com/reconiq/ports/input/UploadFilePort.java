package com.reconiq.ports.input;

import com.reconiq.domain.model.reconciliation.ReconciliationJob;

/**
 * Input port for file upload use case
 * Driving port - called by REST adapter
 */
public interface UploadFilePort {
    ReconciliationJob uploadFile(byte[] fileContent, String fileName, String uploadedBy);
}