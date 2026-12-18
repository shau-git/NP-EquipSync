package NP_FYP.EquipSync.team.controller;

import NP_FYP.EquipSync.common.swagger.ApiResponseInternalServerError;
import NP_FYP.EquipSync.team.DTO.*;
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

public interface TeamControllerInterface {

    @GetMapping("/getAllTeams")
    @Operation(
            description = "GET endpoint to fetch all team",
            responses={
                    // 200
                    @ApiResponse(
                            description = "SUCCESS (TeamResponseDTO)",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = TeamResponseDTO.class),
                                    examples = {
                                            @ExampleObject(
                                                    name = "Success example",
                                                    value = """
                                                            [
                                                                {
                                                                    "teamId": 1,
                                                                    "name": "Team A",
                                                                    "createdDate": "2026-12-11",
                                                                    "lastModifiedDate": null,
                                                                    "createdBy": "k.shaujie@gmail.com",
                                                                    "lastModifiedBy": null,
                                                                    "teamMember": {
                                                                        "active": [
                                                                            {
                                                                                "userId": 4,
                                                                                "name": "Shau Jie K",
                                                                                "email": "k.shaujie@gmail.com",
                                                                                "removed": false
                                                                            }
                                                                        ],
                                                                        "removed": [
                                                                            {
                                                                                "userId": 6,
                                                                                "name": "Johnny Joestar",
                                                                                "email": "jojo@gmail.com",
                                                                                "removed": true
                                                                            }
                                                                        ]
                                                                    }
                                                                },
                                                                {
                                                                    "teamId": 2,
                                                                    "name": "Team B",
                                                                    "createdDate": "2026-12-11",
                                                                    "lastModifiedDate": null,
                                                                    "createdBy": "erwin@gmail.com",
                                                                    "lastModifiedBy": null,
                                                                    "teamMember": {
                                                                        "active": [
                                                                            {
                                                                                "userId": 7,
                                                                                "name": "Erwin Smith",
                                                                                "email": "erwin@gmail.com",
                                                                                "removed": false
                                                                            },
                                                                            {
                                                                                "userId": 8,
                                                                                "name": "Levi Ackerman",
                                                                                "email": "levi@gmail.com",
                                                                                "removed": false
                                                                            }
                                                                        ],
                                                                        "removed": []
                                                                    }
                                                                }
                                                            ]
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "No Team record in db",
                                                    value = """
                                                        []
                                                    """
                                            )
                                    }
                            )
                    ),

            }
    )
    // 500
    @ApiResponseInternalServerError
    ResponseEntity<List<TeamResponseDTO>> getAllTeam();



    @GetMapping("/getYourTeam")
    @Operation(
            description = "GET endpoint to fetch all teams where you are an active member.",
            responses={
                    // 200
                    @ApiResponse(
                            description = "SUCCESS (TeamResponseDTO)",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = TeamResponseDTO.class),
                                    examples = {
                                            @ExampleObject(
                                                    name = "Success example",
                                                    value = """
                                                            [
                                                                {
                                                                    "teamId": 2,
                                                                    "name": "Team C",
                                                                    "createdDate": "2026-12-11",
                                                                    "lastModifiedDate": null,
                                                                    "createdBy": "erwine@gmail.com",
                                                                    "lastModifiedBy": null,
                                                                    "teamMember": {
                                                                        "active": [
                                                                            {
                                                                                "userId": 7,
                                                                                "name": "Erwin Smith",
                                                                                "email": "erwin@gmail.com",
                                                                                "removed": false
                                                                            },
                                                                            {
                                                                                "userId": 8,
                                                                                "name": "Levi Ackerman",
                                                                                "email": "levi@gmail.com",
                                                                                "removed": false
                                                                            }
                                                                        ],
                                                                        "removed": []
                                                                    }
                                                                }
                                                            ]
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "You are not an active member of any team.",
                                                    value = """
                                                        []
                                                    """
                                            )
                                    }
                            )
                    ),
            }
    )
    // 500
    @ApiResponseInternalServerError
    ResponseEntity<List<TeamResponseDTO>> getYourTeam(Authentication principal);





    @PostMapping
    @PreAuthorize("hasRole('ENGINEER')")
    @Operation(
            description = "POST endpoint for engineer to create team (TeamRequestDTO)",
            summary = "Create team (engineer)",
            responses={
                    // 201
                    @ApiResponse(
                            description = "CREATED (TeamActionResponseDTO)",
                            responseCode = "201",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = TeamActionResponseDTO.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                         "team": {
                                                             "teamId": 1,
                                                             "name": "Team A",
                                                             "createdDate": "2026-12-11",
                                                             "lastModifiedDate": "2026-12-11",
                                                             "createdBy": "k.shaujie@gmail.com",
                                                             "lastModifiedBy": "k.shaujie@gmail.com",
                                                             "teamMember": {
                                                                 "active": [
                                                                     {
                                                                         "userId": 4,
                                                                         "name": "Shau Jie K",
                                                                         "email": "k.shaujie@gmail.com",
                                                                         "removed": false
                                                                     }
                                                                 ],
                                                                 "removed": []
                                                             }
                                                         },
                                                         "message": "Team A created!"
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
                                                    name = "When sending invalid type or format (eg: {\"name\": }, {\"name\": \"})",
                                                    value = """
                                                        {
                                                           "message": "Field 'request body' has an invalid type or format",
                                                           "code": "BAD_REQUEST",
                                                           "validationErrors": []
                                                       }
                                                """
                                            ),
                                            @ExampleObject(
                                                    name = "When sending blank request body (eg: {\"name\": \" \"} , {\"name\": \"\"})",
                                                    value = """
                                                        {
                                                            "message": "Validation failed",
                                                            "code": "VALIDATION_FAILED",
                                                            "validationErrors": [
                                                                {
                                                                    "field": "name",
                                                                    "code": "NotBlank",
                                                                    "message": "Team name is required"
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
                            description = "FORBIDDEN (If you does not hold engineer role)",
                            responseCode = "403",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "message": "Access denied: only users with Engineer can perform this action",
                                                      "code": "ACCESS_DENIED",
                                                      "validationErrors": null
                                                  }
                                            """
                                    )
                            )
                    ),
                    // 409
                    @ApiResponse(
                            description = "CONFLICT (When creating a team with an existing name, eg: {\"name\": \"Team A\"})",
                            responseCode = "409",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "message": "Team already exists with name: Team A",
                                                      "code": "TEAM_NAME_ALREADY_EXISTS",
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
    ResponseEntity<TeamActionResponseDTO> createTeam (
            Authentication principal,
            @Valid @RequestBody TeamRequestDTO requestDTO
    );




    @PostMapping("/{teamId}/member")
    @PreAuthorize("hasRole('ENGINEER')")
    @Operation(
            description = "POST endpoint for engineer to add team member (TeamMemberRequestDTO)",
            summary = "Create team member (engineer)",
            responses= {
                    // 201
                    @ApiResponse(
                            description = "CREATED (TeamMemberActionResponseDTO)",
                            responseCode = "201",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = TeamMemberActionResponseDTO.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "teamMember": {
                                                          "active": [
                                                              {
                                                                  "userId": 4,
                                                                  "name": "Shau Jie K",
                                                                  "email": "k.shaujie@gmail.com",
                                                                  "removed": false
                                                              },
                                                              {
                                                                  "userId": 1,
                                                                  "name": "Armin Arlett",
                                                                  "email": "armin@gmail.com",
                                                                  "removed": false
                                                              }
                                                          ],
                                                          "removed": []
                                                      },
                                                      "message": "Member added to team successfully"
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
                                                    name = "When sending invalid type or format (eg: {\"userId\": } , {\"userId\": \"})",
                                                    value = """
                                                        {
                                                           "message": "Field 'request body' has an invalid type or format",
                                                           "code": "BAD_REQUEST",
                                                           "validationErrors": []
                                                       }
                                                """
                                            ),
                                            @ExampleObject(
                                                    name = "When sending blank request body (eg: {\"userId\": \" \"}, {\"userId\": \"\"})",
                                                    value = """
                                                        {
                                                              "message": "Validation failed",
                                                              "code": "VALIDATION_FAILED",
                                                              "validationErrors": [
                                                                    {
                                                                      "field": "userId",
                                                                      "code": "NotNull",
                                                                      "message": "userId is required"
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
                            description = "FORBIDDEN (If you does not hold engineer role)",
                            responseCode = "403",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "message": "Access denied: only users with Engineer can perform this action",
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
                                    examples = {
                                            @ExampleObject(
                                                    name = "team id in the url not found",
                                                    value = """
                                                            {
                                                                "message": "Team not found with id 9",
                                                                "code": "TEAM_ID_NOT_FOUND",
                                                                "validationErrors": null
                                                            }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "user id provided in the request body not found not found in the db",
                                                    value = """
                                                            {
                                                                 "message": "User not found with id 100",
                                                                 "code": "USER_NOT_FOUND",
                                                                 "validationErrors": null
                                                             }
                                                    """
                                            ),
                                    }
                            )
                    ),
                    // 409
                    @ApiResponse(
                            description = "CONFLICT (adding a team member that is already exist in the team)",
                            responseCode = "409",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                       "message": "User armin@gmail.com (user_id: 1) already exists in Team Team A (team_id: 1)",
                                                       "code": "TEAM_MEMBER_ALREADY_EXISTS",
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
    ResponseEntity<TeamMemberActionResponseDTO> addTeamMember (
            @PathVariable @Positive(message = "teamId must be positive") Long teamId,
            @Valid  @RequestBody TeamMemberRequestDTO requestDTO
    );





    @DeleteMapping("/{teamId}/member")
    @PreAuthorize("hasRole('ENGINEER')")
    @Operation(
            description = "DELETE endpoint for engineer to remove team member, it will mark the removed field to true (TeamMemberRequestDTO)",
            summary = "Remove team member (engineer)",
            responses= {
                    // 200
                    @ApiResponse(
                            description = "SUCCESS , armin been removed and move to revmoved field(TeamMemberActionResponseDTO)",
                            responseCode = "200",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = TeamMemberActionResponseDTO.class),
                                    examples = @ExampleObject(
                                            value = """
                                                        {
                                                            "teamMember": {
                                                              "active": [
                                                                  {
                                                                      "userId": 4,
                                                                      "name": "Shau Jie K",
                                                                      "email": "k.shaujie@gmail.com",
                                                                      "removed": false
                                                                  }
                                                              ],
                                                              "removed": [
                                                                    {
                                                                      "userId": 1,
                                                                      "name": "Armin Arlett",
                                                                      "email": "armin@gmail.com",
                                                                      "removed": false
                                                                  }
                                                              ]
                                                          },
                                                          "message": "Member removed from team successfully"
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
                                                    name = "When sending invalid type or format (eg: {\"userId\": } , {\"userId\": \"})",
                                                    value = """
                                                        {
                                                           "message": "Field 'request body' has an invalid type or format",
                                                           "code": "BAD_REQUEST",
                                                           "validationErrors": []
                                                       }
                                                """
                                            ),
                                            @ExampleObject(
                                                    name = "When sending blank request body (eg: {\"userId\": \" \"}, {\"userId\": \"\"})",
                                                    value = """
                                                        {
                                                              "message": "Validation failed",
                                                              "code": "VALIDATION_FAILED",
                                                              "validationErrors": [
                                                                    {
                                                                      "field": "userId",
                                                                      "code": "NotNull",
                                                                      "message": "userId is required"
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
                            description = "FORBIDDEN (If you does not hold engineer role)",
                            responseCode = "403",
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "message": "Access denied: only users with Engineer can perform this action",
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
                                    examples = {
                                            @ExampleObject(
                                                    name = "Remove a team member who either does not exist in the team or already has removed set to true.",
                                                    value = """
                                                            {
                                                               "message": "armin@gmail.com (user_id: 1) is not in Team Team A",
                                                               "code": "TEAM_MEMBER_NOT_EXISTS",
                                                               "validationErrors": null
                                                           }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "team id in the url not found",
                                                    value = """
                                                            {
                                                                "message": "Team not found with id 9",
                                                                "code": "TEAM_ID_NOT_FOUND",
                                                                "validationErrors": null
                                                            }
                                                    """
                                            ),
                                            @ExampleObject(
                                                    name = "user id provided in the request body not found in the db",
                                                    value = """
                                                            {
                                                                 "message": "User not found with id 100",
                                                                 "code": "USER_NOT_FOUND",
                                                                 "validationErrors": null
                                                             }
                                                    """
                                            ),
                                    }
                            )
                    )
            }
    )
    // 500
    @ApiResponseInternalServerError
    ResponseEntity<TeamMemberActionResponseDTO> removeTeamMember (
            @PathVariable @Positive(message = "teamId must be positive") Long teamId,
            @Valid  @RequestBody TeamMemberRequestDTO requestDTO
    );
}
