package com.xiaoyu.manage.domain.dto;

import lombok.Data;

@Data
public class AiChatRequest {
    private String question;
    private Boolean enableThinking;
    private String model;
}
