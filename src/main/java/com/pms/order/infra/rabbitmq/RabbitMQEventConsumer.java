package com.pms.order.infra.rabbitmq;

import com.pms.order.event.OrderCancelledEvent;
import com.pms.order.event.OrderCreatedEvent;
import com.pms.order.event.OrderPaidEvent;
import com.pms.order.global.config.RabbitMQConfig;
import com.pms.order.infra.observability.ConsumedEventRecorder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventConsumer {

    private final ConsumerSimulator simulator;
    private final ConsumerMetrics metrics;
    // W3 실습 측정 전용(관찰만, 방어 아님). 도착한 모든 delivery를 consumed_events에 기록한다.
    private final ConsumedEventRecorder consumedEventRecorder;

    @RabbitListener(queues = RabbitMQConfig.ORDER_CREATED_QUEUE)
    public void consumeOrderCreated(OrderCreatedEvent event,
                                    @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered,
                                    @Header(name = AmqpHeaders.DELIVERY_TAG, required = false) Long deliveryTag) {
        long startedAt = System.nanoTime();
        // 처리 시도 전에 "도착" 사실부터 기록 — 이후 실패해 DLQ로 가더라도 유실과 구분된다.
        consumedEventRecorder.recordQuietly(event.getEventId(), event.getEventType(),
                event.getData().getOrderId(), Boolean.TRUE.equals(redelivered), deliveryTag, event.getTimestamp());
        try {
            simulator.simulate(ConsumerSimulator.EventType.ORDER_CREATED);
            metrics.recordSuccess(ConsumerSimulator.EventType.ORDER_CREATED, System.nanoTime() - startedAt);
            log.info("Consumed OrderCreatedEvent: eventId={} orderId={}", event.getEventId(), event.getData().getOrderId());
        } catch (RuntimeException e) {
            metrics.recordFailure(ConsumerSimulator.EventType.ORDER_CREATED, System.nanoTime() - startedAt);
            log.warn("Failed to consume OrderCreatedEvent: eventId={} reason={}", event.getEventId(), e.getMessage());
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_PAID_QUEUE)
    public void consumeOrderPaid(OrderPaidEvent event,
                                 @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered,
                                 @Header(name = AmqpHeaders.DELIVERY_TAG, required = false) Long deliveryTag) {
        long startedAt = System.nanoTime();
        consumedEventRecorder.recordQuietly(event.getEventId(), event.getEventType(),
                event.getData().getOrderId(), Boolean.TRUE.equals(redelivered), deliveryTag, event.getTimestamp());
        try {
            simulator.simulate(ConsumerSimulator.EventType.ORDER_PAID);
            metrics.recordSuccess(ConsumerSimulator.EventType.ORDER_PAID, System.nanoTime() - startedAt);
            log.info("Consumed OrderPaidEvent: eventId={} orderId={}", event.getEventId(), event.getData().getOrderId());
        } catch (RuntimeException e) {
            metrics.recordFailure(ConsumerSimulator.EventType.ORDER_PAID, System.nanoTime() - startedAt);
            log.warn("Failed to consume OrderPaidEvent: eventId={} reason={}", event.getEventId(), e.getMessage());
            throw e;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_CANCELLED_QUEUE)
    public void consumeOrderCancelled(OrderCancelledEvent event,
                                      @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean redelivered,
                                      @Header(name = AmqpHeaders.DELIVERY_TAG, required = false) Long deliveryTag) {
        long startedAt = System.nanoTime();
        consumedEventRecorder.recordQuietly(event.getEventId(), event.getEventType(),
                event.getData().getOrderId(), Boolean.TRUE.equals(redelivered), deliveryTag, event.getTimestamp());
        try {
            simulator.simulate(ConsumerSimulator.EventType.ORDER_CANCELLED);
            metrics.recordSuccess(ConsumerSimulator.EventType.ORDER_CANCELLED, System.nanoTime() - startedAt);
            log.info("Consumed OrderCancelledEvent: eventId={} orderId={}", event.getEventId(), event.getData().getOrderId());
        } catch (RuntimeException e) {
            metrics.recordFailure(ConsumerSimulator.EventType.ORDER_CANCELLED, System.nanoTime() - startedAt);
            log.warn("Failed to consume OrderCancelledEvent: eventId={} reason={}", event.getEventId(), e.getMessage());
            throw e;
        }
    }
}
