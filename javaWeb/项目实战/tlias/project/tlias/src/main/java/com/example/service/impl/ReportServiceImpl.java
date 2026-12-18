package com.example.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.mapper.ClazzMapper;
import com.example.mapper.EmpMapper;
import com.example.mapper.StudentMapper;
import com.example.pojo.ClazzOption;
import com.example.pojo.DegreeOption;
import com.example.pojo.JobOption;
import com.example.service.ReportService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ReportServiceImpl implements ReportService {

  @Autowired
  private EmpMapper empMapper;

  @Autowired
  private StudentMapper studentMapper;

  @Autowired
  private ClazzMapper clazzMapper;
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
  @Override
  public List<Map<String,Object>> getStudentDegreeData(){
    return studentMapper.getStudentDegreeData();
  }
  @Override
  public ClazzOption getStudentCountData(){
    List<Map<String,Object>> mapList = clazzMapper.getStudentCountData();
    List<String> clazzList = mapList.stream().map(m->(String)m.get("clazzName")).toList();
    log.info("班级名称列表:{}",clazzList);
    List<Long> dataList = mapList.stream().map(m->(Long)m.get("data")).toList();
    log.info("班级人数列表:{}",dataList);

    return new ClazzOption(clazzList,dataList);
  
  }

}
