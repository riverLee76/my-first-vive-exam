package com.university.enrollment.domain;

/**
 * 课程类型：与业务约定及 CSV 第四列一致。
 */
public enum CourseTypeKind {
    公共课,
    专业课,
    选修课;

    public static CourseTypeKind fromLabel(String label) {
        if (label == null || label.isBlank()) {
            return null;
        }
        String t = label.trim();
        for (CourseTypeKind k : values()) {
            if (k.name().equals(t)) {
                return k;
            }
        }
        return null;
    }
}
