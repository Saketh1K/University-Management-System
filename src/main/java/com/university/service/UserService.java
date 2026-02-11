package com.university.service;

import com.university.model.Faculty;
import com.university.model.Student;
import com.university.model.User;
import java.util.Optional;

public interface UserService {
    Optional<User> login(String username, String password);
    Student registerStudent(Student student, String password);
    Faculty registerFaculty(Faculty faculty, String password);
}
