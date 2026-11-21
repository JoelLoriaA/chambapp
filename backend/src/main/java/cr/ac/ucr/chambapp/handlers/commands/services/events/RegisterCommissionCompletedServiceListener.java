package cr.ac.ucr.chambapp.handlers.commands.services.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Stub until RF-14 exists: only logs. The commission itself is deferred
 * (@diferido-CU-16 @diferido-RF-14 in the CU-05 feature).
 */
@Component
public class RegisterCommissionCompletedServiceListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegisterCommissionCompletedServiceListener.class);

    @EventListener
    public void onServiceCompleted(ServiceCompletedEvent event) {
        LOGGER.info("Service {} completed with final fee {}: commission registration deferred to RF-14",
                event.serviceId(), event.finalFee());
    }
}
