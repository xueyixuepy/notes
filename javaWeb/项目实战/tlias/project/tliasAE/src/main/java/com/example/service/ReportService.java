package com.example.service;

import java.util.List;
import java.util.Map;

import com.example.pojo.ClazzOption;
import com.example.pojo.DegreeOption;
import com.example.pojo.JobOption;

public interface ReportService {
  public JobOption getEmpJobData();
  public List<Map<String,Object>> getEmpGenderData();
  public List<Map<String,Object>> getStudentDegreeData();
  public ClazzOption getStudentCountData();
}
