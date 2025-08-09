package app.payment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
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
    @Retry(maxRetries = 3, delay = 500)
    @Timeout(value = 1000)
    @Fallback(fallbackMethod = "fallback")
    @CircuitBreaker(
        requestVolumeThreshold = 5,
        failureRatio = 0.5,
        delay = 5000,
        successThreshold = 2
    )
    public void processOrder(String orderJson) {
        logger.info("PaymentService recebeu o pedido: " + orderJson);

        int chance = ThreadLocalRandom.current().nextInt(100);

        if (chance < 30) {
            // 30% de chance de falha imediata
            logger.warn("Simulando falha no processamento do pedido");
            throw new RuntimeException("Falha simulada para teste de resiliência");
        } else if (chance < 60) {
            // 30% de falha devido a timeout
            logger.warn("Simulando atraso no processamento do pedido (timeout)");
            try {
                Thread.sleep(1500); // 1,5 segundo, maior que o timeout de 1 segundo
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 40% processa normalmente
        boolean approved = random.nextBoolean();

        String paymentStatus = "{\"order\":" + orderJson + ", \"paymentApproved\": " + approved + "}";

        emitter.send(paymentStatus);

        logger.info("Pagamento processado e enviado: " + paymentStatus);
    }

    public void fallback(String orderJson, Throwable t) {
        // Imprime no log o nome da Exceção que causou o fallback
        logger.error("Fallback chamado: " + t.getClass().getSimpleName());

        // Em caso de falha, envia para a fila como não aprovado
        String paymentStatus = "{\"order\":" + orderJson + ", \"paymentApproved\": " + false + "}";

        emitter.send(paymentStatus);
    }
}
