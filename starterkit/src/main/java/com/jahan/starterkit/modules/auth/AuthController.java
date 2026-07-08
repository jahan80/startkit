package com.jahan.starterkit.modules.auth;

import com.jahan.starterkit.shared.exception.BusinessException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class AuthController {

    @GetMapping("/hello")
    public String auth() {
       throw new BusinessException("BusinessException");
    }
}