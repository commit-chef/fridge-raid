package com.fridgeraid.backend.global.response;

import java.util.List;
import java.util.function.Function;

/**
 * 파일명 : CursorResponse.java
 * 설명   : 목록 API 공통 응답 { items, nextCursor }
 *          - 다음 페이지가 없으면 nextCursor는 null
 *          - 페이지 번호 대신 커서(마지막 항목의 id 등)를 쓰는 이유: 목록 중간에 항목이 추가·삭제돼도 중복·누락이 없다.
 *          사용 예) size+1개를 조회한 뒤
 *            CursorResponse.of(rows, size, row -> String.valueOf(row.id()))
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
public record CursorResponse<T>(List<T> items, String nextCursor) {

    /**
     * @param fetched  size+1개까지 조회한 결과 (하나 더 있으면 다음 페이지가 있다는 뜻)
     * @param size     한 페이지 크기
     * @param cursorOf 항목에서 커서 값을 꺼내는 함수
     */
    public static <T> CursorResponse<T> of(List<T> fetched, int size, Function<T, String> cursorOf) {
        if (fetched.size() <= size) {
            return new CursorResponse<>(fetched, null);
        }
        List<T> page = fetched.subList(0, size);
        return new CursorResponse<>(page, cursorOf.apply(page.get(size - 1)));
    }
}
