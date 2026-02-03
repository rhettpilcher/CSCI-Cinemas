package com.csci4050.csci_cinemas.model.util;

/**
 * A range of values
 */
public interface iRange<T> {
    boolean includes(T t);
}
