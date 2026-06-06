package com.pms.order.infra.observability;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * W3 실습 측정 전용 — {@link ConsumedEvent} append/조회 리포지토리.
 * 집계/검증은 외부 스크립트(verify-w3.sh)가 SQL로 수행하므로 여기서는 기본 CRUD만 둔다.
 */
public interface ConsumedEventRepository extends JpaRepository<ConsumedEvent, Long> {
}
