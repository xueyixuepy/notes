package com.example.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.mapper.ClazzMapper;
import com.example.pojo.Clazz;
import com.example.pojo.ClazzQueryParam;
import com.example.pojo.PageResult;
import com.example.service.ClazzsService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class ClazzsServiceImpl implements ClazzsService {
  
  @Autowired
  private ClazzMapper clazzMapper;

  @Override
  public PageResult<Clazz> getPageInfo(ClazzQueryParam clazzQueryParam){
    PageHelper.startPage(clazzQueryParam.getPage(),clazzQueryParam.getPageSize());
    

    List<Clazz> clazzList = clazzMapper.getInfo(clazzQueryParam);
    log.info("完整查询:{}",clazzList);
    Page<Clazz> clazzPageList = (Page<Clazz>) clazzList;
    log.info("总块数:{}",clazzPageList.getTotal());
    log.info("分页结果:{}",clazzPageList.getResult());
    List<Clazz> cList = clazzPageList.getResult();
    cList.stream().forEach(clazz -> {
      LocalDate beginDate = clazz.getBeginDate();
      LocalDate endDate = clazz.getEndDate();
      LocalDate now = LocalDate.now();
      String status;
      if(now.compareTo(beginDate)<0){
        status = "未开班";
      }
      else if(now.compareTo(beginDate)>=0 && now.compareTo(endDate)<=0 ){
        status = "已开班";
      }
      else{
        status = "已结课";
      }
      clazz.setStatus(status);
    });
    PageResult<Clazz> pageResult = new PageResult<>(clazzPageList.getTotal(),cList);
    clazzPageList.close();
    log.info("分页结果:{}",pageResult);
    return pageResult;

  }
  @Override
  public void deleteById(Integer id){
    clazzMapper.deleteById(id);

  }
  @Override
  public void addClazz(Clazz clazz){
    clazz.setUpdateTime(LocalDateTime.now());
    clazz.setCreateTime(LocalDateTime.now());
    clazzMapper.addClazz(clazz);
  }

  @Override
  public Clazz getInfoById(Integer id){
    return clazzMapper.getInfoById(id);

  }
  @Override
  public void update(Clazz clazz){
    clazz.setUpdateTime(LocalDateTime.now());
    clazzMapper.update(clazz);

  }

  @Override
  public List<Clazz> getAllInfo(){
    return clazzMapper.getInfo(null);

  }
}
