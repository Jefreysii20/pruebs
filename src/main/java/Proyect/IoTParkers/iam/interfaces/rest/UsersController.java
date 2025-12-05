package Proyect.IoTParkers.iam.interfaces.rest;

import Proyect.IoTParkers.iam.domain.model.queries.GetAllUsersQuery;
import Proyect.IoTParkers.iam.domain.model.queries.GetUserByIdQuery;
import Proyect.IoTParkers.iam.domain.model.queries.UserQueryService;
import Proyect.IoTParkers.iam.interfaces.rest.resources.UserResource;
import Proyect.IoTParkers.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * This class is a REST controller that exposes the users resource.
 * It includes the following operations:
 * - GET /api/v1/users: returns all the users
 * - GET /api/v1/users/{userId}: returns the user with the given id
 **/
@RestController
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Users", description = "User Management Endpoints")
@PreAuthorize("hasAuthority('ADMIN')")
public class UsersController {
    private final UserQueryService userQueryService;

    public UsersController(UserQueryService userQueryService) {
        this.userQueryService = userQueryService;
    }

    /**
     * This method returns all the users.
     * @return a list of user resources
     * @see UserResource
     */
    @Operation(
            summary = "Get all users",
            description = "Returns the complete list of registered users in the IAM bounded context. " +
                    "This endpoint is restricted to ADMIN users."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users successfully retrieved."),
            @ApiResponse(responseCode = "403", description = "Access denied. Only ADMIN users can access this endpoint.")
    })
    @GetMapping
    public ResponseEntity<List<UserResource>> getAllUsers() {
        var getAllUsersQuery = new GetAllUsersQuery();
        var users = userQueryService.handle(getAllUsersQuery);
        var userResources = users.stream()
                .map(UserResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(userResources);
    }

    /**
     * This method returns the user with the given id.
     * @param userId the user id
     * @return the user resource with the given id
     * @throws RuntimeException if the user is not found
     * @see UserResource
     */
    @Operation(
            summary = "Get user by ID",
            description = "Returns a single user identified by its unique ID. " +
                    "This endpoint is restricted to ADMIN users."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User successfully retrieved."),
            @ApiResponse(responseCode = "404", description = "User not found for the provided ID."),
            @ApiResponse(responseCode = "403", description = "Access denied. Only ADMIN users can access this endpoint.")
    })
    @GetMapping(value = "/{userId}")
    public ResponseEntity<UserResource> getUserById(@PathVariable Long userId) {
        var getUserByIdQuery = new GetUserByIdQuery(userId);
        var user = userQueryService.handle(getUserByIdQuery);
        if (user.isEmpty()) return ResponseEntity.notFound().build();
        var userResource = UserResourceFromEntityAssembler.toResourceFromEntity(user.get());
        return ResponseEntity.ok(userResource);
    }
}
