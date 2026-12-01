-- 백오피스 결제 내역과 판매 통계(#248).

-- 판매 통계는 PRODUCTION 결제를 기간으로 읽는다.
CREATE INDEX idx_payment_environment_purchased ON payment (environment, purchased_at);

-- 결제 목록의 기본 정렬(최신순)과 기간 필터.
CREATE INDEX idx_payment_purchased ON payment (purchased_at);

-- 고객 문의에서 받은 ID 로 한 건을 찾는다. 유니크 인덱스는 platform 이 앞이라 거래 ID 만으로는 쓰지 못한다.
CREATE INDEX idx_payment_store_transaction_key ON payment (store_transaction_key);
CREATE INDEX idx_payment_store_order_id ON payment (store_order_id);
