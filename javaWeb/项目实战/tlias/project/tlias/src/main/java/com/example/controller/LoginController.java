package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.exception.BusinessException;
import com.example.pojo.Emp;
import com.example.pojo.LoginInfo;
import com.example.pojo.Result;
import com.example.service.EmpService;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@RequestMapping("/login")
@RestController
public class LoginController {
  

  @Autowired
  private EmpService empService;
  @PostMapping
  public Result login(@RequestBody Emp emp){

    log.info("登入：{}",emp);
    LoginInfo loginInfo =  empService.login(emp);
    if(loginInfo == null){
      //throw new BusinessException("账号或密码错误");
      return Result.error("账号或密码错误");
    }
    return  Result.success(loginInfo);
  }
}
