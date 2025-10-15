package com.darum.employee_service.department;

import com.darum.employee_service.common.UserResponseMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.Optional;

@RestController
@RequestMapping("api/departments")
@RequiredArgsConstructor
@Tag(name = "Departments", description = "Departments CRUD APIs")
@PreAuthorize("hasRole('ROLE_ADMIN')")
@Validated
@Slf4j
public class DepartmentController {

    private final DepartmentService departmentService;

    @Operation(
            summary = "Create Department API",
            method = "POST",
            tags = {"Departments"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Also pass the department name in the payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Create Department Request Payload",
                    content = @Content(
                            schema = @Schema(implementation = AddDepartmentRequest.class)
                    )),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Department created successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PostMapping
    public ResponseEntity<DepartmentResponse> addDepartment(@Valid @RequestBody AddDepartmentRequest request, BindingResult bindingResult) {
        log.info("Creating department {} at {} ", request.getName(), ZonedDateTime.now());
        if (bindingResult.hasErrors()) {
            log.error("Invalid add department request: {}", bindingResult.getAllErrors().get(0).getDefaultMessage());
            Optional<ObjectError> objectError = bindingResult.getAllErrors().stream().findFirst();
            if (objectError.isPresent()) {
                throw new DepartmentException(objectError.get().getDefaultMessage(), UserResponseMessage.INVALID_REQUEST.get("code"));
            }
            throw new DepartmentException(UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("code"));
        }
        DepartmentResponse createdDepartment = departmentService.createDepartment(request);
        return new ResponseEntity<>(createdDepartment, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Update Department API",
            method = "PUT",
            tags = {"Departments"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Ensure to fill in the appropriate details in the request payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Update Department Request Payload",
                    content = @Content(
                            schema = @Schema(implementation = UpdateDepartmentRequest.class)
                    )),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Department updated successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PutMapping
    public ResponseEntity<DepartmentResponse> updateDepartment(@Valid @RequestBody UpdateDepartmentRequest request, BindingResult bindingResult) {
        log.info("Updating department with ID {} at {} ", request.getId(), ZonedDateTime.now());
        if (bindingResult.hasErrors()) {
            log.error("Invalid update department request: {}", bindingResult.getAllErrors().get(0).getDefaultMessage());
            Optional<ObjectError> objectError = bindingResult.getAllErrors().stream().findFirst();
            if (objectError.isPresent()) {
                throw new DepartmentException(objectError.get().getDefaultMessage(), UserResponseMessage.INVALID_REQUEST.get("code"));
            }
            throw new DepartmentException(UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("code"));
        }
        DepartmentResponse updatedDepartment = departmentService.updateDepartment(request);
        return new ResponseEntity<>(updatedDepartment, HttpStatus.OK);
    }

    @Operation(
            summary = "Read Departments API",
            method = "GET",
            tags = {"Departments"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Ensure to fill in the appropriate details in the request payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Departments retrieved successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping
    public ResponseEntity<Page<DepartmentResponse>> getAllDepartments(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<DepartmentResponse> departments = departmentService.getAllDepartments(search, page, size);
        return new ResponseEntity<>(departments, HttpStatus.OK);
    }

    @Operation(
            summary = "Get Department API",
            method = "GET",
            tags = {"Departments"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Ensure to fill in the appropriate details in the request payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Department retrieved successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("{departmentId}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(@NotBlank(message = "Department ID is required") @PathVariable(name = "departmentId") String departmentId) {
        DepartmentResponse department = departmentService.getDepartmentById(departmentId);
        return new ResponseEntity<>(department, HttpStatus.OK);
    }

    @Operation(
            summary = "Delete Department API",
            method = "DELETE",
            tags = {"Departments"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Ensure to fill in the appropriate details in the request payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "204", description = "Department deleted successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @DeleteMapping("{departmentId}")
    public ResponseEntity<Void> deleteDepartment(@NotBlank(message = "Department ID is required") @PathVariable(name = "departmentId") String id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
