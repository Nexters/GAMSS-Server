-- 백오피스 매출(#248). 상품 정가(원, 부가세 포함 소비자가)와 결제 당시 정가 기준 판매액.

-- 판매 중인 상품(V45)과 꺼 둔 옛 상품(V44)은 토큰 양이 같으면 정가도 같다.
ALTER TABLE token_product ADD COLUMN list_price_krw BIGINT NULL;
UPDATE token_product SET list_price_krw = CASE token_amount
    WHEN 300000 THEN 990
    WHEN 500000 THEN 1500
    WHEN 1000000 THEN 2500
END;
ALTER TABLE token_product MODIFY COLUMN list_price_krw BIGINT NOT NULL;
ALTER TABLE token_product ADD CONSTRAINT ck_token_product_price CHECK (list_price_krw > 0);

-- 정가 x 수량. 지급량(granted_tokens)처럼 결제 당시 값을 남겨, 정가가 나중에 바뀌어도 지난 매출이 흔들리지 않게 한다.
-- 스토어가 실제로 받은 금액이 아니다(현지 통화, 할인, 수수료 미반영). 정산액은 스토어 보고서가 기준이다.
ALTER TABLE payment ADD COLUMN list_amount_krw BIGINT NULL;
UPDATE payment p JOIN token_product t ON t.product_id = p.product_id SET p.list_amount_krw = t.list_price_krw * p.quantity;
ALTER TABLE payment MODIFY COLUMN list_amount_krw BIGINT NOT NULL;
