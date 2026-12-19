package com.example;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@SpringBootTest
public class JwtTest {
  @Test
  public void testGenerateJwt(){
    Map<String,Object> dataMap = new HashMap<>();
    dataMap.put("id",1);
    dataMap.put("username","张三");
    String jwt = Jwts.builder().signWith(SignatureAlgorithm.HS256, "this is a secret key")//设置加密方式与加密密钥
    .addClaims(dataMap)//添加自定义信息
    .setExpiration(new Date(System.currentTimeMillis()+3600*1000)) //设置过期时间
    .compact();//生成令牌

    System.out.println("生成令牌:"+jwt);
  }
  @Test
  public void testParseJwt(){
    String token = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiLlvKDkuIkiLCJleHAiOjE3OTc2OTU4MTh9.jhXkC-8wUiYD7wKs4l46WvNFZE-645jzGgwe3mLlIws";
    Claims claims = Jwts.parser()
    .setSigningKey("this is a secret key")
    .parseClaimsJws(token)
    .getBody();
    System.out.println("解析令牌:"+claims);
  }

}
