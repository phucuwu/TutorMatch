package com.example.tutormatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class TutorMatchApplication {
    @org.springframework.context.annotation.Bean
    java.time.Clock classroomClock() { return java.time.Clock.system(java.time.ZoneId.of("Asia/Ho_Chi_Minh")); }

    public static void main(String[] args) {
        SpringApplication.run(TutorMatchApplication.class, args);
    }
}
