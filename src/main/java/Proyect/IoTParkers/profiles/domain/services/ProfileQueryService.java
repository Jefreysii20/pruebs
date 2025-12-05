package Proyect.IoTParkers.profiles.domain.services;

import Proyect.IoTParkers.profiles.domain.model.aggregates.Profile;
import Proyect.IoTParkers.profiles.domain.model.queries.GetAllProfilesQuery;
import Proyect.IoTParkers.profiles.domain.model.queries.GetProfileByIdQuery;
import Proyect.IoTParkers.profiles.domain.model.queries.GetProfileByUserIdQuery;

import java.util.List;

public interface ProfileQueryService {
    Profile handle(GetProfileByIdQuery query);

    Profile handle(GetProfileByUserIdQuery query);

    List<Profile> handle(GetAllProfilesQuery query);
}
