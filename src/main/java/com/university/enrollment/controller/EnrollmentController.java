package com.university.enrollment.controller;

import com.university.enrollment.dto.ImportCsvRequest;
import com.university.enrollment.dto.EnrollRecordDto;
import com.university.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping(value = "/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, List<EnrollRecordDto>> importCsv(@Valid @RequestBody ImportCsvRequest request) {
        return enrollmentService.importCsvAndGroup(request.getCsv());
    }

    @GetMapping
    public Map<String, List<EnrollRecordDto>> search(
            @RequestParam(name = "q", required = false) String keyword) {
        return enrollmentService.searchGrouped(keyword);
    }
}
