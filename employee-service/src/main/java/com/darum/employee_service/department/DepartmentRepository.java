package com.darum.employee_service.department;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByName(String name);

    Optional<Department> findByPublicId(UUID id);

    Page<Department> findAllByNameContainingIgnoreCase(String search, PageRequest pageRequest);

    boolean existsByPublicId(UUID departmentUUID);

    void deleteByPublicId(UUID departmentUUID);
}
