package com.university.enrollment.repository;

import com.university.enrollment.entity.EnrollRecord;
import com.university.enrollment.entity.EnrollRecordId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EnrollRecordRepository extends JpaRepository<EnrollRecord, EnrollRecordId>,
        JpaSpecificationExecutor<EnrollRecord> {
}
