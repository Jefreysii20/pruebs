package Proyect.IoTParkers.subscriptions.interfaces.rest.resources.payment;

public record IzipayTokenResponse(
        String transactionId,
        String orderNumber,
        String token
) {
}
