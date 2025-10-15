package com.darum.employee_service.employee;

import com.darum.employee_service.auth.CreateUserServiceClient;
import com.darum.employee_service.auth.CreateUserRequest;
import com.darum.employee_service.auth.DeleteUserServiceClient;
import com.darum.employee_service.auth.UserMapper;
import com.darum.employee_service.common.UserResponseMessage;
import com.darum.employee_service.department.Department;
import com.darum.employee_service.department.DepartmentService;
import com.darum.employee_service.security.AuthenticatedUser;
import com.darum.employee_service.util.BaseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final UserMapper userMapper;
    private final DepartmentService departmentService;
    private final CreateUserServiceClient createUserServiceClient;
    private final DeleteUserServiceClient deleteUserServiceClient;

    public Page<EmployeeResponse> getAllEmployees(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return employeeRepository.findAllByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(search, search,pageable)
                .map(employeeMapper);
    }

    public EmployeeResponse getEmployeeById(String employeeId) {
        System.out.println("EMPLOYEE ID: "+ employeeId );
        UUID employeeUUID = BaseUtil.convertStringToUUID(employeeId);
        Employee employee = employeeRepository.findByPublicId(employeeUUID)
                .orElseThrow(() -> new EmployeeException(UserResponseMessage.EMPLOYEE_NOT_FOUND.get("message"), UserResponseMessage.EMPLOYEE_NOT_FOUND.get("code")));
        return employeeMapper.apply(employee);
    }

    @Transactional
    public EmployeeResponse addEmployee(AddEmployeeRequest request) {
        Department department = departmentService.getDepartment(request.getDepartmentId());
        CreateUserRequest user = userMapper.apply(request);
        String userId = createUserServiceClient.createUser(user);
        UUID userUUID = BaseUtil.convertStringToUUID(userId);
        EmployeeStatus employeeStatus = BaseUtil.convertStringToEmployeeStatus(request.getStatus().toUpperCase());
        Employee employee = employeeMapper.toEntity(request, employeeStatus, department, userUUID);
        employee.setDepartment(department);
        Employee savedEmployee = employeeRepository.save(employee);
        return employeeMapper.apply(savedEmployee);
    }

    @Transactional
    public EmployeeResponse updateEmployee(UpdateEmployeeRequest request) {
        UUID employeeUUID = BaseUtil.convertStringToUUID(request.getEmployeeId());
        Employee existingEmployee = employeeRepository.findByPublicId(employeeUUID)
                .orElseThrow(() -> new EmployeeException(UserResponseMessage.EMPLOYEE_NOT_FOUND.get("message"), UserResponseMessage.EMPLOYEE_NOT_FOUND.get("code")));
        EmployeeStatus employeeStatus = BaseUtil.convertStringToEmployeeStatus(request.getStatus());
        existingEmployee.setFirstName(request.getFirstName());
        existingEmployee.setLastName(request.getLastName());
        existingEmployee.setEmployeeStatus(employeeStatus);
        Department department = departmentService.getDepartment(request.getDepartmentId());
        existingEmployee.setDepartment(department);
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return employeeMapper.apply(updatedEmployee);
    }

    @Transactional
    public void deleteEmployee(String employeeId) {
        UUID employeeUUID = BaseUtil.convertStringToUUID(employeeId);
        Employee employee = employeeRepository.findByPublicId(employeeUUID)
                .orElseThrow(() -> new EmployeeException(UserResponseMessage.EMPLOYEE_NOT_FOUND.get("message"), UserResponseMessage.EMPLOYEE_NOT_FOUND.get("code")));
        deleteUserServiceClient.deleteUser(employee.getUserId().toString());
        employeeRepository.delete(employee);
    }

    public Page<EmployeeResponse> getEmployeesByDepartment(String search, int pageNumber, int pageSize,AuthenticatedUser authenticatedUser) {
        String userId = authenticatedUser.getId();
        UUID userUUID = BaseUtil.convertStringToUUID(userId);
        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize);
        Employee employee = employeeRepository.findByUserId(userUUID).orElseThrow(() -> new EmployeeException(UserResponseMessage.EMPLOYEE_NOT_FOUND.get("message"), UserResponseMessage.EMPLOYEE_NOT_FOUND.get("code")));
        Page<Employee> employees = employeeRepository.findAllByDepartmentAndSearch(employee.getDepartment(),search, pageRequest);
        return employees.map(employeeMapper);
    }
}
