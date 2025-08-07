package app.payment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Random;

import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class PaymentService {

    Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Inject
    @Channel("payments")
    Emitter<String> emitter;

    private Random random = new Random();

    @Incoming("orders")
    public void processOrder(String orderJson) {
        logger.info("PaymentService recebeu o pedido: " + orderJson);

        boolean approved = random.nextBoolean();

        String paymentStatus = "{\"order\":" + orderJson + ", \"paymentApproved\": " + approved + "}";

        emitter.send(paymentStatus);

        logger.info("Pagamento processado e enviado: " + paymentStatus);
    }
}
