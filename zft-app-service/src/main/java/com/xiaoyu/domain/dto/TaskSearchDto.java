package com.xiaoyu.domain.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class TaskSearchDto {

    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String innerCode;
    private Integer userId;
    private String taskCode;
    private Integer status;
    private Boolean isRepair;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate start;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate end;
}
