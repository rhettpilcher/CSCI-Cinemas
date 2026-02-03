package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.model.data.entity.Auditorium;
import com.csci4050.csci_cinemas.repository.AuditoriumRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Handles the creation and manipulation of auditoriums
 */
@Service
public class AuditoriumService {
    private final AuditoriumRepository auditoriumRepository;

    public AuditoriumService(AuditoriumRepository auditoriumRepository) {
        this.auditoriumRepository = auditoriumRepository;
    }

    /**
     * Validates and persists a new {@link Auditorium}.
     *
     * @param auditorium the auditorium to validate and persist
     *
     * @return the persisted auditorium
     * @throws IllegalStateException if an auditorium with the same name already exists
     */
    public Auditorium createAuditorium(Auditorium auditorium) throws IllegalStateException {
        if (auditoriumRepository.existsByNameIsIgnoreCase(auditorium.getName())) {
            throw new IllegalStateException("An auditorium with that name already exists");
        }

        return auditoriumRepository.save(auditorium);
    }

    /**
     * Archives the auditorium with the provided ID.
     *
     * @param auditoriumId the ID of the {@link Auditorium} to archive
     *
     * @return the archived auditorium
     * @throws EntityNotFoundException if an auditorium with the provided ID could not be found
     */
    public Auditorium archiveAuditorium(long auditoriumId) {
        Optional<Auditorium> auditorium = auditoriumRepository.findById(auditoriumId);

        if (auditorium.isEmpty()) {
            throw new EntityNotFoundException("Auditorium with ID '" + auditoriumId + "' could not be found");
        }

        auditorium.get().setArchived(true);
        auditoriumRepository.save(auditorium.get());
        return auditorium.get();
    }

    /**
     * Updates the availability of the auditorium with the provided ID.
     *
     * @param auditoriumId the ID of the {@link Auditorium} to update
     * @param isAvailable whether the auditorium is available or not
     *
     * @return the updated auditorium
     * @throws EntityNotFoundException if an auditorium with the provided ID could not be found
     */
    public Auditorium updateStatus(long auditoriumId, boolean isAvailable) {
        Optional<Auditorium> auditorium = auditoriumRepository.findById(auditoriumId);
        if (auditorium.isEmpty()) {
            throw new EntityNotFoundException("Auditorium with ID '" + auditoriumId + "' could not be found");
        }

        auditorium.get().setAvailable(isAvailable);
        auditoriumRepository.save(auditorium.get());
        return auditorium.get();
    }
}
