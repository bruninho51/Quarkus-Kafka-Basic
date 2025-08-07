package app.notification;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class NotificationService {

    Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Incoming("payments")
    public void consumePaymentStatus(String paymentJson) {
        logger.info("NotificationService recebeu o status de pagamento: " + paymentJson);
        logger.info("Notificação simulada com sucesso!");
    }
}
