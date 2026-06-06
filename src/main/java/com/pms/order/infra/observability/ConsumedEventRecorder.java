package com.pms.order.infra.observability;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * W3 실습 측정 전용 — 컨슈머에 도착한 이벤트를 {@code consumed_events}에 관찰 기록한다.
 *
 * <p>설계 원칙:
 * <ul>
 *   <li><b>관찰만</b> — 멱등 체크/중복 제거/처리 분기 없음. 방어가 아니다.</li>
 *   <li><b>독립 트랜잭션</b>({@code REQUIRES_NEW}) — 컨슈머가 이후 실패해 DLQ로 가더라도
 *       "도착했다"는 사실은 남긴다(유실과 컨슈머 실패를 구분하기 위함).</li>
 *   <li><b>실패 무관</b> — 기록 실패가 컨슈머 success/failure 의미를 바꾸지 않도록
 *       호출부에서 예외를 삼킨다({@link #recordQuietly}).</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConsumedEventRecorder {

    private final ConsumedEventRepository repository;

    /** 기록 실패를 삼켜 컨슈머 처리 흐름에 영향을 주지 않는다. */
    public void recordQuietly(String eventId, String eventType, Long orderId,
                              boolean redelivered, Long deliveryTag, LocalDateTime eventTimestamp) {
        try {
            record(eventId, eventType, orderId, redelivered, deliveryTag, eventTimestamp);
        } catch (RuntimeException e) {
            log.warn("[W3] consumed_events 기록 실패(무시): eventId={} reason={}", eventId, e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String eventId, String eventType, Long orderId,
                       boolean redelivered, Long deliveryTag, LocalDateTime eventTimestamp) {
        repository.save(ConsumedEvent.builder()
                .eventId(eventId)
                .eventType(eventType)
                .orderId(orderId)
                .redelivered(redelivered)
                .deliveryTag(deliveryTag)
                .eventTimestamp(eventTimestamp)
                .receivedAt(LocalDateTime.now())
                .build());
    }
}
