package Proyect.IoTParkers.profiles.interfaces.rest;

import Proyect.IoTParkers.profiles.domain.exceptions.ProfileNotFoundException;
import Proyect.IoTParkers.profiles.domain.model.queries.GetAllProfilesQuery;
import Proyect.IoTParkers.profiles.domain.model.queries.GetProfileByIdQuery;
import Proyect.IoTParkers.profiles.domain.model.queries.GetProfileByUserIdQuery;
import Proyect.IoTParkers.profiles.domain.services.ProfileCommandService;
import Proyect.IoTParkers.profiles.domain.services.ProfileQueryService;
import Proyect.IoTParkers.profiles.interfaces.rest.resources.CreateProfileResource;
import Proyect.IoTParkers.profiles.interfaces.rest.resources.ProfileResource;
import Proyect.IoTParkers.profiles.interfaces.rest.resources.UpdateProfileResource;
import Proyect.IoTParkers.profiles.interfaces.rest.transformers.CreateProfileCommandFromResource;
import Proyect.IoTParkers.profiles.interfaces.rest.transformers.ProfileResourceFromEntityAssembler;
import Proyect.IoTParkers.profiles.interfaces.rest.transformers.UpdateProfileCommandFromResourceAssembler;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@RequestMapping("/api/v1/profiles")
@RestController
@Tag(name = "Profiles", description = "Endpoint for managing profiles")
public class ProfileController {

    @Autowired
    private ProfileQueryService profileQueryService;
    @Autowired
    private ProfileCommandService profileCommandService;


    @GetMapping
    public ResponseEntity<List<ProfileResource>> getProfiles() {
        try {
            var query = new GetAllProfilesQuery();
            var profiles = profileQueryService.handle(query);
            var resources = profiles.stream()
                    .map(ProfileResourceFromEntityAssembler::toResourceFromEntity)
                    .toList();

            return ResponseEntity.ok(resources);
        } catch (RuntimeException e) {
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileResource> getProfileById(@PathVariable Long id) {
        try {
            var query = new GetProfileByIdQuery(id);
            var profile = profileQueryService.handle(query);
            var resource = ProfileResourceFromEntityAssembler.toResourceFromEntity(profile);

            return ResponseEntity.ok(resource);
        } catch (RuntimeException e) {
            if (e instanceof ProfileNotFoundException) {
                return ResponseEntity.status(404).build();
            }

            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ProfileResource> getProfileByUserId(@PathVariable Long userId) {
        try {
            var query = new GetProfileByUserIdQuery(userId);
            var profile = profileQueryService.handle(query);
            var resource = ProfileResourceFromEntityAssembler.toResourceFromEntity(profile);

            return ResponseEntity.ok(resource);
        } catch (RuntimeException e) {
            if (e instanceof ProfileNotFoundException) {
                return ResponseEntity.status(404).build();
            }

            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping
    public ResponseEntity<ProfileResource> createProfile(@Valid @RequestBody CreateProfileResource resource) {
        try {
            var command = CreateProfileCommandFromResource.toCommandFromResource(resource);
            var profile = profileCommandService.handle(command);
            var output = ProfileResourceFromEntityAssembler.toResourceFromEntity(profile);

            return ResponseEntity.status(HttpStatus.CREATED).body(output);
        } catch (RuntimeException e) {
            throw e;
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfileResource> updateProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileResource resource) {
        try {
            var command = UpdateProfileCommandFromResourceAssembler.toCommandFromResource(id, resource);
            var profile = profileCommandService.handle(command);
            var output = ProfileResourceFromEntityAssembler.toResourceFromEntity(profile);

            return ResponseEntity.ok(output);
        } catch (RuntimeException e) {
            if (e instanceof ProfileNotFoundException) {
                return ResponseEntity.status(404).build();
            }

            throw e;
        }
    }


}
