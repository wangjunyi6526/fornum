package com.bite.forum.controller;

import com.bite.forum.common.AppResult;
import com.bite.forum.exception.ApplicationException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

@Api(tags = "测试类的相关接口")
@RestController
@RequestMapping("/test")
public class TestController {

    @ApiOperation("测试接口1，显示你好，SpringBoot...")
    @PostMapping("/hello")
    public String hello() {
        return "hello, SpringBoot...";
    }

    @ApiOperation("测试接口4，按传入的姓名显示你好信息")
    @PostMapping("/helloByName")
    public AppResult helloByName(@ApiParam(value = "姓名") @RequestParam("name") String name) {
        return AppResult.success("hello : " + name);
    }

    @ApiOperation("测试接口2，显示抛出的异常信息")
    @GetMapping("/exception")
    public AppResult testException() throws Exception {
        throw new Exception("这是一个Exception...");
    }

    @ApiOperation("测试接口3，显示抛出的自定义异常信息")
    @GetMapping("/appException")
    public AppResult appException() throws Exception {
        throw new ApplicationException("这是一个appException...");
    }
}
