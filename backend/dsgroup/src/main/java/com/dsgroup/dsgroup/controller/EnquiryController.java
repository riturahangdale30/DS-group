
package com.dsgroup.dsgroup.controller;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dsgroup.dsgroup.entity.Enquiry;
import com.dsgroup.dsgroup.repository.EnquiryRepository;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {

    private final EnquiryRepository enquiryRepository;

    public EnquiryController(EnquiryRepository enquiryRepository) {
        this.enquiryRepository = enquiryRepository;
    }

    // Save new enquiry
    @PostMapping
    public Enquiry saveEnquiry(@RequestBody Enquiry enquiry) {
        return enquiryRepository.save(enquiry);
    }

    // Get all enquiries
    @GetMapping
    public List<Enquiry> getAllEnquiries() {
        return enquiryRepository.findAll();
    }

    // Update Admission Status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateAdmissionStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Enquiry enquiry = enquiryRepository.findById(id)
                .orElse(null);

        if (enquiry == null) {
            return ResponseEntity.notFound().build();
        }

        String status = request.get("admissionStatus");

        if (status == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Admission status is required."));
        }

        status = status.trim().toUpperCase(Locale.ROOT);

        if (!status.equals("PENDING")
                && !status.equals("UNDER_REVIEW")
                && !status.equals("APPROVED")
                && !status.equals("REJECTED")) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid admission status."));
        }

        enquiry.setAdmissionStatus(status);
        enquiryRepository.save(enquiry);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Admission status updated successfully.",
                        "admissionStatus", status
                ));
    }

    // Delete enquiry by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnquiry(@PathVariable Long id) {
        if (!enquiryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        enquiryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
