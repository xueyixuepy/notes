package com.example.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RestController;

import com.example.anno.Log;
import com.example.pojo.Dept;
import com.example.pojo.Result;
import com.example.service.DeptService;


@RestController 
public class DeptController {
  @Autowired 
  private DeptService deptService;

  @GetMapping("/depts")
  public Result list(){
    System.out.print("查询全部部门");
    List<Dept> deptList =  deptService.findAll();
    return Result.success(deptList);
  }

  // @DeleteMapping("/depts")
  // public Result delete(HttpServletRequest request){
  //   String idStr = request.getParameter("id");
  //   int id = Integer.parseInt(idStr);
  //   return Result.success();
  // }
  // @DeleteMapping("/depts")
  // public Result delete(@RequestParam("id")Integer deptId){

  //   return Result.success();
  // }
  @Log
  @DeleteMapping("/depts")
  public Result delete(Integer id){
    deptService.deleteById(id);
    return Result.success();
  }
  @Log
  @PostMapping("/depts")
  public Result add(@RequestBody Dept dept){
    deptService.add(dept);
    return Result.success();
  }

  @GetMapping("/depts/{id}")
  public Result getById(@PathVariable Integer id){
    Dept dept = deptService.getById(id);
    return Result.success(dept);
  }

  @Log
  @PutMapping("/depts")
  public Result updateById(@RequestBody Dept dept){
    deptService.updateById(dept);
    return Result.success();
  }
}
