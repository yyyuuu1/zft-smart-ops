package com.xiaoyu.controller;

import com.xiaoyu.domain.dto.AiChatRequest;
import com.xiaoyu.service.ai.HotProductAiAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/ai/assistant")
@RequiredArgsConstructor
public class AiAssistantController {

    private final HotProductAiAnalysisService hotProductAiAnalysisService;

    @PostMapping(value = "/hot-products/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public StreamingResponseBody streamHotProducts(@RequestBody(required = false) AiChatRequest request) {
        return outputStream -> hotProductAiAnalysisService.streamHotProductAnalysis(request, outputStream);
    }
}
