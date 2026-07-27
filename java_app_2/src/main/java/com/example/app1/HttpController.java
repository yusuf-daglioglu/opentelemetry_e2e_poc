package com.example.app2;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HttpController {

    @PostMapping("/http_path_of_app_2")
    public String http_path_of_app_2(@RequestBody String requestBody) {

        System.out.println("received requestBody: " + requestBody);
        return "response of http_path_of_app_2";
    }
}