package com.example.student_service.service;

import com.example.student_service.dto.StudentRequest;
import com.example.student_service.dto.StudentResponse;
import com.example.student_service.entity.Student;
import com.example.student_service.exception.DuplicateStudentException;
import com.example.student_service.exception.StudentNotFoundException;
import com.example.student_service.mapper.StudentMapper;
import com.example.student_service.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository repository;
    private final StudentMapper mapper;

    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        validateUniqueEmail(request.getEmail(), null);
        validateUniquePhone(request.getPhone(), null);

        Student student = mapper.toEntity(request);
        Student saved = repository.save(student);

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        Student student = findStudentById(id);
        return mapper.toResponse(student);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public String deleteStudent(Long id) {
        Student student = findStudentById(id);
        repository.delete(student);

        return "Successfully deleted student";
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudentById(id);
        validateUniqueEmail(request.getEmail(), id);
        validateUniquePhone(request.getPhone(), id);

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());

        Student updated = repository.save(student);

        return mapper.toResponse(updated);
    }

    private Student findStudentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
    }

    private void validateUniqueEmail(String email, Long currentStudentId) {
        validateUnique(repository.findByEmail(email), currentStudentId, "Email already exists");
    }

    private void validateUniquePhone(String phone, Long currentStudentId) {
        validateUnique(repository.findByPhone(phone), currentStudentId, "Phone already exists");
    }

    private void validateUnique(Optional<Student> existing, Long currentStudentId, String message) {
        existing.filter(student -> !student.getId().equals(currentStudentId))
                .ifPresent(student -> {
                    throw new DuplicateStudentException(message);
                });
    }
}
