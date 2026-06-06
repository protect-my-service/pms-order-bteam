-- ─────────────────────────────────────────────────────────────────────
-- W3 실습 측정 전용 싱크 (observation-only) — 방어 로직이 아니다.
-- ─────────────────────────────────────────────────────────────────────
-- 컨슈머에 "도착한" 이벤트를 그대로(중복 포함) 기록한다.
-- 이 테이블 하나로 W3의 4개 정밀 지표를 계산한다:
--   - 유실:   producer가 발행해야 한 수(k6/DB) - distinct(event_id) - 큐 잔량
--   - 중복:   count(*) - count(distinct event_id)  또는  count(redelivered = true)
--   - 순서:   order_id별 received_at 순서가 created<paid<cancelled 기대순서를 위반한 비율
--   - E2E:    received_at - event_timestamp (producer 발생 시각) 분포의 p99
--
-- 주의: event_id에 UNIQUE 제약을 걸지 않는다 — 재전달(중복)을 "관찰"해야 하므로
--       모든 delivery를 append한다. 멱등 처리/중복 제거는 하지 않는다(기록만).
-- ─────────────────────────────────────────────────────────────────────

CREATE TABLE consumed_events (
    id              BIGSERIAL PRIMARY KEY,
    event_id        VARCHAR(64) NOT NULL,
    event_type      VARCHAR(30) NOT NULL,
    order_id        BIGINT,
    redelivered     BOOLEAN NOT NULL DEFAULT FALSE,
    delivery_tag    BIGINT,
    event_timestamp TIMESTAMP,                       -- producer 측 발생 시각(payload.timestamp)
    received_at     TIMESTAMP NOT NULL DEFAULT NOW() -- consumer 도착(기록) 시각
);

CREATE INDEX idx_consumed_events_event_id    ON consumed_events(event_id);
CREATE INDEX idx_consumed_events_order_type  ON consumed_events(order_id, event_type);
CREATE INDEX idx_consumed_events_received_at ON consumed_events(received_at);
