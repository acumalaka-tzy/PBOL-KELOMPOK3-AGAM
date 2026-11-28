package com.cafe.dao;

import com.cafe.model.CafeSetting;

import java.util.Optional;

/**
 * Kontrak akses data untuk pengaturan informasi kafe dan struk.
 */
public interface CafeSettingDao {
    Optional<CafeSetting> getSettings();

    CafeSetting saveOrUpdate(CafeSetting setting);
}
