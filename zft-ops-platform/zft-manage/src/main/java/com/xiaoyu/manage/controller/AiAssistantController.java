package com.xiaoyu.manage.controller;

import com.xiaoyu.manage.domain.dto.AiChatRequest;
import com.xiaoyu.manage.service.ai.BillAiAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/manage/ai/assistant")
@RequiredArgsConstructor
public class AiAssistantController {

    private final BillAiAnalysisService billAiAnalysisService;

    @PostMapping(value = "/bill/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public StreamingResponseBody streamBillAnalysis(@RequestBody(required = false) AiChatRequest request) {
        return outputStream -> billAiAnalysisService.streamBillAnalysis(request, outputStream);
    }
}
