package com.darum.employee_service.employee;

import com.darum.employee_service.auth.CreateUserRequest;
import com.darum.employee_service.auth.CreateUserServiceClient;
import com.darum.employee_service.auth.DeleteUserServiceClient;
import com.darum.employee_service.auth.UserMapper;
import com.darum.employee_service.department.Department;
import com.darum.employee_service.department.DepartmentService;
import com.darum.employee_service.security.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private DepartmentService departmentService;

    @Mock
    private CreateUserServiceClient createUserServiceClient;

    @Mock
    private DeleteUserServiceClient deleteUserServiceClient;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;
    private EmployeeResponse employeeResponse;
    private Department department;
    private UUID employeeUUID;
    private UUID userUUID;
    private AuthenticatedUser authenticatedUser;

    @BeforeEach
    void setUp() {
        employeeUUID = UUID.randomUUID();
        userUUID = UUID.randomUUID();

        department = new Department();
        department.setId(1L);
        department.setPublicId(UUID.randomUUID());
        department.setName("Engineering");

        employee = Employee.builder()
                .id(1L)
                .publicId(employeeUUID)
                .userId(userUUID)
                .firstName("John")
                .lastName("Doe")
                .employeeStatus(EmployeeStatus.ACTIVE)
                .department(department)
                .build();

        employeeResponse = new EmployeeResponse();
        employeeResponse.setId(employeeUUID.toString());
        employeeResponse.setUserId(userUUID.toString());
        employeeResponse.setFirstName("John");
        employeeResponse.setLastName("Doe");
        employeeResponse.setStatus("ACTIVE");

        authenticatedUser = new AuthenticatedUser(
                userUUID.toString(),
                "john.doe@example.com",
                List.of(new SimpleGrantedAuthority("ROLE_MANAGER"))
        );
    }

    @Test
    void addEmployee_ShouldReturnEmployeeResponse_WhenValidRequest() {
        AddEmployeeRequest request = new AddEmployeeRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john.doe@example.com");
        request.setStatus("ACTIVE");
        request.setDepartmentId(department.getPublicId().toString());
        request.setPassword("password");
        request.setRole("ROLE_EMPLOYEE");

        CreateUserRequest createUserRequest = new CreateUserRequest();
        createUserRequest.setEmail("john.doe@example.com");
        createUserRequest.setPassword("password");
        createUserRequest.setRole("ROLE_EMPLOYEE");

        when(departmentService.getDepartment(department.getPublicId().toString())).thenReturn(department);
        when(userMapper.apply(request)).thenReturn(createUserRequest);
        when(createUserServiceClient.createUser(createUserRequest)).thenReturn(userUUID.toString());
        when(employeeMapper.toEntity(request, EmployeeStatus.ACTIVE, department, userUUID)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.apply(employee)).thenReturn(employeeResponse);

        EmployeeResponse result = employeeService.addEmployee(request);

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(departmentService).getDepartment(department.getPublicId().toString());
        verify(createUserServiceClient).createUser(createUserRequest);
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateEmployee_ShouldReturnUpdatedEmployee_WhenValidRequest() {
        UpdateEmployeeRequest request = new UpdateEmployeeRequest();
        request.setEmployeeId(employeeUUID.toString());
        request.setFirstName("Jane");
        request.setLastName("Doe");
        request.setStatus("ACTIVE");
        request.setDepartmentId(department.getPublicId().toString());

        when(employeeRepository.findByPublicId(employeeUUID)).thenReturn(Optional.of(employee));
        when(departmentService.getDepartment(department.getPublicId().toString())).thenReturn(department);
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.apply(employee)).thenReturn(employeeResponse);

        EmployeeResponse result = employeeService.updateEmployee(request);

        assertNotNull(result);
        verify(employeeRepository).findByPublicId(employeeUUID);
        verify(departmentService).getDepartment(department.getPublicId().toString());
        verify(employeeRepository).save(employee);
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee_WhenValidId() {
        when(employeeRepository.findByPublicId(employeeUUID)).thenReturn(Optional.of(employee));
        when(employeeMapper.apply(employee)).thenReturn(employeeResponse);

        EmployeeResponse result = employeeService.getEmployeeById(employeeUUID.toString());

        assertNotNull(result);
        assertEquals(employeeUUID.toString(), result.getId());
        verify(employeeRepository).findByPublicId(employeeUUID);
    }

    @Test
    void deleteEmployee_ShouldDeleteEmployee_WhenValidId() {
        when(employeeRepository.findByPublicId(employeeUUID)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(employeeUUID.toString());

        verify(employeeRepository).findByPublicId(employeeUUID);
        verify(deleteUserServiceClient).deleteUser(userUUID.toString());
        verify(employeeRepository).delete(employee);
    }

    @Test
    void getEmployeesByDepartment_ShouldReturnPagedEmployees() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<Employee> employeePage = new PageImpl<>(List.of(employee));
        Page<EmployeeResponse> expectedResponse = new PageImpl<>(List.of(employeeResponse));

        when(employeeRepository.findByUserId(userUUID)).thenReturn(Optional.of(employee));
        when(employeeRepository.findAllByDepartmentAndSearch(department, "john", pageRequest))
                .thenReturn(employeePage);
        when(employeeMapper.apply(employee)).thenReturn(employeeResponse);

        Page<EmployeeResponse> result = employeeService.getEmployeesByDepartment("john", 0, 10, authenticatedUser);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(employeeRepository).findByUserId(userUUID);
        verify(employeeRepository).findAllByDepartmentAndSearch(department, "john", pageRequest);
    }

    @Test
    void getAllEmployees_ShouldReturnPagedEmployees() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Employee> employeePage = new PageImpl<>(List.of(employee));
        Page<EmployeeResponse> expectedResponse = new PageImpl<>(List.of(employeeResponse));

        when(employeeRepository.findAllByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase("john", "john", pageable))
                .thenReturn(employeePage);
        when(employeeMapper.apply(employee)).thenReturn(employeeResponse);

        Page<EmployeeResponse> result = employeeService.getAllEmployees("john", 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(employeeRepository).findAllByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase("john", "john", pageable);
    }
}