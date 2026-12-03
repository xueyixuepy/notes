package com.example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.mapper.UserMapper;
import java.util.List;
import com.example.pojo.User;



@SpringBootTest
class Mybatis01ApplicationTests {

	@Autowired 
	private UserMapper userMapper;

	@Test
	public void testFindAll() {
		List<User> userList = userMapper.findAll();
		userList.forEach(user->System.out.println(user));
		//userMapper.deleteById(1);
	}

	@Test 
	public void testInsert(){
		User user = new User(null,"gaoyuanyuan","666888","高圆圆",18);
		userMapper.insert(user);
	}

	@Test 
	public void testFindAllByUsernameAndPasssword(){
		List<User> userList = userMapper.selectByUAP("lvbu","123456");
		System.out.print(userList);
	}
}
