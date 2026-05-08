package com.university.enrollment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ImportCsvRequest {

    @NotBlank(message = "CSV 内容不能为空")
    private String csv;
}
