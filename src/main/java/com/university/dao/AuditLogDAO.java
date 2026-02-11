package com.university.dao;

import com.university.model.AuditLog;
import java.sql.Connection;
import java.sql.SQLException;

public interface AuditLogDAO {
    void log(AuditLog log, Connection conn) throws SQLException;
}
