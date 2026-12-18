package com.changchun.device_api;
// 导入 GET 映射注解
import org.springframework.web.bind.annotation.GetMapping;
// 导入控制器注解
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    // 映射 GET /hello
    @GetMapping("/hello")
    public String hello() {
        // 返回字符串，会直接写进响应体
        return "Hello, 长春后端!";
    }
}
