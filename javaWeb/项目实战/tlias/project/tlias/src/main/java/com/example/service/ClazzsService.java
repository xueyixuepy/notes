package com.example.service;


import java.util.List;

import com.example.pojo.Clazz;
import com.example.pojo.ClazzQueryParam;
import com.example.pojo.PageResult;

public interface ClazzsService {
  
  public PageResult<Clazz> getPageInfo(ClazzQueryParam clazzQueryParam);
  public void deleteById(Integer id);

  public void addClazz(Clazz clazz);
  public Clazz getInfoById(Integer id);

  public void update(Clazz clazz);
  public List<Clazz> getAllInfo();
}
