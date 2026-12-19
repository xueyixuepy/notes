package com.example.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.example.pojo.Emp;
import com.example.pojo.EmpExpr;
import com.example.pojo.EmpQueryParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
@Mapper
public interface EmpMapper {
  
  //分页查询
  @Select("SELECT e.*,d.name deptName FROM emp e LEFT JOIN dept d ON e.dept_id = d.id ORDER BY e.update_time DESC LIMIT #{start},#{pageSize}")
  public List<Emp> pageList(Integer start,Integer pageSize);

  //查询同上,但是不分页
  @Select("SELECT e.*,d.name deptName FROM emp e LEFT JOIN dept d ON e.dept_id = d.id ORDER BY e.update_time DESC")
  public List<Emp> list();

  //查询同上,条件查询,用配置文件的方法设定
  //@Select("SELECT e.*,d.name deptName FROM emp e LEFT JOIN dept d ON e.dept_id = d.id  WHERE e.name LIKE %#{name}% AND e.gender = #{gender} AND e.entry_date BETWEEN #{begin} AND #{end} ORDER BY e.update_time DESC" )
  //public List<Emp> conList(String name,Integer gender,LocalDate begin,LocalDate end);

  public List<Emp> conList(EmpQueryParam empQueryParam);


  // 查询总记录数
  @Select("SELECT COUNT(*) FROM emp LEFT JOIN dept ON emp.dept_id = dept.id")
  public Long count();

  

  @Delete("Delete FROM emp WHERE id = #{id} ")
  public void deleteById(Integer id);

  // @Delete("Delete FROM emp_expr WHERE emp_id = #{id}")
  // public void deleteExprById(Integer id);

  @Options(useGeneratedKeys = true,keyProperty = "id")
  @Insert("INSERT INTO emp(username ,password ,name,gender ,phone,job,salary ,image,entry_date ,dept_id,create_time ,update_time)  VALUES(#{username},#{password},#{name},#{gender},#{phone},#{job},#{salary},#{image},#{entryDate},#{deptId},#{createTime},#{updateTime})")
  public void addEmp(Emp emp);

  // @Insert("INSERT INTO emp_expr(emp_id,begin,end,company,job) VALUES (#{empId},#{begin},#{end},#{company},#{job})")
  // public void addExpr(EmpExpr empExpr);

  // @Select("SELECT id FROM emp WHERE username = #{username}")
  // public Integer getEmpId(String username);

  public void deleteByIds(List<Integer> ids);

  //查询回显
  public Emp getEmpInfoById(Integer id); 

  //更新基本信息
  //@Update("UPDATE emp SET username = #{username},password=#{password},name=#{name},gender=#{gender},phone=#{phone},job=#{job},salary=#{salary},image=#{image},entry_date=#{entryDate},dept_id=#{deptId},update_time=#{updateTime} WHERE id =#{id}")
  public void updateById(Emp emp);

  public List<Map<String,Object>> countEmpJobData();

  public List<Map<String,Object>> getEmpGenderData();

  @Select("SELECT id,username,name FROM emp WHERE username = #{username} AND password = #{password}")
  public Emp getEmpByUsernameAndPassword(Emp emp);
}
