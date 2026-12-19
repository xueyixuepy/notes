package com.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//封装登入返回信息

@NoArgsConstructor
@AllArgsConstructor
@Data
public class LoginInfo {
  private Integer id;
  private String username;
  private String name;
  private String token;
}
