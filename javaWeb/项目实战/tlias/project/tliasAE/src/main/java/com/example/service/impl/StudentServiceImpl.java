package com.example.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.mapper.StudentMapper;
import com.example.pojo.DegreeOption;
import com.example.pojo.PageResult;
import com.example.pojo.Student;
import com.example.pojo.StudentQueryParam;
import com.example.service.StudentService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;


@Service
public class StudentServiceImpl implements StudentService{
  
  @Autowired
  private StudentMapper studentMapper;

  @Override
  public PageResult<Student> getPageInfo(StudentQueryParam studentQueryParam){
    PageHelper.startPage(studentQueryParam.getPage(),studentQueryParam.getPageSize());
    List<Student> sList = studentMapper.getInfo();
    Page<Student> sPage = (Page<Student>) sList;
    PageResult<Student> pageResult = new PageResult<>(sPage.getTotal(),sPage.getResult());
    sPage.close();
    return pageResult;
    
  }
  @Override
  public void deleteByIds(List<Integer> ids){

    studentMapper.deleteByIds(ids);

  }

  @Override
  public void addStudent(Student student){
    student.setCreateTime(LocalDateTime.now());
    student.setUpdateTime(LocalDateTime.now());
    studentMapper.addStudent(student);
  }
  @Override
  public Student getInfoById(Integer id){
    Student student = studentMapper.getInfoById(id);
    return  student;
  }
  @Override
  public void update(Student student){
    student.setUpdateTime(LocalDateTime.now());
    studentMapper.update(student);
  }
  @Override
  public void violation(Integer id,Integer score){
    Student student = studentMapper.getViolationInfoById(id);
    student.setViolationCount((short)(student.getViolationCount() + 1));
    student.setViolationScore((short)(student.getViolationScore() + score));
    student.setId(id);
    studentMapper.updateViolationInfo(student);
  }

}
