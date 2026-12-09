package com.example.travelplanner.repository;
import com.example.travelplanner.entity.RegisteredTour;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.*;
/** 추가 등록 상품은 JSON으로 저장하며 기본 상품은 기존 카탈로그 JSON에서 읽습니다. */
@Repository
public class TourRepository {
    private final JsonStore store;
    public TourRepository(@Value("${travelplanner.storage.directory:data/json}") String directory, ObjectMapper json) {
        store = new JsonStore(Path.of(directory, "registered-tours.json"), json);
    }
    public RegisteredTour save(RegisteredTour tour) {
        store.update(rows -> {
            rows.removeIf(row -> row.id().equals(tour.id()));
            rows.add(new JsonStore.Row(tour.id(), tour.destination(), tour.payload(), tour.checkedAt()));
            return rows;
        });
        return tour;
    }
    public Optional<RegisteredTour> findById(UUID id) {
        return store.read().stream().filter(row -> row.id().equals(id)).map(this::from).findFirst();
    }
    public List<RegisteredTour> findByDestinationOrderByCheckedAtDesc(String destination) {
        return store.read().stream().filter(row -> row.destination().equals(destination))
                .sorted(Comparator.comparing(JsonStore.Row::updatedAt).reversed()).map(this::from).toList();
    }
    private RegisteredTour from(JsonStore.Row row) {
        return new RegisteredTour(row.id(), row.destination(), row.payload(), row.updatedAt());
    }
}
