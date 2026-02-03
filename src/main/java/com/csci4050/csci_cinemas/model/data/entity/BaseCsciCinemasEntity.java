package com.csci4050.csci_cinemas.model.data.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.GenericField;

/**
 * Base CSCI Cinemas Entity class.
 */
@MappedSuperclass
public abstract class BaseCsciCinemasEntity {
    @Column(nullable = false)
    @GenericField
    private boolean archived = false;

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}
