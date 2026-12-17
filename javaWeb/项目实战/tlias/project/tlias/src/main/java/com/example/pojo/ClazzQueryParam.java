package com.example.pojo;

import java.time.LocalDate;


import lombok.Data;

@Data
public class ClazzQueryParam {
  private String name;
  private LocalDate begin;
  private LocalDate end;
  private Integer page;
  private Integer pageSize;
}
