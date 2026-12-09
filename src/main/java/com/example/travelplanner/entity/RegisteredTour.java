package com.example.travelplanner.entity;
import java.time.Instant;
import java.util.UUID;
/** JSON 파일에 등록하는 투어 상품입니다. */
public record RegisteredTour(UUID id, String destination, String payload, Instant checkedAt) {}
