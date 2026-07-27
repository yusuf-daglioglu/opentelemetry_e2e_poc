package com.example.app1;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class LoopSender {

    private final RestTemplate rest = new RestTemplate();

    /*
    @Scheduled(fixedRate = 6000)
    public void sendHttpSuccess() {

        String body = "app1_success_loop__request_body" + CommonUtils.customCurrentTime();
        rest.postForObject("http://localhost:8081/http_path_of_app_2", body, String.class);
    }
    */
}