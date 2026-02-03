package com.csci4050.csci_cinemas.component;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Contains temporary test methods to run post-app startup
 */
@Component
public class TempStartupTests {

    /**
     * Injection-ready {@code TempStartupTests} constructor.
     */
    public TempStartupTests() {
    }

    @EventListener(ApplicationReadyEvent.class)
    public void testThing() {
        // Intentionally empty
    }
}
