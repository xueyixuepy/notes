package com.example.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pojo.ClazzOption;
import com.example.pojo.DegreeOption;
import com.example.pojo.JobOption;
import com.example.pojo.Result;
import com.example.service.ReportService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestMapping("/report")
@RestController
public class ReportController {

  @Autowired
  private ReportService reportService;

  @GetMapping("/empJobData")
  public Result getEmpJobData(){

    log.info("查询员工职位信息");
    JobOption jobOption = reportService.getEmpJobData();
    return Result.success(jobOption);
  }

  @GetMapping("/empGenderData")
  public Result getEmpGenderData(){

    log.info("查询员工性别信息");
    List<Map<String,Object>> genderDataList = reportService.getEmpGenderData();
    return Result.success(genderDataList);
  }

  @GetMapping("/studentDegreeData")
  public Result getStudentDegreeData(){
    List<Map<String,Object>> dList = reportService.getStudentDegreeData();
    log.info("学历信息:{}",dList);
    return Result.success(dList);
  }
  @GetMapping("/studentCountData")
  public Result getStudentCountData(){
    ClazzOption clazzOption = reportService.getStudentCountData();
    return Result.success(clazzOption);
  }

}
