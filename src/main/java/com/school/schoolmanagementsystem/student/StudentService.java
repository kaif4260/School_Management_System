package com.school.schoolmanagementsystem.student;

import com.school.schoolmanagementsystem.dto.PageResponse;
import com.school.schoolmanagementsystem.student.dto.StudentRequestDTO;
import com.school.schoolmanagementsystem.student.dto.StudentResponseDTO;
import com.school.schoolmanagementsystem.exception.DuplicateResourceException;
import com.school.schoolmanagementsystem.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.school.schoolmanagementsystem.security.Role;
import com.school.schoolmanagementsystem.security.User;
import com.school.schoolmanagementsystem.security.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // CREATE
    @Transactional
    public StudentResponseDTO createStudent(StudentRequestDTO request) {

        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Student with email " + request.getEmail() + " already exists"
            );
        }

        if (studentRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException(
                    "Student with phone " + request.getPhone() + " already exists"
            );
        }

        Student student = new Student();

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());
        student.setAddress(request.getAddress());

        Student savedStudent = studentRepository.save(student);

        User user = new User();

        user.setEmail(savedStudent.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRole(Role.STUDENT);
        user.setEnabled(true);

        userRepository.save(user);

        return convertToResponse(savedStudent);
    }

    // GET ALL
    public List<StudentResponseDTO> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET BY ID
    public StudentResponseDTO getStudentById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with id: " + id
                        ));

        return convertToResponse(student);
    }

    // UPDATE
    @Transactional
    public StudentResponseDTO updateStudent(
            Long id,
            StudentRequestDTO request) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with id: " + id
                        ));

        if (studentRepository.existsByEmailAndIdNot(
                request.getEmail(), id)) {

            throw new DuplicateResourceException(
                    "Another student already uses email "
                            + request.getEmail()
            );
        }

        if (studentRepository.existsByPhoneAndIdNot(
                request.getPhone(), id)) {

            throw new DuplicateResourceException(
                    "Another student already uses phone "
                            + request.getPhone()
            );
        }

        // Keep old email before updating
        String oldEmail = student.getEmail();

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());
        student.setAddress(request.getAddress());

        Student updatedStudent = studentRepository.save(student);

        // Find corresponding login account
        User user = userRepository.findByEmail(oldEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found for student: "
                                        + oldEmail
                        ));

        // Synchronize login email
        user.setEmail(updatedStudent.getEmail());

        // Update password only if supplied
        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            user.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );
        }

        userRepository.save(user);

        return convertToResponse(updatedStudent);
    }

    // GET LOGGED-IN STUDENT PROFILE
    public StudentResponseDTO getMyProfile(String email) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student profile not found for logged-in user"
                        ));

        return convertToResponse(student);
    }

    // DELETE
    @Transactional
    public void deleteStudent(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with id: " + id
                        ));

        String email = student.getEmail();

        // Delete student profile
        studentRepository.delete(student);

        // Delete login account
        userRepository.findByEmail(email)
                .ifPresent(userRepository::delete);


        studentRepository.deleteById(id);
    }

    // SEARCH + PAGINATION
    // SEARCH + PAGINATION
    public PageResponse<StudentResponseDTO> searchStudents(
            String keyword,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("firstName").ascending()
        );

        Page<Student> studentPage =
                studentRepository.searchStudents(
                        keyword == null ? "" : keyword.trim(),
                        pageable
                );

        List<StudentResponseDTO> students =
                studentPage.getContent()
                        .stream()
                        .map(this::convertToResponse)
                        .toList();

        return new PageResponse<>(
                students,
                studentPage.getNumber(),
                studentPage.getSize(),
                studentPage.getTotalElements(),
                studentPage.getTotalPages(),
                studentPage.isFirst(),
                studentPage.isLast()
        );
    }

    // FIND BY EMAIL
    public StudentResponseDTO getStudentByEmail(String email) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with email: " + email
                        ));

        return convertToResponse(student);
    }

    // FIND BY PHONE
    public StudentResponseDTO getStudentByPhone(String phone) {

        Student student = studentRepository.findByPhone(phone)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with phone: " + phone
                        ));

        return convertToResponse(student);
    }

    // ENTITY → DTO
    private StudentResponseDTO convertToResponse(Student student) {

        return new StudentResponseDTO(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getPhone(),
                student.getAddress()
        );
    }
}