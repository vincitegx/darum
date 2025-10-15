package com.darum.employee_service.employee;

import com.darum.employee_service.department.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByPublicId(UUID employeeId);

    Page<Employee> findByDepartment(Department department, PageRequest request);


    Page<Employee> findAllByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String search, String search1, Pageable pageable);
    @Query("SELECT e FROM Employee e WHERE e.department = :department AND (LOWER(e.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Employee> findAllByDepartmentAndSearch(@Param("department") Department department, @Param("search") String search, Pageable pageable);

    Optional<Employee> findByUserId(UUID userUUID);
}
