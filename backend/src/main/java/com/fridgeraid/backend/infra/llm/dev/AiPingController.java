package com.fridgeraid.backend.infra.llm.dev;

import com.fridgeraid.backend.global.security.CurrentUser;
import com.fridgeraid.backend.infra.llm.LlmService;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 파일명 : AiPingController.java
 * 설명   : Gemini 연결과 AI 호출 제한 확인용 임시 API (local 프로필에서만 켜짐)
 *          예) GET /api/dev/ai-ping?q=계란
 *          - local에서는 @CurrentUser에 임시 사용자 id가 들어온다.
 *          - 기능 개발이 시작되면 지워도 된다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Profile("local")
@RestController
@RequiredArgsConstructor
public class AiPingController {

    private final LlmService llmService;

    @GetMapping("/api/dev/ai-ping")
    public AiPingResponse ping(@CurrentUser UUID userId, @RequestParam String q) {
        String prompt = """
			너는 요리 도우미다. 재료 "%s"로 만들 수 있는 한국 가정식 메뉴 하나를 추천해라.
			반드시 다음 JSON 형식으로만 답한다: {"menu": "메뉴 이름", "reason": "한 문장 이유"}
			""".formatted(q);
        return llmService.generate(userId, prompt, AiPingResponse.class);
    }

    /** AI 답 모양. 둘 중 하나라도 비어 있으면 검증 실패로 보고 1번 다시 요청한다. */
    public record AiPingResponse(@NotBlank String menu, @NotBlank String reason) {
    }
}
