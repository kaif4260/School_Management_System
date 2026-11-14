
package com.school.schoolmanagementsystem.result;

import com.school.schoolmanagementsystem.result.dto.ResultResponseDTO;
import com.school.schoolmanagementsystem.security.User;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.school.schoolmanagementsystem.student.Student;
import com.school.schoolmanagementsystem.student.StudentRepository;
import com.school.schoolmanagementsystem.enrollment.StudentEnrollment;
import com.school.schoolmanagementsystem.enrollment.StudentEnrollmentRepository;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultService resultService;
    private final ResultPublicationService publicationService;
    private final StudentRepository studentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;

    public ResultController(
            ResultService resultService,
            ResultPublicationService publicationService,
            StudentRepository studentRepository,
            StudentEnrollmentRepository enrollmentRepository) {

        this.resultService = resultService;
        this.publicationService = publicationService;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    // GET RESULT
    @GetMapping("/enrollment/{enrollmentId}/examination/{examinationId}")
    public ResultResponseDTO getResult(
            @PathVariable Long enrollmentId,
            @PathVariable Long examinationId,
            Authentication authentication) {

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof User user)) {
            throw new AccessDeniedException(
                    "Unable to identify the authenticated user"
            );
        }

        // Students can access only their own results.
        if ("STUDENT".equals(user.getRole().name())) {

            Student student = studentRepository
                    .findByEmail(user.getEmail())
                    .orElseThrow(() -> new AccessDeniedException(
                            "No student profile is linked to this account"
                    ));

            StudentEnrollment enrollment = enrollmentRepository
                    .findById(enrollmentId)
                    .orElseThrow(() -> new AccessDeniedException(
                            "You are not authorized to access this result"
                    ));

            if (!enrollment.getStudent().getId().equals(student.getId())) {
                throw new AccessDeniedException(
                        "You are not authorized to access this result"
                );
            }
        }

        return resultService.getResult(enrollmentId, examinationId);
    }

    // PUBLISH RESULT - ADMIN ONLY
    @PostMapping("/enrollment/{enrollmentId}/examination/{examinationId}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> publishResult(
            @PathVariable Long enrollmentId,
            @PathVariable Long examinationId,
            Authentication authentication) {

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof User user)) {
            throw new AccessDeniedException(
                    "Unable to identify the authenticated user"
            );
        }

        publicationService.publishResult(
                enrollmentId,
                examinationId,
                user.getEmail()
        );

        return ResponseEntity.ok("Result published successfully");
    }
}