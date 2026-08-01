package com.jahan.starterkit.modules.email.dto;

import lombok.Data;

@Data
public class EmailRequest {
    private String to;
    private String subject;
    private String body;
    private String templateName;  // برای قالب‌های Thymeleaf
}