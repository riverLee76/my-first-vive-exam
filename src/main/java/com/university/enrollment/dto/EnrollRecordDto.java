package com.university.enrollment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollRecordDto {

    private String studentId;
    private String courseId;
    private String courseName;
    private String courseType;
    private LocalDateTime enrollTime;
}
