package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.model.RestaurantModel;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.DuplicateResourceException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository repository;

    // Constructor injection (recommended)
    public RestaurantService(RestaurantRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with id: " + id));
    }

    public Student createStudent(Student student) {
        // Business logic: Check for duplicate email
        if (repository.findByEmail(student.getEmail()).isPresent()) {
            throw new DuplicateResourceException(
                    "Student already exists with email: " + student.getEmail());
        }

        return repository.save(student);
    }

    public Student updateStudent(Long id, Student updatedStudent) {
        // First, check if student exists (throws exception if not found)
        Student existing = getStudentById(id);

        // Check if new email conflicts with another student
        if (!existing.getEmail().equals(updatedStudent.getEmail())) {
            repository.findByEmail(updatedStudent.getEmail())
                    .ifPresent(student -> {
                        throw new DuplicateResourceException(
                                "Email already in use: " + updatedStudent.getEmail());
                    });
        }

        // Update fields
        existing.setName(updatedStudent.getName());
        existing.setEmail(updatedStudent.getEmail());
        existing.setAge(updatedStudent.getAge());

        return repository.save(existing);
    }

    public void deleteStudent(Long id) {
        // Check if exists before deleting
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Student not found with id: " + id);
        }
        repository.deleteById(id);
    }
}