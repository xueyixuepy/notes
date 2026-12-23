package com.example.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.pojo.Dept;

@Mapper 
public interface DeptMapper {

  // @Results({
  //   @Result(column = "create_time",property = "createTime"),
  //   @Result(column = "update_time",property = "updateTime")
  // })
  
  //@Select("SELECT id,name,create_time createTime,update_time updateTime  FROM dept ORDER BY update_time DESC;")
  @Select("SELECT * FROM dept ORDER BY update_time DESC;")
  public List<Dept> findAll();

  @Delete("Delete FROM dept WHERE id = #{id}")
  public void deleteById(Integer id);

  @Insert("INSERT INTO dept(name,create_time,update_time) values(#{name},#{createTime},#{updateTime})")
  public void insert(Dept dept);

  @Select("SELECT * FROM dept WHERE id = #{id}")
  public Dept getById(Integer id);

  @Update("UPDATE dept SET name = #{name} ,update_time = #{updateTime} WHERE id = #{id}")
  public void updateById(Dept dept);

  @Select("SELECT COUNT(e.id) FROM dept d LEFT JOIN emp e ON d.id = e.dept_id WHERE d.id = #{id} GROUP BY d.id")
  public Integer getEmpCountById(Integer id);
}
