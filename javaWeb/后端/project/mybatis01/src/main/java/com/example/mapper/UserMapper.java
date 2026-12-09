package com.example.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import com.example.pojo.User;
@Mapper 
public interface UserMapper {

  // @Select("SELECT * FROM user")
  // public List<User> findAll();
  public List<User> findAll();

  @Delete("delete from user where id = #{id}")
  public void deleteById(Integer id);

  @Insert("INSERT INTO user(username,password,name,age) values  (#{username},#{password},#{name},#{age})")
  public void insert(User user);

  @Select("SELECT * FROM user WHERE username = #{username} AND password = #{password}")
  public List<User> selectByUAP(@Param("username") String username,@Param("password") String password);
}
