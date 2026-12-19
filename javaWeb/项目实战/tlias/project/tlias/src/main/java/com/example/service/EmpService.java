package com.example.service;



import java.time.LocalDate;
import java.util.List;

import com.example.pojo.Emp;
import com.example.pojo.EmpQueryParam;
import com.example.pojo.LoginInfo;
import com.example.pojo.PageResult;

public interface EmpService {
  
  //public PageResult<Emp> page(Integer page ,Integer pageSize,String name,Integer gender,  LocalDate begin,  LocalDate end);
  public PageResult<Emp> page(EmpQueryParam empQueryParam);
  
  public void deleteByIds(String ids);

  public void add(Emp emp);

  public Emp getEmpInfoById(Integer id);

  public void update(Emp emp);

  public List<Emp> getEmpList();

  public LoginInfo login(Emp emp);
}
