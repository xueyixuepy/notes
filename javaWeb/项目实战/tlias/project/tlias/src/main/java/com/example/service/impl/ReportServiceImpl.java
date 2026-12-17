package com.example.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.mapper.EmpMapper;
import com.example.pojo.JobOption;
import com.example.service.ReportService;

@Service
public class ReportServiceImpl implements ReportService {

  @Autowired
  private EmpMapper empMapper;
  public JobOption getEmpJobData(){
    List<Map<String,Object>> jobDataList = empMapper.countEmpJobData();
    List<Object> jobName = jobDataList.stream().map(dataMap -> {return dataMap.get("job_name");}).toList();
    List<Object> jobCount = jobDataList.stream().map(dataMap -> dataMap.get("job_count")).toList();
    return new JobOption(jobName,jobCount);
  }
  public List<Map<String,Object>> getEmpGenderData(){
    List<Map<String,Object>> genderDataList = empMapper.getEmpGenderData();
    return genderDataList;
  }

}
