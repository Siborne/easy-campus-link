package org.bytefly.test;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/hello")
    public String hello(){
        String str = new String("Hello World!");
        return str;
    }

    @GetMapping("info")
    public String info(){
        return "加密数据信息";
    }

    @GetMapping("info2")
    public String info2(){
        return "公开数据信息";
    }

}
