package com.example.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.example.pojo.EmpExpr;
import java.util.List;

@Mapper
public interface EmpExperMapper {
  
  public void addExpr(List<EmpExpr> exprList);

  public void deleteByEmpIds(List<Integer> ids);

}
