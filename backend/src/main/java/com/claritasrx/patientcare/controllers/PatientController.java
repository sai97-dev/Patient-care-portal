package com.claritasrx.patientcare.controllers;

import com.claritasrx.patientcare.models.Patient;
import com.claritasrx.patientcare.services.PatientService;
import com.claritasrx.patientcare.services.InsuranceVerificationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;
    private final InsuranceVerificationService insuranceVerificationService;

    public PatientController(PatientService patientService,
                             InsuranceVerificationService insuranceVerificationService) {
        this.patientService = patientService;
        this.insuranceVerificationService = insuranceVerificationService;
    }

    /**
     * GET /api/patients/:id
     * Get full patient profile
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'PROVIDER', 'ADMIN')")
    public ResponseEntity<?> getPatient(@PathVariable UUID id) {
        return patientService.findById(id)
                .map(patient -> ResponseEntity.ok(Map.of("success", true, "data", patient)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT /api/patients/:id
     * Update patient profile details
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<?> updatePatient(@PathVariable UUID id,
                                           @Valid @RequestBody Patient updateData) {
        Patient updated = patientService.updatePatient(id, updateData);
        return ResponseEntity.ok(Map.of("success", true, "data", updated,
                "message", "Patient profile updated successfully"));
    }

    /**
     * GET /api/patients/:id/history
     * Get medical history for a patient (paginated)
     */
    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN')")
    public ResponseEntity<?> getMedicalHistory(
            @PathVariable UUID id,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        Page<?> history = patientService.getMedicalHistory(id, pageable);
        return ResponseEntity.ok(Map.of("success", true, "data", history.getContent(),
                "pagination", Map.of(
                        "page", history.getNumber(),
                        "size", history.getSize(),
                        "total", history.getTotalElements(),
                        "totalPages", history.getTotalPages()
                )));
    }

    /**
     * GET /api/patients/:id/lab-results
     * Get lab results for a patient
     */
    @GetMapping("/{id}/lab-results")
    @PreAuthorize("hasAnyRole('PATIENT', 'PROVIDER', 'ADMIN')")
    public ResponseEntity<?> getLabResults(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var labResults = patientService.getLabResults(id, page, size);
        return ResponseEntity.ok(Map.of("success", true, "data", labResults));
    }

    /**
     * POST /api/patients/:id/verify-insurance
     * Trigger insurance eligibility verification
     */
    @PostMapping("/{id}/verify-insurance")
    @PreAuthorize("hasAnyRole('PROVIDER', 'ADMIN', 'SUPPORT')")
    public ResponseEntity<?> verifyInsurance(@PathVariable UUID id) {
        var result = insuranceVerificationService.verifyEligibility(id);
        return ResponseEntity.ok(Map.of("success", true, "data", result));
    }

    /**
     * GET /api/patients (Admin only — paginated list)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> listPatients(
            @PageableDefault(size = 25) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        Page<Patient> patients = patientService.listPatients(search, status, pageable);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", patients.getContent(),
                "pagination", Map.of(
                        "page", patients.getNumber(),
                        "size", patients.getSize(),
                        "total", patients.getTotalElements(),
                        "totalPages", patients.getTotalPages()
                )
        ));
    }
}
