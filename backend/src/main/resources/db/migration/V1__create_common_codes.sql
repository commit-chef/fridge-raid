-- 공통 코드: 화면에 보여 주는 선택지 목록 (단위, 재료 분류 등)
-- 코드 안에서 분기에 쓰는 값(보관 위치 등)은 enum으로 관리하고 여기에 넣지 않는다.

CREATE TABLE code_groups (
                           group_code   VARCHAR(50)  PRIMARY KEY,           -- 예: UNIT
                           name         VARCHAR(100) NOT NULL,              -- 예: 단위
                           description  VARCHAR(255),
                           created_at   TIMESTAMP    NOT NULL,
                           updated_at   TIMESTAMP    NOT NULL
);

CREATE TABLE codes (
                     id           BIGSERIAL    PRIMARY KEY,
                     group_code   VARCHAR(50)  NOT NULL REFERENCES code_groups (group_code),
                     code         VARCHAR(50)  NOT NULL,              -- 예: EA
                     name         VARCHAR(100) NOT NULL,              -- 예: 개
                     sort_order   INT          NOT NULL DEFAULT 0,
                     is_active    BOOLEAN      NOT NULL DEFAULT TRUE, -- 지우지 않고 숨길 때 false
                     created_at   TIMESTAMP    NOT NULL,
                     updated_at   TIMESTAMP    NOT NULL,
                     CONSTRAINT uk_codes_group_code UNIQUE (group_code, code)
);

-- 초기 데이터
INSERT INTO code_groups (group_code, name, description, created_at, updated_at) VALUES
                                                                                  ('UNIT',                '단위',      '재료 수량 단위',   now(), now()),
                                                                                  ('INGREDIENT_CATEGORY', '재료 분류', '재료 종류 구분',   now(), now());

INSERT INTO codes (group_code, code, name, sort_order, created_at, updated_at) VALUES
                                                                                 ('UNIT', 'EA',     '개', 1, now(), now()),
                                                                                 ('UNIT', 'G',      'g',  2, now(), now()),
                                                                                 ('UNIT', 'ML',     'ml', 3, now(), now()),
                                                                                 ('UNIT', 'PACK',   '팩', 4, now(), now()),
                                                                                 ('UNIT', 'BUNCH',  '단', 5, now(), now()),
                                                                                 ('UNIT', 'BLOCK',  '모', 6, now(), now()),
                                                                                 ('UNIT', 'BOTTLE', '병', 7, now(), now()),
                                                                                 ('UNIT', 'CAN',    '캔', 8, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'VEGETABLE', '채소',       1, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'MEAT',      '육류',       2, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'SEAFOOD',   '해산물',     3, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'DAIRY_EGG', '유제품·달걀', 4, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'GRAIN',     '곡류·면',    5, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'SAUCE',     '양념·소스',  6, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'PROCESSED', '가공식품',   7, now(), now()),
                                                                                 ('INGREDIENT_CATEGORY', 'ETC',       '기타',       8, now(), now());
