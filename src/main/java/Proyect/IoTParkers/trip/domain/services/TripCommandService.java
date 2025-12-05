package Proyect.IoTParkers.trip.domain.services;

import Proyect.IoTParkers.trip.domain.model.aggregates.Trip;
import Proyect.IoTParkers.trip.domain.model.commands.CompleteTripCommand;
import Proyect.IoTParkers.trip.domain.model.commands.CreateTripCommand;
import Proyect.IoTParkers.trip.domain.model.commands.StartTripCommand;

public interface TripCommandService {
    Trip handle(CreateTripCommand command);

    void handle(StartTripCommand command);

    void handle(CompleteTripCommand command);
}
