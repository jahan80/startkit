package com.jahan.starterkit;

import com.jahan.starterkit.shared.dto.ApiResponse;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.time.LocalDateTime;

@SpringBootApplication
public class StarterkitApplication {

	public static void main(String[] args) {
		SpringApplication.run(StarterkitApplication.class, args);
ApiResponse <String> response = new ApiResponse<>(true,"op","hello",LocalDateTime.now());
System.out.println(response.isSuccess());
System.out.println(response.getMessage());
System.out.println(response.getData());
System.out.println(response.getTimestamp());

	}

}
