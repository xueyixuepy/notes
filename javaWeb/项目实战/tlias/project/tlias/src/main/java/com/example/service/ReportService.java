package com.example.service;

import java.util.List;
import java.util.Map;

import com.example.pojo.JobOption;

public interface ReportService {
  public JobOption getEmpJobData();
  public List<Map<String,Object>> getEmpGenderData();
}
