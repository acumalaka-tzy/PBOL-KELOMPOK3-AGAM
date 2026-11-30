package com.cafe.model.contract;

/**
 * Kontrak dasar untuk entitas model yang memiliki identifier numerik.
 */
public interface Identifiable {
    int getId();

    void setId(int id);
}
