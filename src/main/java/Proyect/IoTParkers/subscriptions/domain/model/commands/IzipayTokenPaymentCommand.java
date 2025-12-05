package Proyect.IoTParkers.subscriptions.domain.model.commands;

import java.math.BigDecimal;
import java.util.UUID;

public record IzipayTokenPaymentCommand(
        BigDecimal amount
) {
}
