package com.fridgeraid.backend.global.logging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * 파일명 : TraceIdFilterTest.java
 * 설명   : TraceIdFilter가 traceId를 발급하고 안전한 값만 이어 쓰는지 검증
 * 작성자 : 김승주
 * 작성일 : 2026-12-03
 */
class TraceIdFilterTest {

	private final TraceIdFilter filter = new TraceIdFilter();

	@Test
	@DisplayName("헤더가 없으면 새 traceId를 발급해 응답 헤더에 넣는다")
	void 새_traceId_발급() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();

		filter.doFilter(request, response, new MockFilterChain());

		assertThat(response.getHeader(TraceIdFilter.TRACE_ID_HEADER)).hasSize(16);
	}

	@Test
	@DisplayName("안전한 형식의 traceId가 들어오면 그대로 사용한다")
	void 들어온_traceId_사용() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader(TraceIdFilter.TRACE_ID_HEADER, "abc-123");
		MockHttpServletResponse response = new MockHttpServletResponse();

		filter.doFilter(request, response, new MockFilterChain());

		assertThat(response.getHeader(TraceIdFilter.TRACE_ID_HEADER)).isEqualTo("abc-123");
	}

	@Test
	@DisplayName("위험한 문자가 들어오면 무시하고 새로 발급한다")
	void 위험한_traceId_무시() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader(TraceIdFilter.TRACE_ID_HEADER, "bad\nvalue");
		MockHttpServletResponse response = new MockHttpServletResponse();

		filter.doFilter(request, response, new MockFilterChain());

		assertThat(response.getHeader(TraceIdFilter.TRACE_ID_HEADER)).hasSize(16);
	}
}
