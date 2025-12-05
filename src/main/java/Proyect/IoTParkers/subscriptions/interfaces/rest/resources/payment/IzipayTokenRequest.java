package Proyect.IoTParkers.subscriptions.interfaces.rest.resources.payment;

import Proyect.IoTParkers.subscriptions.domain.model.commands.IzipayTokenPaymentCommand;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record IzipayTokenRequest(
        @NotNull BigDecimal amount
) {
    public IzipayTokenPaymentCommand toCommand() {
        return new IzipayTokenPaymentCommand(
                this.amount
        );
    }
}
