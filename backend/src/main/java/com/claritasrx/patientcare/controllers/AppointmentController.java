package com.claritasrx.patientcare.controllers;

import com.claritasrx.patientcare.models.Appointment;
import com.claritasrx.patientcare.services.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /**
     * GET /api/appointments
     * List appointments with optional filters
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'PROVIDER', 'ADMIN')")
    public ResponseEntity<?> listAppointments(
            @RequestParam(required = false) UUID patientId,
            @RequestParam(required = false) UUID providerId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 20, sort = "appointmentDate") Pageable pageable) {

        Page<Appointment> appointments = appointmentService.listAppointments(
                patientId, providerId, status, startDate, endDate, pageable);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", appointments.getContent(),
                "pagination", Map.of(
                        "page", appointments.getNumber(),
                        "size", appointments.getSize(),
                        "total", appointments.getTotalElements(),
                        "totalPages", appointments.getTotalPages()
                )
        ));
    }

    /**
     * POST /api/appointments
     * Book a new appointment
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'PROVIDER', 'ADMIN')")
    public ResponseEntity<?> bookAppointment(@Valid @RequestBody Appointment appointment) {
        Appointment booked = appointmentService.bookAppointment(appointment);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("success", true, "data", booked,
                        "message", "Appointment booked successfully"));
    }

    /**
     * PUT /api/appointments/:id
     * Update appointment details or status
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'PROVIDER', 'ADMIN')")
    public ResponseEntity<?> updateAppointment(@PathVariable UUID id,
                                               @Valid @RequestBody Appointment updateData) {
        Appointment updated = appointmentService.updateAppointment(id, updateData);
        return ResponseEntity.ok(Map.of("success", true, "data", updated));
    }

    /**
     * DELETE /api/appointments/:id
     * Cancel an appointment
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'PROVIDER', 'ADMIN')")
    public ResponseEntity<?> cancelAppointment(@PathVariable UUID id,
                                               @RequestParam(required = false) String reason) {
        appointmentService.cancelAppointment(id, reason);
        return ResponseEntity.ok(Map.of("success", true, "message", "Appointment cancelled successfully"));
    }

    /**
     * GET /api/appointments/availability
     * Check provider availability for a given date range
     */
    @GetMapping("/availability")
    @PreAuthorize("hasAnyRole('PATIENT', 'PROVIDER', 'ADMIN')")
    public ResponseEntity<?> checkAvailability(
            @RequestParam UUID providerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        var slots = appointmentService.getAvailableSlots(providerId, date);
        return ResponseEntity.ok(Map.of("success", true, "data", slots));
    }
}
