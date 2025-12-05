package Proyect.IoTParkers.subscriptions.application.internal.commandservices;

import Proyect.IoTParkers.subscriptions.domain.model.commands.CreatePaymentCommand;
import Proyect.IoTParkers.subscriptions.domain.model.commands.IzipayTokenPaymentCommand;
import Proyect.IoTParkers.subscriptions.domain.model.entities.Payment;
import Proyect.IoTParkers.subscriptions.domain.services.PaymentCommandService;
import Proyect.IoTParkers.subscriptions.infrastructure.izipay.IzipayClient;
import Proyect.IoTParkers.subscriptions.infrastructure.persistence.jpa.repositories.PaymentRepository;
import Proyect.IoTParkers.subscriptions.interfaces.rest.resources.payment.IzipayTokenResponse;
import org.springframework.stereotype.Service;

import static Proyect.IoTParkers.subscriptions.infrastructure.util.PaymentUtils.generateOrderNumber;
import static Proyect.IoTParkers.subscriptions.infrastructure.util.PaymentUtils.generateTransactionId;

@Service
public class PaymentCommandServiceImpl implements PaymentCommandService {

    private final PaymentRepository paymentRepository;
    private final IzipayClient izipayClient;

    public PaymentCommandServiceImpl(PaymentRepository paymentRepository, IzipayClient izipayClient) {
        this.paymentRepository = paymentRepository;
        this.izipayClient = izipayClient;
    }

    @Override
    public Payment handle(CreatePaymentCommand command) {

        if (paymentRepository.existsByTransactionId(command.transactionId())) {
            throw new IllegalArgumentException("Payment with this transaction ID already exists.");
        }

        var payment = new Payment(command);

        try {
            paymentRepository.save(payment);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error while saving course: " + e.getMessage());
        }
        return payment;
    }

    @Override
    public IzipayTokenResponse handle(IzipayTokenPaymentCommand command) {
        var nextOrderNumber = System.currentTimeMillis();

        var transactionId = generateTransactionId();
        var orderNumber = generateOrderNumber(nextOrderNumber);

        String securityToken = izipayClient.generateToken(transactionId, command.amount(), orderNumber);

        return new IzipayTokenResponse(
                transactionId,
                orderNumber,
                securityToken
        );
    }
}
