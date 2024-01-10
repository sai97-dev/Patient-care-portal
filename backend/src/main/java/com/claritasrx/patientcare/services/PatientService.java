package com.claritasrx.patientcare.services;

import com.claritasrx.patientcare.models.Patient;
import com.claritasrx.patientcare.repositories.PatientRepository;
import com.claritasrx.patientcare.repositories.MedicalHistoryRepository;
import com.claritasrx.patientcare.repositories.LabResultRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PatientService {

    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final MedicalHistoryRepository medicalHistoryRepository;
    private final LabResultRepository labResultRepository;
    private final AuditService auditService;

    public PatientService(PatientRepository patientRepository,
                          MedicalHistoryRepository medicalHistoryRepository,
                          LabResultRepository labResultRepository,
                          AuditService auditService) {
        this.patientRepository = patientRepository;
        this.medicalHistoryRepository = medicalHistoryRepository;
        this.labResultRepository = labResultRepository;
        this.auditService = auditService;
    }

    /**
     * Find patient by ID — cached for 5 minutes
     */
    @Cacheable(value = "patients", key = "#id")
    @Transactional(readOnly = true)
    public Optional<Patient> findById(UUID id) {
        logger.info("Fetching patient record: {}", id);
        auditService.logAccess("PATIENT_PROFILE_VIEW", "patient", id.toString());
        return patientRepository.findById(id);
    }

    /**
     * Update patient profile and evict cache
     */
    @CacheEvict(value = "patients", key = "#id")
    public Patient updatePatient(UUID id, Patient updateData) {
        Patient existing = patientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + id));

        if (updateData.getFirstName() != null) existing.setFirstName(updateData.getFirstName());
        if (updateData.getLastName() != null) existing.setLastName(updateData.getLastName());
        if (updateData.getEmail() != null) existing.setEmail(updateData.getEmail());
        if (updateData.getPhoneNumber() != null) existing.setPhoneNumber(updateData.getPhoneNumber());
        if (updateData.getAddress() != null) existing.setAddress(updateData.getAddress());
        if (updateData.getInsuranceProvider() != null) existing.setInsuranceProvider(updateData.getInsuranceProvider());
        if (updateData.getInsuranceMemberId() != null) existing.setInsuranceMemberId(updateData.getInsuranceMemberId());

        Patient saved = patientRepository.save(existing);
        auditService.logModification("PATIENT_PROFILE_UPDATE", "patient", id.toString());
        logger.info("Updated patient record: {}", id);
        return saved;
    }

    /**
     * Retrieve paginated medical history
     */
    @Transactional(readOnly = true)
    public Page<?> getMedicalHistory(UUID patientId, Pageable pageable) {
        patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + patientId));

        auditService.logAccess("MEDICAL_HISTORY_VIEW", "patient", patientId.toString());
        return medicalHistoryRepository.findByPatientIdOrderByCreatedAtDesc(patientId, pageable);
    }

    /**
     * Retrieve paginated lab results
     */
    @Transactional(readOnly = true)
    public Page<?> getLabResults(UUID patientId, int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 50));
        auditService.logAccess("LAB_RESULTS_VIEW", "patient", patientId.toString());
        return labResultRepository.findByPatientIdOrderByResultDateDesc(patientId, pageable);
    }

    /**
     * List all patients with optional search/filter (Admin only)
     */
    @Transactional(readOnly = true)
    public Page<Patient> listPatients(String search, String status, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return patientRepository.searchByNameOrMrn(search.trim(), pageable);
        }
        if (status != null && !status.isBlank()) {
            Patient.PatientStatus patientStatus = Patient.PatientStatus.valueOf(status.toUpperCase());
            return patientRepository.findByStatus(patientStatus, pageable);
        }
        return patientRepository.findAll(pageable);
    }
}
