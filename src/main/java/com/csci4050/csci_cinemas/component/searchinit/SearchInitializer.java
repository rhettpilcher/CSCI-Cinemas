package com.csci4050.csci_cinemas.component.searchinit;

import com.csci4050.csci_cinemas.component.dbinit.DatabaseInitializer;
import jakarta.persistence.EntityManager;
import org.hibernate.search.mapper.orm.Search;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Search initializer that only runs if the database has been reset/updated en masse (from an
 * initialization operation performed by the {@link DatabaseInitializer}.
 */
@Component
@Order(2)
public class SearchInitializer implements CommandLineRunner {
    private final Logger logger = LoggerFactory.getLogger(SearchInitializer.class);

    private final EntityManager entityManager;

    public SearchInitializer(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public void run(String... args) throws Exception {
        if (args.length == 0 || !args[0].startsWith("--data")) {
            logger.debug("Skipping search initialization");
            return;
        }

        Search.session(entityManager)
            .massIndexer()
            .startAndWait();
    }
}
