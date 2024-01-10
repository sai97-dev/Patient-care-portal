package com.claritasrx.patientcare.services;

import com.claritasrx.patientcare.models.Appointment;
import com.claritasrx.patientcare.repositories.AppointmentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    private static final String APPOINTMENT_TOPIC = "appointment.events";
    private static final int SLOT_DURATION_MINUTES = 30;

    private final AppointmentRepository appointmentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final AuditService auditService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              KafkaTemplate<String, Object> kafkaTemplate,
                              AuditService auditService) {
        this.appointmentRepository = appointmentRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.auditService = auditService;
    }

    /**
     * List appointments with optional filters
     */
    @Transactional(readOnly = true)
    public Page<Appointment> listAppointments(UUID patientId, UUID providerId, String status,
                                               LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return appointmentRepository.findWithFilters(patientId, providerId, status,
                startDate != null ? startDate.atStartOfDay() : null,
                endDate != null ? endDate.atTime(23, 59, 59) : null,
                pageable);
    }

    /**
     * Book a new appointment and publish Kafka event
     */
    public Appointment bookAppointment(Appointment appointment) {
        // Check for scheduling conflicts
        boolean conflict = appointmentRepository.existsByProviderIdAndAppointmentDateBetweenAndStatusNot(
                appointment.getProviderId(),
                appointment.getAppointmentDate().minusMinutes(1),
                appointment.getAppointmentDate().plusMinutes(appointment.getDurationMinutes()),
                Appointment.AppointmentStatus.CANCELLED
        );

        if (conflict) {
            throw new IllegalStateException("Provider is not available at the requested time slot");
        }

        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        Appointment saved = appointmentRepository.save(appointment);

        // Publish booking event for notification service
        publishAppointmentEvent("APPOINTMENT_BOOKED", saved);
        auditService.logModification("APPOINTMENT_BOOKED", "appointment", saved.getId().toString());

        logger.info("Appointment booked: {} for patient: {}", saved.getId(), saved.getPatient().getId());
        return saved;
    }

    /**
     * Update appointment details
     */
    public Appointment updateAppointment(UUID id, Appointment updateData) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found: " + id));

        if (existing.getStatus() == Appointment.AppointmentStatus.COMPLETED ||
            existing.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot modify a completed or cancelled appointment");
        }

        if (updateData.getAppointmentDate() != null) existing.setAppointmentDate(updateData.getAppointmentDate());
        if (updateData.getNotes() != null) existing.setNotes(updateData.getNotes());
        if (updateData.getReason() != null) existing.setReason(updateData.getReason());
        if (updateData.getStatus() != null) existing.setStatus(updateData.getStatus());
        if (updateData.getIsVirtual() != null) existing.setIsVirtual(updateData.getIsVirtual());

        Appointment updated = appointmentRepository.save(existing);
        publishAppointmentEvent("APPOINTMENT_UPDATED", updated);

        return updated;
    }

    /**
     * Cancel appointment and notify patient
     */
    public void cancelAppointment(UUID id, String reason) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found: " + id));

        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        if (reason != null) appointment.setNotes(reason);
        appointmentRepository.save(appointment);

        publishAppointmentEvent("APPOINTMENT_CANCELLED", appointment);
        auditService.logModification("APPOINTMENT_CANCELLED", "appointment", id.toString());
        logger.info("Appointment cancelled: {}", id);
    }

    /**
     * Get available time slots for a provider on a specific date
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAvailableSlots(UUID providerId, LocalDate date) {
        LocalDateTime startOfDay = date.atTime(8, 0);   // 8:00 AM
        LocalDateTime endOfDay = date.atTime(17, 0);    // 5:00 PM

        List<Appointment> booked = appointmentRepository.findByProviderIdAndAppointmentDateBetween(
                providerId, startOfDay, endOfDay);

        Set<LocalDateTime> bookedSlots = new HashSet<>();
        for (Appointment appt : booked) {
            if (appt.getStatus() != Appointment.AppointmentStatus.CANCELLED) {
                bookedSlots.add(appt.getAppointmentDate());
            }
        }

        List<Map<String, Object>> slots = new ArrayList<>();
        LocalDateTime slot = startOfDay;
        while (slot.isBefore(endOfDay)) {
            boolean available = !bookedSlots.contains(slot);
            slots.add(Map.of("time", slot.toString(), "available", available));
            slot = slot.plusMinutes(SLOT_DURATION_MINUTES);
        }

        return slots;
    }

    /**
     * Scheduled: Send reminders for appointments 24 hours in advance
     */
    @Scheduled(cron = "0 0 8 * * *") // Run daily at 8 AM
    public void sendAppointmentReminders() {
        LocalDateTime tomorrow = LocalDateTime.now().plusHours(24);
        LocalDateTime tomorrowEnd = tomorrow.plusHours(1);

        List<Appointment> upcoming = appointmentRepository.findByAppointmentDateBetweenAndReminderSentFalse(
                tomorrow, tomorrowEnd);

        for (Appointment appointment : upcoming) {
            publishAppointmentEvent("APPOINTMENT_REMINDER", appointment);
            appointment.setReminderSent(true);
            appointmentRepository.save(appointment);
        }

        logger.info("Sent reminders for {} appointments", upcoming.size());
    }

    private void publishAppointmentEvent(String eventType, Appointment appointment) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", eventType);
        event.put("appointmentId", appointment.getId());
        event.put("patientId", appointment.getPatient().getId());
        event.put("providerId", appointment.getProviderId());
        event.put("appointmentDate", appointment.getAppointmentDate().toString());
        event.put("timestamp", LocalDateTime.now().toString());

        kafkaTemplate.send(APPOINTMENT_TOPIC, appointment.getId().toString(), event);
    }
}
