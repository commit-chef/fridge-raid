package com.fridgeraid.backend.global.logging;

import com.fridgeraid.backend.global.error.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 파일명 : TraceIdFilter.java
 * 설명   : 요청마다 traceId(송장번호)를 발급해 MDC와 X-Trace-Id 응답 헤더에 넣는 필터
 *          - MDC에 넣으면 같은 요청 안의 모든 로그에 [traceId]가 자동으로 찍힌다.
 *          - ErrorResponse도 MDC에서 꺼내 에러 응답의 traceId에 넣는다.
 *          - 요청 헤더에 X-Trace-Id가 있고 형식이 안전하면 그 값을 그대로 쓴다. (프론트에서 이어 추적할 때)
 *          - 가장 먼저 실행되도록 순서를 최우선으로 둔다. (Security의 401/403 응답에도 traceId가 들어가게)
 * 작성자 : 김승주
 * 작성일 : 2026-12-03
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

	public static final String TRACE_ID_HEADER = "X-Trace-Id";

	/** 영문, 숫자, 하이픈 1~64자만 허용 (줄바꿈 등으로 로그를 조작하는 공격 방지) */
	private static final Pattern SAFE_TRACE_ID = Pattern.compile("^[A-Za-z0-9-]{1,64}$");

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
		throws ServletException, IOException {
		String traceId = resolveTraceId(request.getHeader(TRACE_ID_HEADER));
		MDC.put(ErrorResponse.TRACE_ID_KEY, traceId);
		response.setHeader(TRACE_ID_HEADER, traceId);
		try {
			chain.doFilter(request, response);
		} finally {
			// 스레드는 재사용되므로 꼭 지운다. 안 지우면 다음 요청 로그에 이전 traceId가 섞인다.
			MDC.remove(ErrorResponse.TRACE_ID_KEY);
		}
	}

	private String resolveTraceId(String incoming) {
		if (incoming != null && SAFE_TRACE_ID.matcher(incoming).matches()) {
			return incoming;
		}
		return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
	}
}
