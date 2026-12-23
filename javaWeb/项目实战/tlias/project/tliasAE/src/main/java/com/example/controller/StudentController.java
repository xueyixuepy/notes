package com.example.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.pojo.PageResult;
import com.example.pojo.Result;
import com.example.pojo.Student;
import com.example.pojo.StudentQueryParam;
import com.example.service.StudentService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestMapping("/students")
@RestController
public class StudentController {
  
  @Autowired
  private StudentService studentService;

  @GetMapping
  public Result getPageInfo(StudentQueryParam studentQueryParam){
    PageResult<Student> pageResult = studentService.getPageInfo(studentQueryParam);
    return Result.success(pageResult);
  }

  @DeleteMapping("/{ids}")
  public Result deleteById(@PathVariable List<Integer> ids){
    log.info("删除ids:{}",ids);
    studentService.deleteByIds(ids);
    return Result.success();
  }

  @PostMapping
  public Result addStudent(@RequestBody Student student){
    studentService.addStudent(student);
    return Result.success();
  }

  @GetMapping("/{id}")
  public Result getInfoById(@PathVariable Integer id){
    Student student = studentService.getInfoById(id);
    return Result.success(student);
  }

  @PutMapping
  public Result update(@RequestBody Student student){
    studentService.update(student);
    return Result.success();
  }

  @PutMapping("/violation/{id}/{score}")
  public Result violation(@PathVariable Integer id,@PathVariable Integer score){
    log.info("id是:{}",id);
    studentService.violation(id, score);
    return Result.success();

  }
}
