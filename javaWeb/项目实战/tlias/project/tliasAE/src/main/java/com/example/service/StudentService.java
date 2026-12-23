package com.example.service;

import java.util.List;

import com.example.pojo.DegreeOption;
import com.example.pojo.PageResult;
import com.example.pojo.Student;
import com.example.pojo.StudentQueryParam;

public interface StudentService {
  
  public PageResult<Student> getPageInfo(StudentQueryParam studentQueryParam);
  public void deleteByIds(List<Integer> ids);
  public void addStudent(Student student);
  public Student getInfoById(Integer id);
  public void update(Student student);
  public void violation(Integer id,Integer score);
}
