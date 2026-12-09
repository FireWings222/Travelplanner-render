package com.example.travelplanner.repository;

import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.function.UnaryOperator;

/** 등록 자료를 JSON으로 보관하며 파일 교체가 끝난 뒤에만 저장 성공을 반환합니다. */
final class JsonStore {
    record Row(UUID id, String destination, String payload, Instant updatedAt) {}
    private final Path file;
    private final ObjectMapper json;

    JsonStore(Path file, ObjectMapper json) { this.file = file; this.json = json; }

    synchronized List<Row> read() {
        try {
            if (!Files.exists(file)) return new ArrayList<>();
            return new ArrayList<>(Arrays.asList(json.readValue(Files.readString(file), Row[].class)));
        } catch (IOException | RuntimeException error) {
            throw new IllegalStateException("JSON 저장 파일을 읽을 수 없습니다. 원본 파일을 확인하세요.", error);
        }
    }

    synchronized void update(UnaryOperator<List<Row>> change) {
        List<Row> rows = change.apply(read());
        Path temporary = null;
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "travel-", ".tmp");
            Files.writeString(temporary, json.writeValueAsString(rows));
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException error) {
            throw new IllegalStateException("JSON 저장 파일을 기록할 수 없습니다.", error);
        } finally {
            if (temporary != null) try { Files.deleteIfExists(temporary); } catch (IOException ignored) { }
        }
    }
}
