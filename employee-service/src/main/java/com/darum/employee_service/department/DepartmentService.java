package com.darum.employee_service.department;

import com.darum.employee_service.common.UserResponseMessage;
import com.darum.employee_service.util.BaseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    public DepartmentResponse createDepartment(AddDepartmentRequest request) {
        if (departmentRepository.existsByName(request.getName())) {
            log.error("Department name {} already registered", request.getName());
            throw new DepartmentException(UserResponseMessage.DEPARTMENT_NAME_ALREADY_EXIST.get("message"), UserResponseMessage.DEPARTMENT_NAME_ALREADY_EXIST.get("code"));
        }
        Department department = new Department();
        department.setName(request.getName());
        Department savedDepartment = departmentRepository.save(department);
        return departmentMapper.apply(savedDepartment);
    }

    public DepartmentResponse updateDepartment(UpdateDepartmentRequest request) {
        UUID departmentUUID = BaseUtil.convertStringToUUID(request.getId());
        Department existingDepartment = departmentRepository.findByPublicId(departmentUUID)
                .orElseThrow(() -> new DepartmentException(UserResponseMessage.DEPARTMENT_NOT_FOUND.get("message"), UserResponseMessage.DEPARTMENT_NOT_FOUND.get("code")));
        if (!existingDepartment.getName().equals(request.getName()) &&
                departmentRepository.existsByName(request.getName())) {
            log.error("Department name {} already exist", request.getName());
            throw new DepartmentException(UserResponseMessage.DEPARTMENT_NAME_ALREADY_EXIST.get("message"), UserResponseMessage.DEPARTMENT_NAME_ALREADY_EXIST.get("code"));
        }
        existingDepartment.setName(request.getName());
        Department updatedDepartment = departmentRepository.save(existingDepartment);
        return departmentMapper.apply(updatedDepartment);
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(String departmentId) {
        UUID departmentUUID = BaseUtil.convertStringToUUID(departmentId);
        Department department = departmentRepository.findByPublicId(departmentUUID)
                .orElseThrow(() -> new DepartmentException(UserResponseMessage.DEPARTMENT_NOT_FOUND.get("message"), UserResponseMessage.DEPARTMENT_NOT_FOUND.get("code")));
        return departmentMapper.apply(department);
    }

    @Transactional(readOnly = true)
    public Department getDepartment(String departmentId) {
        UUID departmentUUID = BaseUtil.convertStringToUUID(departmentId);
        return departmentRepository.findByPublicId(departmentUUID)
                .orElseThrow(() -> new DepartmentException(UserResponseMessage.DEPARTMENT_NOT_FOUND.get("message"), UserResponseMessage.DEPARTMENT_NOT_FOUND.get("code")));
    }

    @Transactional(readOnly = true)
    public Page<DepartmentResponse> getAllDepartments(String search, int pageNumber, int pageSize) {
        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return departmentRepository.findAllByNameContainingIgnoreCase(search, pageRequest).map(departmentMapper);
    }

    @Transactional
    public void deleteDepartment(String departmentId) {
        UUID departmentUUID = BaseUtil.convertStringToUUID(departmentId);
        if (!departmentRepository.existsByPublicId(departmentUUID)) {
            log.error("Department ID {} does not exist", departmentId);
            throw new DepartmentException(UserResponseMessage.DEPARTMENT_NOT_FOUND.get("message"), UserResponseMessage.DEPARTMENT_NOT_FOUND.get("code"));
        }
        departmentRepository.deleteByPublicId(departmentUUID);
    }
}
