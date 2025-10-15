package com.darum.employee_service.employee;

import com.darum.employee_service.common.UserResponseMessage;
import com.darum.employee_service.event.EmployeeCreatedEvent;
import com.darum.employee_service.notification.NotificationService;
import com.darum.employee_service.security.AuthenticatedUser;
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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.parameters.P;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/employees")
@Validated
@Slf4j
@Tag(name = "Employees", description = "Employee CRUD APIs")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final NotificationService notificationService;

    @Operation(
            summary = "Read Employees API",
            method = "GET",
            tags = {"Employees"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Also pass the department name in the payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Employees retrieved successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<EmployeeResponse>> getAllEmployees(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        Page<EmployeeResponse> employees = employeeService.getAllEmployees(search, page, size);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }

    @Operation(
            summary = "Read Employee API",
            method = "GET",
            tags = {"Employees"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Also pass the department name in the payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Employee retrieved successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("{employeeId}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @employeeSecurity.hasAccessToEmployee(#employeeId, authentication)")
    public ResponseEntity<EmployeeResponse> getEmployeeById(@NotBlank(message = "Employee ID is required") @PathVariable("employeeId") @P("employeeId") String employeeId) {
        EmployeeResponse employee = employeeService.getEmployeeById(employeeId);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    @Operation(
            summary = "Get Employees By Department",
            description = "Get Employees By Specific Department 'MANAGER'",
            method = "GET",
            tags = {"Employees"},
            responses = {
                    @ApiResponse(responseCode = "200", description = "Employees retrieved successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("department")
    @PreAuthorize("hasRole('ROLE_MANAGER')")
    public ResponseEntity<Page<EmployeeResponse>> getEmployeesByDepartment(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getDetails();
        Page<EmployeeResponse> employees = employeeService.getEmployeesByDepartment(search, page, size, user);
        return ResponseEntity.ok(employees);
    }

    @Operation(
            summary = "Create Employee",
            method = "POST",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Create Employee Request Payload",
                    content = @Content(
                                schema = @Schema(implementation = AddEmployeeRequest.class),
                            mediaType = "application/json"
                    ),
                    required = true
            ),
            tags = {"Employees"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Also pass the department name in the payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "201", description = "Employee created successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            })
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<EmployeeResponse> addEmployee(@Valid @RequestBody AddEmployeeRequest request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            log.error("Invalid add employee request: {}", bindingResult.getAllErrors().get(0).getDefaultMessage());
            Optional<ObjectError> objectError = bindingResult.getAllErrors().stream().findFirst();
            if (objectError.isPresent()) {
                throw new EmployeeException(objectError.get().getDefaultMessage(), UserResponseMessage.INVALID_REQUEST.get("code"));
            }
            throw new EmployeeException(UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("code"));
        }
        log.info("Creating employee {} at {} ", request.getFirstName(), ZonedDateTime.now());
        EmployeeResponse employee = employeeService.addEmployee(request);
        notificationService.sendNotification(new EmployeeCreatedEvent(employee.getId()));
        return new ResponseEntity<>(employee, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Update Employee",
            method = "PUT",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Employee Details",
                    content = @Content(
                            schema = @Schema(implementation = UpdateEmployeeRequest.class),
                            mediaType = "application/json"
                    ),
                    required = true
            ),
            tags = {"Employees"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Ensure to fill in the appropriate details in the request payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "200", description = "Employee updated successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid input data"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @PutMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<EmployeeResponse> updateEmployee(@Valid @RequestBody UpdateEmployeeRequest updateEmployeeRequest, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            log.error("Invalid update social tier request: {}", bindingResult.getAllErrors().get(0).getDefaultMessage());
            Optional<ObjectError> objectError = bindingResult.getAllErrors().stream().findFirst();
            if (objectError.isPresent()) {
                throw new EmployeeException(objectError.get().getDefaultMessage(), UserResponseMessage.INVALID_REQUEST.get("code"));
            }
            throw new EmployeeException(UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("code"));
        }
        EmployeeResponse employee = employeeService.updateEmployee(updateEmployeeRequest);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    @Operation(
            summary = "Delete Employee API",
            method = "DELETE",
            tags = {"Employees"},
            description = "Add an auth token from user login API into the parameter field with a 'Bearer ' prefix. Ensure to fill in the appropriate details in the request payload",
            parameters = {
                    @Parameter(name = "Authorization", in = ParameterIn.QUERY, description = "Input JWT retrieved via User Login API", example = "Bearer eyJhbGciO...")
            },
            responses = {
                    @ApiResponse(responseCode = "204", description = "Employee deleted successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized / Expired Auth Token"),
                    @ApiResponse(responseCode = "403", description = "Access Denied / Forbidden"),
                    @ApiResponse(responseCode = "429", description = "Too many requests"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @DeleteMapping("{employeeId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteEmployee(@NotBlank(message = "Employee ID is required") @PathVariable("employeeId") String employeeId) {
        employeeService.deleteEmployee(employeeId);
        return ResponseEntity.noContent().build();
    }
}
