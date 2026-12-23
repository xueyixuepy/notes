package com.example.service.impl;
import com.example.exception.BusinessException;
import com.example.mapper.DeptMapper;
import com.example.pojo.Dept;
import com.example.service.DeptService;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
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
    Integer cout =  deptMapper.getEmpCountById(id);
    log.info("该部门下还有{}名员工",cout);
    if(cout==0){
      deptMapper.deleteById(id);

    }
    else{
      throw new BusinessException(String.format("该部门下还有%d名员工",cout));
    }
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
