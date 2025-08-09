package app.order;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

@Path("/orders")
public class OrderResource {

    @Inject
    @Channel("orders")
    Emitter<String> emitter;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Retry(maxRetries = 3, delay = 500)
    @Timeout(value = 1000)
    @Fallback(fallbackMethod = "fallback")
    public Response sendOrder(String orderJson) {
        emitter.send(orderJson);
        return Response.ok().build();
    }

    public Response fallback(String orderJson) {
        String message = "Não foi possível realizar o pedido. Tente novamente em alguns minutos";
        return Response.status(503).entity(message).build();
    }
}
