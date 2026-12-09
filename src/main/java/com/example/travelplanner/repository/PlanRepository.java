package com.example.travelplanner.repository;
import com.example.travelplanner.entity.SavedPlan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.*;
/** 기존 일정 API의 JSON 저장소입니다. 화면에서 저장한 일정은 브라우저에 보관합니다. */
@Repository
public class PlanRepository {
    private final JsonStore store;
    public PlanRepository(@Value("${travelplanner.storage.directory:data/json}") String directory, ObjectMapper json) {
        store = new JsonStore(Path.of(directory, "travel-plans.json"), json);
    }
    public SavedPlan save(SavedPlan plan) {
        store.update(rows -> {
            rows.removeIf(row -> row.id().equals(plan.id()));
            rows.add(new JsonStore.Row(plan.id(), plan.destination(), plan.payload(), plan.updatedAt()));
            return rows;
        });
        return plan;
    }
    public Optional<SavedPlan> findById(UUID id) {
        return store.read().stream().filter(row -> row.id().equals(id)).map(this::from).findFirst();
    }
    public List<SavedPlan> findAllByOrderByUpdatedAtDesc() {
        return store.read().stream().sorted(Comparator.comparing(JsonStore.Row::updatedAt).reversed()).map(this::from).toList();
    }
    public void delete(SavedPlan plan) {
        store.update(rows -> { rows.removeIf(row -> row.id().equals(plan.id())); return rows; });
    }
    private SavedPlan from(JsonStore.Row row) {
        return new SavedPlan(row.id(), row.destination(), row.payload(), row.updatedAt());
    }
}
