package com.cafe.dao;

import com.cafe.model.user.User;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak akses data untuk entitas pengguna (users).
 */
public interface UserDao {
    Optional<User> findById(int id);

    Optional<User> findByUsername(String username);

    List<User> findAll();

    List<User> search(String keyword);

    User save(User user);

    void update(User user);

    void updatePassword(int userId, String passwordHash);

    void updateActiveStatus(int userId, boolean active);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndNotId(String username, int excludeId);
}
