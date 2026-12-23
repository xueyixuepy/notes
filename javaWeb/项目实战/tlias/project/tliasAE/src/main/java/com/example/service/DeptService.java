package com.example.service;

import java.util.List;

import com.example.pojo.Dept;

public interface DeptService {
  public List<Dept> findAll();
  public void deleteById(Integer id);
  public void add(Dept dept);
  public Dept getById(Integer id);
  public void updateById(Dept dept);
}
