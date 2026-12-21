package com.example.service.impl;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.mapper.EmpExperMapper;
import com.example.mapper.EmpMapper;
import com.example.pojo.Emp;
import com.example.pojo.EmpExpr;
import com.example.pojo.EmpLog;
import com.example.pojo.EmpQueryParam;
import com.example.pojo.LoginInfo;
import com.example.pojo.PageResult;
import com.example.service.EmpLogService;
import com.example.service.EmpService;
import com.example.utils.JwtUtils;

import lombok.extern.slf4j.Slf4j;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

@Slf4j
@Service
public class EmpServiceImpl implements EmpService {

  @Autowired
  private EmpMapper empMapper;
  
  @Autowired 
  private EmpExperMapper empExperMapper;

  @Autowired
  private EmpLogService empLogService;
  // @Override
  // public PageResult<Emp> page(Integer page ,Integer pageSize,String name,Integer gender,LocalDate begin, LocalDate end){
  //   //不使用PageHelper的原始做法
  //   // List<Emp> list = empMapper.pageList((page-1)*pageSize, pageSize);
  //   // Long count = empMapper.count();
  //   // PageResult<Emp> pageResult = new  PageResult<>(count,list);
  //   PageHelper.startPage(page,pageSize);
  //   //List<Emp> list = empMapper.list();
  //   List<Emp> list = empMapper.conList(name,gender,begin,end);
  //   Page<Emp> pageList = (Page<Emp>) list;
  //   PageResult<Emp> pageResult = new  PageResult<>(pageList.getTotal(),pageList.getResult());

  //   pageList.close();
  //   return pageResult;
  // } 

  @Override
  public PageResult<Emp> page(EmpQueryParam empQueryParam){
    PageHelper.startPage(empQueryParam.getPage(),empQueryParam.getPageSize());
    List<Emp> list = empMapper.conList(empQueryParam);
    Page<Emp> pageList = (Page<Emp>) list;
    log.info("总块数:{}",pageList.getTotal());
    log.info("分页结果:{}",pageList.getResult());
    PageResult<Emp> pageResult = new  PageResult<>(pageList.getTotal(),pageList.getResult());

    pageList.close();
    return pageResult;

  }

  @Transactional
  @Override
  public void deleteByIds(String ids){
    List<Integer> list = Arrays.stream(ids.split(","))
            .map(Integer::parseInt)
            .toList();
    empExperMapper.deleteByEmpIds(list);
    empMapper.deleteByIds(list);

  }

  @Transactional
  @Override
  public void add(Emp emp){
    try{
      emp.setCreateTime(LocalDateTime.now());
      emp.setUpdateTime(LocalDateTime.now());
      List<EmpExpr> exprList = emp.getExprList();
      empMapper.addEmp(emp);

      //Integer empId = empMapper.getEmpId(emp.getUsername());
      // for(EmpExpr empExpr:exprList){
      //   empExpr.setEmpId(empId);
      //   log.info("{}",empExpr);
      //   //empMapper.addExpr(empExpr);
      // }

      if(exprList.size()!=0){
        exprList.forEach(expr->{
          expr.setEmpId(emp.getId());
        });
        empExperMapper.addExpr(exprList);
      }

      //empMapper.addEmpExpr(emp.getExprList());
    }
    finally{
      EmpLog empLog = new EmpLog(null,LocalDateTime.now(),"新增员工" + emp);
      empLogService.insertLog(empLog);
    }
  }


  @Override
  public Emp getEmpInfoById(Integer id){
    return empMapper.getEmpInfoById(id);

  }

  @Override
  public void update(Emp emp){

    //修改员工基本信息
    empMapper.updateById(emp);


    //删去员工工作经历,然后再加回去
    List<Integer> ids = new ArrayList<>();
    ids.add(emp.getId());
    empExperMapper.deleteByEmpIds(ids);

    List<EmpExpr> exprList = emp.getExprList();
    if(exprList.size()!=0){
      exprList.stream().forEach((expr)->{
        expr.setEmpId(emp.getId());
      });
      empExperMapper.addExpr(emp.getExprList());
    }

  }
  @Override
  public List<Emp> getEmpList(){
    return empMapper.list();
  }

  @Override
  public LoginInfo login(Emp emp){
    Emp e = empMapper.getEmpByUsernameAndPassword(emp);
    if(e!=null){
      Map<String,Object> claimsMap = new HashMap<>();
      claimsMap.put("name",e.getName());
      claimsMap.put("username",e.getUsername());
      claimsMap.put("id", e.getId());

      String jwt = JwtUtils.generateJwt(claimsMap);
      String token = jwt;
      log.info("生成令牌：{}",token);

      return new LoginInfo(e.getId(),e.getUsername(),e.getName(),token);

    }
    else{
      return null;
    }

  }
}
