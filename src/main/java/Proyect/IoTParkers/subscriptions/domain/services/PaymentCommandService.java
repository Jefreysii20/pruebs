package Proyect.IoTParkers.subscriptions.domain.services;

import Proyect.IoTParkers.subscriptions.domain.model.commands.CreatePaymentCommand;
import Proyect.IoTParkers.subscriptions.domain.model.commands.IzipayTokenPaymentCommand;
import Proyect.IoTParkers.subscriptions.domain.model.entities.Payment;
import Proyect.IoTParkers.subscriptions.interfaces.rest.resources.payment.IzipayTokenResponse;

public interface PaymentCommandService {
    Payment handle(CreatePaymentCommand command);

    IzipayTokenResponse handle(IzipayTokenPaymentCommand command);
}
