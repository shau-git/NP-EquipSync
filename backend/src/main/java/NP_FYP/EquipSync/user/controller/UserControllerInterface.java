package NP_FYP.EquipSync.user.controller;

import NP_FYP.EquipSync.Role.DTO.RoleRequestDTO;
import NP_FYP.EquipSync.common.swagger.ApiResponseInternalServerError;
import NP_FYP.EquipSync.user.DTO.UserResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public interface UserControllerInterface {

    @GetMapping("/currentUser")
    @Operation(
            description = "GET endpoint for user to fetch their info",
            responses={
                    // 200
                    @ApiResponse(
                            description = "SUCCESS (UserResponseDTO)",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = UserResponseDTO.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "userId": 3,
                                                        "name": "Shau Jie K",
                                                        "email": "k.shaujie@gmail.com",
                                                        "roles": [
                                                            "ROLE_ENGINEER",
                                                            "ROLE_OPERATOR",
                                                            "ROLE_ADMIN"
                                                        ]
                                                    }
                                             """
                                    )
                            )
                    ),
                    // 500
                    @ApiResponse(
                            description = "INTERNAL SERVER ERROR",
                            responseCode = "500",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                         "message": "Internal Server Error",
                                                         "code": "INTERNAL_EXCEPTION",
                                                         "validationErrors": null
                                                     }
                                            """
                                    )
                            )
                    ),
            }
    )
    ResponseEntity<UserResponseDTO> getCurrentUser(Authentication principal);


    @GetMapping("/allUser")
    @Operation(
            description = "GET endpoint to fetch all user info",
            responses={
                    // 200
                    @ApiResponse(
                            description = "SUCCESS (UserResponseDTO)",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = UserResponseDTO.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    [
                                                        {
                                                            "userId": 1,
                                                            "name": "Johnny Joestar",
                                                            "email": "jojo@gmail.com",
                                                            "roles": [
                                                                "ROLE_OPERATOR"
                                                            ]
                                                        },
                                                        {
                                                            "userId": 2,
                                                            "name": "Gyro Zeppeli",
                                                            "email": "gyro@gmail.com",
                                                            "roles": [
                                                                "ROLE_ENGINEER",
                                                                "ROLE_OPERATOR"
                                                            ]
                                                        },
                                                        {
                                                            "userId": 3,
                                                            "name": "Shau Jie K",
                                                            "email": "k.shaujie@gmail.com",
                                                            "roles": [
                                                                "ROLE_ENGINEER",
                                                                "ROLE_OPERATOR",
                                                                "ROLE_ADMIN"
                                                            ]
                                                        }
                                                    ]
                                             """
                                    )
                            )
                    ),
            }
    )
    // 500
    @ApiResponseInternalServerError
    ResponseEntity<List<UserResponseDTO>> findAllUser();


    @PostMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            description = "POST endpoint for admin to assign new role (RoleRequestDTO)",
            summary = "Assign new Role (admin)",
            responses={
                    // 201
                    @ApiResponse(
                            description = "CREATED (UserResponseDTO)",
                            responseCode = "201",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                        "userId": 3,
                                                        "name": "Shau Jie K",
                                                        "email": "k.shaujie@gmail.com",
                                                        "roles": [
                                                            "ROLE_ENGINEER",
                                                            "ROLE_OPERATOR",
                                                            "ROLE_ADMIN",
                                                            "ROLE_OVEN_MANAGER"
                                                        ]
                                                    }
                                             """
                                    )
                            )
                    ),
                    // 400
                    @ApiResponse(
                            description = "BAD REQUEST",
                            responseCode = "400",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = {
                                            @ExampleObject(
                                                    name = "When sending invalid role",
                                                    value = """
                                                        {
                                                              "message": "Validation failed",
                                                              "code": "VALIDATION_FAILED",
                                                              "validationErrors": [
                                                                    {
                                                                      "field": "name",
                                                                      "code": "Pattern",
                                                                      "message": "Invalid role. Allowed roles are: ROLE_ADMIN, ROLE_OPERATOR, ROLE_ENGINEER, ROLE_OVEN_MANAGER"
                                                                    }
                                                              ]
                                                        }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "When sending invalid type or format (eg: {\"name\": }, {\"name\": \" })",
                                                    value = """
                                                        {
                                                           "message": "Field 'name' has an invalid type or format",
                                                           "code": "BAD_REQUEST",
                                                           "validationErrors": []
                                                        }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "When sending blank request body  (eg: {name: \"\"}, {name: \" \"})",
                                                    value = """
                                                        {
                                                              "message": "Validation failed",
                                                              "code": "VALIDATION_FAILED",
                                                              "validationErrors": [
                                                                    {
                                                                          "field": "name",
                                                                          "code": "Pattern",
                                                                          "message": "Invalid role. Allowed roles are: ROLE_ADMIN, ROLE_OPERATOR, ROLE_ENGINEER, ROLE_OVEN_MANAGER"
                                                                    },
                                                                    {
                                                                          "field": "name",
                                                                          "code": "NotBlank",
                                                                          "message": "Role is required"
                                                                    }
                                                              ]
                                                        }
                                                    """
                                            )
                                    }
                            )
                    ),
                    // 403
                    @ApiResponse(
                            description = "FORBIDDEN (If you does not hold admin role)",
                            responseCode = "403",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "message": "Access denied: only users with Admin can perform this action",
                                                      "code": "ACCESS_DENIED",
                                                      "validationErrors": null
                                                  }
                                            """
                                    )
                            )
                    ),
                    // 404
                    @ApiResponse(
                            description = "NOT FOUND",
                            responseCode = "404",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            name = "user id provided in the url not found in the db",
                                            value = """
                                                    {
                                                         "message": "User not found with id 100",
                                                         "code": "USER_NOT_FOUND",
                                                         "validationErrors": null
                                                     }
                                            """
                                    )
                            )
                    ),
                    // 409
                    @ApiResponse(
                            description = "CONFLICT (When creating a user who already holds the role)",
                            responseCode = "409",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "message": "User already has role ROLE_ENGINEER",
                                                      "code": "ROLE_ALREADY_ASSIGNED",
                                                      "validationErrors": null
                                                  }
                                            """
                                    )
                            )
                    ),
            }
    )
    // 500
    @ApiResponseInternalServerError
    ResponseEntity<UserResponseDTO> addRole(
            @PathVariable @Positive(message = "userId must be positive") Long userId,
            @Valid @RequestBody RoleRequestDTO roleRequestDTO
    );



    @DeleteMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            description = "DELETE endpoint for admin to remove role (RoleRequestDTO)",
            summary = "Remove new Role (admin)",
            responses={
                    // 200
                    @ApiResponse(
                            description = "SUCCESS (UserResponseDTO)",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                   {
                                                        "userId": 3,
                                                        "name": "Shau Jie K",
                                                        "email": "k.shaujie@gmail.com",
                                                        "roles": [
                                                            "ROLE_ENGINEER",
                                                            "ROLE_OPERATOR",
                                                            "ROLE_ADMIN"
                                                        ]
                                                   }
                                             """
                                    )
                            )
                    ),
                    // 400
                    @ApiResponse(
                            description = "BAD REQUEST",
                            responseCode = "400",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = {
                                            @ExampleObject(
                                                    name = "When sending invalid role",
                                                    value = """
                                                        {
                                                              "message": "Validation failed",
                                                              "code": "VALIDATION_FAILED",
                                                              "validationErrors": [
                                                                    {
                                                                      "field": "name",
                                                                      "code": "Pattern",
                                                                      "message": "Invalid role. Allowed roles are: ROLE_ADMIN, ROLE_OPERATOR, ROLE_ENGINEER, ROLE_OVEN_MANAGER"
                                                                    }
                                                              ]
                                                        }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "When removing operator role",
                                                    value = """
                                                        {
                                                           "message": "Role operator cannot be removed.",
                                                           "code": "ROLE_OPERATOR_CANNOT_BE_REMOVED",
                                                           "validationErrors": null
                                                        }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "When removing a role that the user does not hold.",
                                                    value = """
                                                        {
                                                           "message": "User does not have role ROLE_ENGINEER",
                                                           "code": "ROLE_NOT_ASSIGNED",
                                                           "validationErrors": null
                                                        }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "When removing last admin.",
                                                    value = """
                                                        {
                                                           "message": "Cannot remove the last administrator. The system must have at least one active administrator.",
                                                           "code": "LAST_ADMIN_CANNOT_BE_REMOVED",
                                                           "validationErrors": null
                                                        }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "When sending invalid type or format (eg: {\"name\": }, {\"name\": \" })",
                                                    value = """
                                                        {
                                                           "message": "Field 'name' has an invalid type or format",
                                                           "code": "BAD_REQUEST",
                                                           "validationErrors": []
                                                        }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "When sending blank request body  (eg: {name: \"\"}, {name: \" \"})",
                                                    value = """
                                                        {
                                                              "message": "Validation failed",
                                                              "code": "VALIDATION_FAILED",
                                                              "validationErrors": [
                                                                    {
                                                                          "field": "name",
                                                                          "code": "Pattern",
                                                                          "message": "Invalid role. Allowed roles are: ROLE_ADMIN, ROLE_OPERATOR, ROLE_ENGINEER, ROLE_OVEN_MANAGER"
                                                                    },
                                                                    {
                                                                          "field": "name",
                                                                          "code": "NotBlank",
                                                                          "message": "Role is required"
                                                                    }
                                                              ]
                                                        }
                                                    """
                                            )
                                    }
                            )
                    ),
                    // 403
                    @ApiResponse(
                            description = "FORBIDDEN (If you does not hold admin role)",
                            responseCode = "403",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "message": "Access denied: only users with Admin can perform this action",
                                                      "code": "ACCESS_DENIED",
                                                      "validationErrors": null
                                                  }
                                            """
                                    )
                            )
                    ),
                    // 404
                    @ApiResponse(
                            description = "NOT FOUND",
                            responseCode = "404",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            name = "user id provided in the url not found in the db",
                                            value = """
                                                    {
                                                         "message": "User not found with id 100",
                                                         "code": "USER_NOT_FOUND",
                                                         "validationErrors": null
                                                     }
                                            """
                                    )
                            )
                    ),
            }
    )
    // 500
    @ApiResponseInternalServerError
    ResponseEntity<UserResponseDTO> removeRole(
            @PathVariable @Positive(message = "userId must be positive") Long userId,
            @Valid @RequestBody RoleRequestDTO roleRequestDTO
    );
}
