package com.university.service;

import com.university.config.DatabaseConnection;
import com.university.dao.*;
import com.university.model.Faculty;
import com.university.model.Role;
import com.university.model.Student;
import com.university.model.User;
import com.university.util.PasswordUtils;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class UserServiceImpl implements UserService {

    private UserDAO userDAO = new UserDAOImpl();
    private StudentDAO studentDAO = new StudentDAOImpl();
    private FacultyDAO facultyDAO = new FacultyDAOImpl();

    @Override
    public Optional<User> login(String username, String password) {
        Optional<User> userOpt = userDAO.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Override
    public Student registerStudent(Student student, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Create User
                User user = new User(student.getEmail(), PasswordUtils.hashPassword(password), Role.STUDENT);
                user = userDAO.createUser(user, conn);
                
                // 2. Create Student linked to User
                student.setUserId(user.getId());
                student = studentDAO.createStudent(student, conn);
                
                conn.commit();
                return student;
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Registration failed", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during registration", e);
        }
    }

    @Override
    public Faculty registerFaculty(Faculty faculty, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Create User
                User user = new User(faculty.getEmail(), PasswordUtils.hashPassword(password), Role.FACULTY);
                user = userDAO.createUser(user, conn);
                
                // 2. Create Faculty linked to User
                faculty.setUserId(user.getId());
                faculty = facultyDAO.createFaculty(faculty, conn);
                
                conn.commit();
                return faculty;
            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Registration failed", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during registration", e);
        }
    }
}
