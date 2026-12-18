package com.example.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.example.pojo.Clazz;
import com.example.pojo.ClazzQueryParam;

@Mapper
public interface ClazzMapper {

  public List<Clazz> getInfo(ClazzQueryParam clazzQueryParam);
  

  @Delete("Delete FROM clazz WHERE id = #{id}")
  public void deleteById(Integer id);

  public void addClazz(Clazz clazz);

  @Select("SELECT * FROM clazz WHERE id = #{id} ")
  public Clazz getInfoById(Integer id);

  public void update(Clazz clazz);

  public List<Map<String,Object>> getStudentCountData();
} 
