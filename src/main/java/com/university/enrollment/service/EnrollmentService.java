package com.university.enrollment.service;

import com.university.enrollment.domain.CourseTypeKind;
import com.university.enrollment.dto.EnrollRecordDto;
import com.university.enrollment.entity.EnrollRecord;
import com.university.enrollment.entity.EnrollRecordId;
import com.university.enrollment.repository.EnrollRecordRepository;
import com.university.enrollment.repository.EnrollmentSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private static final int SAVE_BATCH_SIZE = 128;

    private final EnrollRecordRepository enrollRecordRepository;
    private final CourseTypeResolver courseTypeResolver;

    /**
     * 解析 CSV，去重、排序、分类后写入数据库，并返回按课程类型分组的结果。
     */
    @Transactional
    public Map<String, List<EnrollRecordDto>> importCsvAndGroup(String csvText) {
        List<EnrollRecord> parsed = parseCsv(csvText);
        List<EnrollRecord> dedupedSorted = dedupeAndSort(parsed);
        saveInBatches(dedupedSorted);
        return groupByCourseType(toDtos(dedupedSorted));
    }

    /**
     * 按关键词检索（空则全量），结果已去重键约束下排序，并按课程类型分组。
     */
    @Transactional(readOnly = true)
    public Map<String, List<EnrollRecordDto>> searchGrouped(String keyword) {
        Specification<EnrollRecord> spec = EnrollmentSpecifications.matchesKeyword(keyword);
        List<EnrollRecord> list = new ArrayList<>(enrollRecordRepository.findAll(spec));
        list.sort(Comparator
                .comparing(EnrollRecord::getStudentId, Comparator.nullsLast(String::compareTo))
                .thenComparing(EnrollRecord::getCourseId, Comparator.nullsLast(String::compareTo)));
        return groupByCourseType(toDtos(list));
    }

    private List<EnrollRecord> parseCsv(String csvText) {
        if (csvText == null || csvText.isBlank()) {
            return List.of();
        }
        LocalDateTime now = LocalDateTime.now();
        List<EnrollRecord> out = new ArrayList<>();
        String[] lines = csvText.split("\\R");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",", 4);
            if (parts.length < 3) {
                continue;
            }
            String studentId = parts[0].trim();
            String courseId = parts[1].trim();
            String courseName = parts[2].trim();
            String explicitType = parts.length >= 4 ? parts[3].trim() : "";
            if (studentId.isEmpty() || courseId.isEmpty() || courseName.isEmpty()) {
                continue;
            }
            String courseType = courseTypeResolver.resolve(courseName, explicitType);
            EnrollRecordId id = new EnrollRecordId(studentId, courseId);
            out.add(new EnrollRecord(id, courseName, courseType, now));
        }
        return out;
    }

    /**
     * studentId + courseId 重复时保留首次出现记录。
     */
    private List<EnrollRecord> dedupeAndSort(List<EnrollRecord> records) {
        Map<String, EnrollRecord> unique = new LinkedHashMap<>();
        for (EnrollRecord r : records) {
            String key = r.getStudentId() + "\0" + r.getCourseId();
            unique.putIfAbsent(key, r);
        }
        return unique.values().stream()
                .sorted(Comparator
                        .comparing(EnrollRecord::getStudentId, Comparator.nullsLast(String::compareTo))
                        .thenComparing(EnrollRecord::getCourseId, Comparator.nullsLast(String::compareTo)))
                .collect(Collectors.toList());
    }

    private void saveInBatches(List<EnrollRecord> records) {
        for (int i = 0; i < records.size(); i += SAVE_BATCH_SIZE) {
            int end = Math.min(i + SAVE_BATCH_SIZE, records.size());
            enrollRecordRepository.saveAll(records.subList(i, end));
        }
    }

    private List<EnrollRecordDto> toDtos(List<EnrollRecord> records) {
        List<EnrollRecordDto> dtos = new ArrayList<>(records.size());
        for (EnrollRecord e : records) {
            dtos.add(new EnrollRecordDto(
                    e.getStudentId(),
                    e.getCourseId(),
                    e.getCourseName(),
                    e.getCourseType(),
                    e.getEnrollTime()
            ));
        }
        return dtos;
    }

    private Map<String, List<EnrollRecordDto>> groupByCourseType(List<EnrollRecordDto> sorted) {
        Map<String, List<EnrollRecordDto>> map = new LinkedHashMap<>();
        for (CourseTypeKind k : CourseTypeKind.values()) {
            map.put(k.name(), new ArrayList<>());
        }
        for (EnrollRecordDto d : sorted) {
            String type = normalizeTypeLabel(d.getCourseType());
            d.setCourseType(type);
            map.computeIfAbsent(type, t -> new ArrayList<>()).add(d);
        }
        return map;
    }

    private String normalizeTypeLabel(String courseType) {
        CourseTypeKind k = CourseTypeKind.fromLabel(courseType);
        if (k != null) {
            return k.name();
        }
        if (courseType == null || courseType.isBlank()) {
            return CourseTypeKind.选修课.name();
        }
        return courseType.trim();
    }
}
