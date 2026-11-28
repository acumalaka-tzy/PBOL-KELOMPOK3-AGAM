package com.cafe.model;

/**
 * Kontrak dasar untuk entitas model yang memiliki identifier numerik.
 */
public interface Identifiable {
    int getId();

    void setId(int id);
}
