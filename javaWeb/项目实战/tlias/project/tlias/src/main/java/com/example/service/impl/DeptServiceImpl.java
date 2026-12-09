package com.example.service.impl;
import com.example.mapper.DeptMapper;
import com.example.pojo.Dept;
import com.example.service.DeptService;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DeptServiceImpl implements DeptService {
  
  @Autowired 
  private DeptMapper deptMapper;

  @Override 
  public List<Dept> findAll(){
      return deptMapper.findAll();

  }
  @Override 
  public void deleteById(Integer id){
    deptMapper.deleteById(id);
    System.out.print("id");
  }

  @Override 
  public void add(Dept dept){
    dept.setCreateTime(LocalDateTime.now());
    dept.setUpdateTime(LocalDateTime.now());
    deptMapper.insert(dept);
  }

  @Override
  public Dept getById(Integer id){

    Dept dept = deptMapper.getById(id);
    return dept;
  }
  @Override
  public void updateById(Dept dept){
    dept.setUpdateTime(LocalDateTime.now());
    deptMapper.updateById(dept);
  }
}
