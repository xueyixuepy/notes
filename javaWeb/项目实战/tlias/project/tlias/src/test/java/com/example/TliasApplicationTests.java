package com.example;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.mapper.DeptMapper;
import com.example.pojo.Dept;
import com.example.service.DeptService;;

@SpringBootTest
class TliasApplicationTests {

	@Autowired 
	private DeptMapper deptMapper;

	@Autowired 
	private DeptService deptService;

	@Test
	void contextLoads() {
		// List<Dept> deptList = deptMapper.findAll();
		// System.out.print(deptList);
		// deptService.deleteById(6);

		// Dept dept = new Dept();
		// dept.setName("教研部");
		// deptMapper.insert(dept);

		Dept dept = new Dept();
		dept.setName("财务部");
		dept.setId(8);
		deptService.updateById(dept);
	}

}
