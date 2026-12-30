package com.example.filter;

import java.io.IOException;

import org.springframework.boot.web.server.servlet.context.ServletComponentScan;

import com.example.utils.CurrentHolder;
import com.example.utils.JwtUtils;

import io.jsonwebtoken.Claims;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
//@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter{
  

  @Override
  public void doFilter (ServletRequest servletRequest, ServletResponse servletResponse,FilterChain filterChain) throws IOException, ServletException{
    HttpServletRequest request = (HttpServletRequest)servletRequest;
    HttpServletResponse response = (HttpServletResponse)servletResponse;

    //获取请求路径
    String requestURI = request.getRequestURI();

    //如果访问的是登录,则直接放行
    if(requestURI.contains("/login")){
      log.info("登录");
      filterChain.doFilter(request,response);
      return;
    }
    //获取令牌
    String token = request.getHeader("token");
    //令牌为空或非法则响应401错误
    //这个错误应当在响应头中设置，所以直接使用response的setStatus方法就好
    if(token == null||token.isEmpty()){
      log.info("令牌为空");
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      return;
    }
    //log.info("看看uri与token。uri: {}, token: {}", requestURI, token);

    //解析令牌
    //令牌解析失败会抛出错误，捕获它就知道了是不是解析错误了
    //所以只要解析就好了，令牌信息暂时不重要
    try{
      log.info("令牌正确");
      Claims claims =  JwtUtils.parseJWT(token);
      Object id_object = claims.get("id");
      Integer empId = Integer.parseInt(id_object.toString());
      CurrentHolder.setCurrentId(empId);
      log.info("当前输入的员工id为:{}",empId);

    }catch(Exception e){
      log.info("令牌非法");
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      return ;
    }
    //解析正确后，放行response和request
    filterChain.doFilter(request, response);


    //放行之后,删掉ThreadLocal的内容
    CurrentHolder.remove();
  }

}
