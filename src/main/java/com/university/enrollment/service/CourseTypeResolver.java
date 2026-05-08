package com.university.enrollment.service;

import com.university.enrollment.domain.CourseTypeKind;
import org.springframework.stereotype.Component;

/**
 * 课程类型解析：优先使用 CSV 中显式类型；缺省或非法时按课程名称启发式推断。
 */
@Component
public class CourseTypeResolver {

    public String resolve(String courseName, String explicitType) {
        CourseTypeKind explicit = CourseTypeKind.fromLabel(explicitType);
        if (explicit != null) {
            return explicit.name();
        }
        return inferFromCourseName(courseName);
    }

    private String inferFromCourseName(String courseName) {
        if (courseName == null || courseName.isBlank()) {
            return CourseTypeKind.选修课.name();
        }
        String n = courseName;
        if (containsAny(n, "体育", "英语", "思想", "概论", "通识", "心理健康", "军事", "高等数学", "线性代数")) {
            return CourseTypeKind.公共课.name();
        }
        if (containsAny(n, "实验", "实训", "课程设计", "专业导论", "毕业设计")) {
            return CourseTypeKind.专业课.name();
        }
        if (containsAny(n, "程序设计", "数据结构", "操作系统", "数据库", "计算机网络", "编译原理")) {
            return CourseTypeKind.专业课.name();
        }
        return CourseTypeKind.选修课.name();
    }

    private static boolean containsAny(String text, String... keys) {
        for (String k : keys) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }
}
