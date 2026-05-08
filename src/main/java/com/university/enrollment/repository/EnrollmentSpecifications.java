package com.university.enrollment.repository;

import com.university.enrollment.entity.EnrollRecord;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class EnrollmentSpecifications {

    private EnrollmentSpecifications() {
    }

    /**
     * 关键词在 studentId、courseId、courseName、courseType 任一字段中匹配（忽略大小写）。
     */
    public static Specification<EnrollRecord> matchesKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("id").get("studentId")), pattern),
                cb.like(cb.lower(root.get("id").get("courseId")), pattern),
                cb.like(cb.lower(root.get("courseName")), pattern),
                cb.like(cb.lower(root.get("courseType")), pattern)
        );
    }
}
