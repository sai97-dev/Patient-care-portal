package com.claritasrx.patientcare.services;

import com.claritasrx.patientcare.models.Patient;
import com.claritasrx.patientcare.repositories.PatientRepository;
import com.claritasrx.patientcare.repositories.MedicalHistoryRepository;
import com.claritasrx.patientcare.repositories.LabResultRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PatientService Unit Tests")
class PatientServiceTest {

    @Mock private PatientRepository patientRepository;
    @Mock private MedicalHistoryRepository medicalHistoryRepository;
    @Mock private LabResultRepository labResultRepository;
    @Mock private AuditService auditService;

    @InjectMocks
    private PatientService patientService;

    private Patient testPatient;
    private UUID patientId;

    @BeforeEach
    void setUp() {
        patientId = UUID.randomUUID();
        testPatient = new Patient();
        testPatient.setId(patientId);
        testPatient.setFirstName("John");
        testPatient.setLastName("Doe");
        testPatient.setEmail("john.doe@email.com");
        testPatient.setDateOfBirth(LocalDate.of(1985, 5, 15));
        testPatient.setMrn("MRN-001234");
        testPatient.setStatus(Patient.PatientStatus.ACTIVE);
    }

    @Test
    @DisplayName("findById should return patient when exists")
    void findById_ReturnsPatient_WhenExists() {
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(testPatient));

        Optional<Patient> result = patientService.findById(patientId);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(patientId);
        assertThat(result.get().getFirstName()).isEqualTo("John");
        verify(auditService).logAccess(eq("PATIENT_PROFILE_VIEW"), eq("patient"), anyString());
    }

    @Test
    @DisplayName("findById should return empty when patient not found")
    void findById_ReturnsEmpty_WhenNotFound() {
        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        Optional<Patient> result = patientService.findById(patientId);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("updatePatient should update allowed fields and save")
    void updatePatient_UpdatesFields_WhenPatientExists() {
        Patient updateData = new Patient();
        updateData.setFirstName("Jonathan");
        updateData.setPhoneNumber("555-1234");

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(testPatient));
        when(patientRepository.save(any(Patient.class))).thenAnswer(i -> i.getArgument(0));

        Patient updated = patientService.updatePatient(patientId, updateData);

        assertThat(updated.getFirstName()).isEqualTo("Jonathan");
        assertThat(updated.getPhoneNumber()).isEqualTo("555-1234");
        assertThat(updated.getLastName()).isEqualTo("Doe"); // unchanged
        verify(patientRepository).save(any(Patient.class));
        verify(auditService).logModification(eq("PATIENT_PROFILE_UPDATE"), eq("patient"), anyString());
    }

    @Test
    @DisplayName("updatePatient should throw when patient not found")
    void updatePatient_ThrowsException_WhenNotFound() {
        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.updatePatient(patientId, new Patient()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Patient not found");

        verify(patientRepository, never()).save(any());
    }

    @Test
    @DisplayName("getMedicalHistory should throw when patient not found")
    void getMedicalHistory_ThrowsException_WhenPatientNotFound() {
        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.getMedicalHistory(patientId, null))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
