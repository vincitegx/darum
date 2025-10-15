package com.darum.employee_service.department;

import com.darum.employee_service.common.UserResponseMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private DepartmentMapper departmentMapper;

    @InjectMocks
    private DepartmentService departmentService;

    private Department department;
    private DepartmentResponse departmentResponse;
    private UUID departmentUUID;

    @BeforeEach
    void setUp() {
        departmentUUID = UUID.randomUUID();

        department = new Department();
        department.setId(1L);
        department.setPublicId(departmentUUID);
        department.setName("Engineering");

        departmentResponse = new DepartmentResponse();
        departmentResponse.setId(departmentUUID.toString());
        departmentResponse.setName("Engineering");
    }

    @Test
    void createDepartment_ShouldReturnDepartmentResponse_WhenValidRequest() {
        AddDepartmentRequest request = new AddDepartmentRequest();
        request.setName("Engineering");

        when(departmentRepository.existsByName("Engineering")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenReturn(department);
        when(departmentMapper.apply(department)).thenReturn(departmentResponse);

        DepartmentResponse result = departmentService.createDepartment(request);

        assertNotNull(result);
        assertEquals("Engineering", result.getName());
        verify(departmentRepository).existsByName("Engineering");
        verify(departmentRepository).save(any(Department.class));
        verify(departmentMapper).apply(department);
    }

    @Test
    void createDepartment_ShouldThrowException_WhenDepartmentNameExists() {
        AddDepartmentRequest request = new AddDepartmentRequest();
        request.setName("Engineering");

        when(departmentRepository.existsByName("Engineering")).thenReturn(true);

        DepartmentException exception = assertThrows(DepartmentException.class,
                () -> departmentService.createDepartment(request));

        assertEquals(UserResponseMessage.DEPARTMENT_NAME_ALREADY_EXIST.get("message"), exception.getMessage());
        verify(departmentRepository).existsByName("Engineering");
        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void updateDepartment_ShouldReturnUpdatedDepartment_WhenValidRequest() {
        UpdateDepartmentRequest request = new UpdateDepartmentRequest();
        request.setId(departmentUUID.toString());
        request.setName("Updated Engineering");

        when(departmentRepository.findByPublicId(departmentUUID)).thenReturn(Optional.of(department));
        when(departmentRepository.existsByName("Updated Engineering")).thenReturn(false);
        when(departmentRepository.save(department)).thenReturn(department);
        when(departmentMapper.apply(department)).thenReturn(departmentResponse);

        DepartmentResponse result = departmentService.updateDepartment(request);

        assertNotNull(result);
        verify(departmentRepository).findByPublicId(departmentUUID);
        verify(departmentRepository).existsByName("Updated Engineering");
        verify(departmentRepository).save(department);
    }

    @Test
    void updateDepartment_ShouldThrowException_WhenDepartmentNotFound() {
        UpdateDepartmentRequest request = new UpdateDepartmentRequest();
        request.setId(departmentUUID.toString());
        request.setName("Updated Engineering");

        when(departmentRepository.findByPublicId(departmentUUID)).thenReturn(Optional.empty());

        DepartmentException exception = assertThrows(DepartmentException.class,
                () -> departmentService.updateDepartment(request));

        assertEquals(UserResponseMessage.DEPARTMENT_NOT_FOUND.get("message"), exception.getMessage());
    }

    @Test
    void getDepartmentById_ShouldReturnDepartment_WhenValidId() {
        when(departmentRepository.findByPublicId(departmentUUID)).thenReturn(Optional.of(department));
        when(departmentMapper.apply(department)).thenReturn(departmentResponse);

        DepartmentResponse result = departmentService.getDepartmentById(departmentUUID.toString());

        assertNotNull(result);
        assertEquals(departmentUUID.toString(), result.getId());
        verify(departmentRepository).findByPublicId(departmentUUID);
    }

    @Test
    void deleteDepartment_ShouldDeleteDepartment_WhenValidId() {
        when(departmentRepository.existsByPublicId(departmentUUID)).thenReturn(true);

        departmentService.deleteDepartment(departmentUUID.toString());

        verify(departmentRepository).existsByPublicId(departmentUUID);
        verify(departmentRepository).deleteByPublicId(departmentUUID);
    }

    @Test
    void getAllDepartments_ShouldReturnPagedDepartments() {
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Department> departmentPage = new PageImpl<>(List.of(department));
        Page<DepartmentResponse> expectedResponse = new PageImpl<>(List.of(departmentResponse));

        when(departmentRepository.findAllByNameContainingIgnoreCase("test", pageRequest))
                .thenReturn(departmentPage);
        when(departmentMapper.apply(department)).thenReturn(departmentResponse);

        Page<DepartmentResponse> result = departmentService.getAllDepartments("test", 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(departmentRepository).findAllByNameContainingIgnoreCase("test", pageRequest);
    }
}