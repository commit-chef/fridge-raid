package com.fridgeraid.backend.infra.llm.dev;

import com.fridgeraid.backend.infra.llm.LlmService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 파일명 : AiPingController.java
 * 설명   : Gemini 연결 확인용 임시 API (local 프로필에서만 켜짐)
 *          예) GET /api/dev/ai-ping?q=계란
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Profile("local")
@RestController
@RequiredArgsConstructor
public class AiPingController {

    private final LlmService llmService;

    @GetMapping("/api/dev/ai-ping")
    public AiPingResponse ping(@RequestParam String q) {
        String prompt = """
			너는 요리 도우미다. 재료 "%s"로 만들 수 있는 한국 가정식 메뉴 하나를 추천해라.
			반드시 다음 JSON 형식으로만 답한다: {"menu": "메뉴 이름", "reason": "한 문장 이유"}
			""".formatted(q);
        return llmService.generate(prompt, AiPingResponse.class);
    }

    public record AiPingResponse(@NotBlank String menu, @NotBlank String reason) {
    }
}
