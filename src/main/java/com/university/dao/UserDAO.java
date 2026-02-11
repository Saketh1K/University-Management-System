package com.university.dao;

import com.university.model.User;
import java.util.Optional;

public interface UserDAO {
    User createUser(User user, Connection conn) throws SQLException;
    Optional<User> findByUsername(String username);
    Optional<User> findById(int id);
    boolean updatePassword(int userId, String newPasswordHash, Connection conn) throws SQLException;
    boolean deleteUser(int userId, Connection conn) throws SQLException;
}
