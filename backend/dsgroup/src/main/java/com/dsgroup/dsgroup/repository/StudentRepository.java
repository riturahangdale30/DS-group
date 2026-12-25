
package com.dsgroup.dsgroup.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dsgroup.dsgroup.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByStudentId(String studentId);

    boolean existsByEnquiry_Id(Long enquiryId);

    Optional<Student> findByEnquiry_Id(Long enquiryId);
}
