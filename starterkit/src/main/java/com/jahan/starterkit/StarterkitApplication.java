package com.jahan.starterkit;

import com.jahan.starterkit.shared.dto.ApiResponse;
import com.jahan.starterkit.shared.exception.BusinessException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.time.LocalDateTime;

@SpringBootApplication
public class StarterkitApplication {
    public static void main(String[] args) {
        SpringApplication.run(StarterkitApplication.class, args);

//test 	ApiResponse
//        ApiResponse<String> response = new ApiResponse<>(true, "op", "hello", LocalDateTime.now());
//        System.out.println(response.isSuccess());

//test BusinessException
//        throw new BusinessException("Business Error");

    }

}
