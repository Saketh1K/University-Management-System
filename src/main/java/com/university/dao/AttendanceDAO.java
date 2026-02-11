package com.university.dao;

import com.university.model.Attendance;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface AttendanceDAO {
    Attendance createAttendance(Attendance attendance, Connection conn) throws SQLException;
    List<Attendance> findByEnrollmentId(int enrollmentId);
}
