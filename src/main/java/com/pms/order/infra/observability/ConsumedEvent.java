package com.pms.order.infra.observability;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * W3 실습 측정 전용 — 컨슈머에 도착한 이벤트 1건(= 1 delivery)의 관찰 기록.
 *
 * <p>방어(멱등성/Outbox/중복제거) 로직이 아니다. 재전달(중복)까지 그대로 append 하므로
 * {@code event_id}에 UNIQUE 제약이 없다. 자세한 측정 모델은 {@code V2__consumed_events.sql} 참고.
 */
@Entity
@Table(name = "consumed_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConsumedEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 30)
    private String eventType;

    @Column(name = "order_id")
    private Long orderId;

    @Column(nullable = false)
    private boolean redelivered;

    @Column(name = "delivery_tag")
    private Long deliveryTag;

    @Column(name = "event_timestamp")
    private LocalDateTime eventTimestamp;

    @Column(name = "received_at", nullable = false)
    private LocalDateTime receivedAt;

    @Builder
    private ConsumedEvent(String eventId, String eventType, Long orderId,
                          boolean redelivered, Long deliveryTag,
                          LocalDateTime eventTimestamp, LocalDateTime receivedAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.orderId = orderId;
        this.redelivered = redelivered;
        this.deliveryTag = deliveryTag;
        this.eventTimestamp = eventTimestamp;
        this.receivedAt = receivedAt;
    }
}
