package com.example.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.pojo.DegreeOption;
import com.example.pojo.Student;
import com.example.pojo.StudentQueryParam;

@Mapper
public interface StudentMapper {

  public List<Student> getInfo(); 
  public void deleteByIds(List<Integer> ids);
  public void addStudent(Student student);

  @Select("SELECT * FROM student WHERE id = #{id}")
  public Student getInfoById(Integer id);

  public void update(Student student);

  @Select("SELECT violation_count,violation_score FROM student WHERE id = #{id}")
  public Student getViolationInfoById(Integer id);

  @Update("UPDATE student SET violation_count = #{violationCount},violation_score = #{violationScore} WHERE id = #{id}")
  public void updateViolationInfo(Student student);

  public List<Map<String,Object>> getStudentDegreeData();
} 
