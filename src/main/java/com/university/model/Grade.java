package com.university.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Grade {
    private int id;
    private int enrollmentId;
    private BigDecimal score;
    private String gradeLetter;
    private LocalDateTime gradedAt;

    public Grade() {}

    public Grade(int enrollmentId, BigDecimal score, String gradeLetter, LocalDateTime gradedAt) {
        this.enrollmentId = enrollmentId;
        this.score = score;
        this.gradeLetter = gradeLetter;
        this.gradedAt = gradedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public String getGradeLetter() { return gradeLetter; }
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }

    public LocalDateTime getGradedAt() { return gradedAt; }
    public void setGradedAt(LocalDateTime gradedAt) { this.gradedAt = gradedAt; }
}
