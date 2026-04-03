package com.example.web.controller;

import com.example.web.entity.AppUser;
import com.example.web.mapper.AppUserMapper;
import com.example.web.service.impl.RedisService;
import com.example.web.tools.RedisConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class RedisController {
    @Autowired
    private RedisConfig redisConfig;
    @Autowired
    private AppUserMapper  appUserMapper;
    @PostConstruct
    public void test(){
        List<AppUser> list = appUserMapper.selectList(null);
    }

}
