package com.placement.service;

import com.placement.exception.BadRequestException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Student;
import com.placement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    public List<Student> searchAndFilterStudents(String keyword, String department, String status, Double minCgpa) {
        return studentRepository.searchAndFilter(keyword, department, status, minCgpa);
    }

    @Transactional
    public Student createStudent(Student student) {
        if (studentRepository.findByRollNumber(student.getRollNumber()).isPresent()) {
            throw new BadRequestException("Student with roll number '" + student.getRollNumber() + "' already exists.");
        }
        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            throw new BadRequestException("Student with email '" + student.getEmail() + "' already exists.");
        }
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, Student details) {
        Student student = getStudentById(id);

        studentRepository.findByRollNumber(details.getRollNumber()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BadRequestException("Roll number is already used by another student.");
            }
        });

        studentRepository.findByEmail(details.getEmail()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BadRequestException("Email is already used by another student.");
            }
        });

        student.setRollNumber(details.getRollNumber());
        student.setFullName(details.getFullName());
        student.setEmail(details.getEmail());
        student.setPhone(details.getPhone());
        student.setDepartment(details.getDepartment());
        student.setBatchYear(details.getBatchYear());
        student.setCgpa(details.getCgpa());
        student.setSkills(details.getSkills());
        student.setResumeUrl(details.getResumeUrl());
        student.setPlacementStatus(details.getPlacementStatus());
        student.setPlacedCompany(details.getPlacedCompany());
        student.setPlacedPackage(details.getPlacedPackage());
        student.setLinkedinUrl(details.getLinkedinUrl());
        student.setGithubUrl(details.getGithubUrl());
        if (details.getAvatarUrl() != null && !details.getAvatarUrl().isEmpty()) {
            student.setAvatarUrl(details.getAvatarUrl());
        }

        return studentRepository.save(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = getStudentById(id);
        studentRepository.delete(student);
    }
}
