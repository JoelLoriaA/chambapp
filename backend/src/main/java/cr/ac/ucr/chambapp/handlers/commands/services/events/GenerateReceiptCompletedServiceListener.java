package cr.ac.ucr.chambapp.handlers.commands.services.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Stub until CU-13 exists: only logs. The receipt itself is deferred
 * (@diferido-CU-13 in the CU-05 feature).
 */
@Component
public class GenerateReceiptCompletedServiceListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(GenerateReceiptCompletedServiceListener.class);

    @EventListener
    public void onServiceCompleted(ServiceCompletedEvent event) {
        LOGGER.info("Service {} completed: receipt generation deferred to CU-13", event.serviceId());
    }
}
