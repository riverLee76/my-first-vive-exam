package com.university.enrollment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "enrollments",
        indexes = {
                @Index(name = "idx_enroll_student", columnList = "student_id"),
                @Index(name = "idx_enroll_course", columnList = "course_id"),
                @Index(name = "idx_enroll_course_type", columnList = "course_type")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class EnrollRecord {

    @EmbeddedId
    private EnrollRecordId id;

    @Column(name = "course_name", nullable = false, length = 100)
    private String courseName;

    @Column(name = "course_type", nullable = false, length = 20)
    private String courseType;

    @Column(name = "enroll_time")
    private LocalDateTime enrollTime;

    public EnrollRecord(EnrollRecordId id, String courseName, String courseType, LocalDateTime enrollTime) {
        this.id = id;
        this.courseName = courseName;
        this.courseType = courseType;
        this.enrollTime = enrollTime;
    }

    public String getStudentId() {
        return id != null ? id.getStudentId() : null;
    }

    public String getCourseId() {
        return id != null ? id.getCourseId() : null;
    }

    @Override
    public String toString() {
        return String.format("学生ID：%s，课程ID：%s，课程名称：%s", getStudentId(), getCourseId(), courseName);
    }
}
