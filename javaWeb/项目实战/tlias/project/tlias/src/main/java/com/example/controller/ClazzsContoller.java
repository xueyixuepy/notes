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

import com.example.pojo.Clazz;
import com.example.pojo.ClazzQueryParam;
import com.example.pojo.PageResult;
import com.example.pojo.Result;
import com.example.service.ClazzsService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestMapping("/clazzs")
@RestController
public class ClazzsContoller {
  
  @Autowired
  private ClazzsService clazzsService;

  @GetMapping
  public Result getPageInfo(ClazzQueryParam clazzQueryParam){
    log.info("查询信息：{}",clazzQueryParam);
    PageResult<Clazz> pageResult = clazzsService.getPageInfo(clazzQueryParam); 
    log.info("返回结果{}",pageResult);
    return Result.success(pageResult);
  } 

  @DeleteMapping("/{id}")
  public Result deleteById(@PathVariable Integer id){

    clazzsService.deleteById(id);
    return Result.success();
  }

  @PostMapping
  public Result addClazz(@RequestBody Clazz clazz){
    clazzsService.addClazz(clazz);
    return Result.success();
  }
  @GetMapping("/{id}")
  public Result getInfoById(@PathVariable Integer id){

    return Result.success(clazzsService.getInfoById(id));
  }

  @PutMapping
  public Result update(@RequestBody Clazz clazz){
    clazzsService.update(clazz);
    return Result.success();

  } 
  @GetMapping("/list")
  public Result getAllInfo(){
    return Result.success(clazzsService.getAllInfo());
  }

}
