package com.example.controller;




import java.security.PublicKey;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.pojo.Emp;
import com.example.pojo.EmpQueryParam;
import com.example.pojo.PageResult;
import com.example.pojo.Result;
import com.example.service.EmpService;

import lombok.extern.slf4j.Slf4j;



@Slf4j
@RequestMapping("/emps")
@RestController
public class EmpController {
  
  @Autowired
  private EmpService empService;

  // @GetMapping
  // public Result page(@RequestParam(defaultValue = "1") Integer page,@RequestParam(defaultValue = "10") Integer pageSize,
  //                    String name,Integer gender,
  //                    @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end
  //                   ){
  //   log.info("分页查询");
  //   PageResult<Emp> pageResult = empService.page(page,pageSize,name,gender,begin,end);

  //   return Result.success(pageResult);
  // }

  @GetMapping
  public Result page(EmpQueryParam empQueryParam){
    log.info("分页查询");
    PageResult<Emp> pageResult = empService.page(empQueryParam);

    return Result.success(pageResult);
  }

  @DeleteMapping
  public Result deleteByIds(@RequestParam String ids){
    empService.deleteByIds(ids);

    return Result.success();
  }

  @PostMapping
  public Result add(@RequestBody Emp emp){
    log.info("{}",emp);
    empService.add(emp);
    return Result.success();

  }

  //id在路径中
  @GetMapping("/{id}")
  public Result getEmpInfoById(@PathVariable Integer id){
    Emp emp = empService.getEmpInfoById(id);
    return Result.success(emp);
  }

  @PutMapping
  public Result update(@RequestBody Emp emp){
    empService.update(emp);

    return Result.success();
  }
  @GetMapping("/list")
  public Result getEmpList(){
    List<Emp> eList = empService.getEmpList();
    return Result.success(eList);
  }
}
