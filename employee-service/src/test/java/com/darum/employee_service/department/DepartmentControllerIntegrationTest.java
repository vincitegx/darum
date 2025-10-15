package com.darum.employee_service.department;

import com.darum.employee_service.config.TestSecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DepartmentController.class)
@Import(TestSecurityConfig.class)
@WithMockUser(roles = "ADMIN")
class DepartmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @Autowired
    private ObjectMapper objectMapper;

    private DepartmentResponse departmentResponse;
    private UUID departmentUUID;

    @BeforeEach
    void setUp() {
        departmentUUID = UUID.randomUUID();

        departmentResponse = new DepartmentResponse();
        departmentResponse.setId(departmentUUID.toString());
        departmentResponse.setName("Engineering");
    }

    @Test
    void createDepartment_ShouldReturnCreated_WhenValidRequest() throws Exception {
        AddDepartmentRequest request = new AddDepartmentRequest();
        request.setName("HR");

        when(departmentService.createDepartment(any(AddDepartmentRequest.class)))
                .thenReturn(departmentResponse);

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Engineering"))
                .andExpect(jsonPath("$.id").value(departmentUUID.toString()));
    }

    @Test
    void createDepartment_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        AddDepartmentRequest request = new AddDepartmentRequest();
        request.setName("");

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllDepartments_ShouldReturnDepartments() throws Exception {
        Page<DepartmentResponse> departmentPage = new PageImpl<>(List.of(departmentResponse));
        when(departmentService.getAllDepartments(anyString(), anyInt(), anyInt()))
                .thenReturn(departmentPage);

        mockMvc.perform(get("/api/departments")
                        .param("page", "0")
                        .param("size", "10")
                        .param("search", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Engineering"));
    }

    @Test
    void getDepartmentById_ShouldReturnDepartment_WhenValidId() throws Exception {
        when(departmentService.getDepartmentById(departmentUUID.toString()))
                .thenReturn(departmentResponse);
        mockMvc.perform(get("/api/departments/{departmentId}", departmentUUID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Engineering"))
                .andExpect(jsonPath("$.id").value(departmentUUID.toString()));
    }

    @Test
    void updateDepartment_ShouldReturnUpdatedDepartment_WhenValidRequest() throws Exception {
        UpdateDepartmentRequest request = new UpdateDepartmentRequest();
        request.setId(departmentUUID.toString());
        request.setName("Systems");

        when(departmentService.updateDepartment(any(UpdateDepartmentRequest.class)))
                .thenReturn(departmentResponse);

        mockMvc.perform(put("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Engineering"));
    }

    @Test
    void deleteDepartment_ShouldReturnNoContent_WhenValidId() throws Exception {
        doNothing().when(departmentService).deleteDepartment(departmentUUID.toString());
        mockMvc.perform(delete("/api/departments/{departmentId}", departmentUUID))
                .andExpect(status().isNoContent());

        verify(departmentService).deleteDepartment(departmentUUID.toString());
    }

    @Test
    void deleteDepartment_ShouldReturnBadRequest_WhenBlankId() throws Exception {
        mockMvc.perform(delete("/api/departments/ "))
                .andExpect(status().isBadRequest());
    }
}