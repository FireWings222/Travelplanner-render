package com.example.travelplanner.repository;

import com.example.travelplanner.entity.SavedPlan;
import com.example.travelplanner.entity.RegisteredTour;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.*;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JsonRepositoryTest {
    @TempDir Path directory;
    private final ObjectMapper json = new ObjectMapper();

    @Test void plansSurviveRepositoryReloadAndSupportUpdateAndDelete() {
        var first = new PlanRepository(directory.toString(), json);
        var plan = new SavedPlan(UUID.randomUUID());
        plan.update("jeju", "{\"name\":\"제주 여행\"}");
        first.save(plan);
        var reloaded = new PlanRepository(directory.toString(), json);
        assertEquals(plan.payload(), reloaded.findById(plan.id()).orElseThrow().payload());
        plan.update("busan", "{\"name\":\"부산 여행\"}");
        reloaded.save(plan);
        assertEquals(1, first.findAllByOrderByUpdatedAtDesc().size());
        assertEquals("busan", first.findById(plan.id()).orElseThrow().destination());
        first.delete(plan);
        assertTrue(reloaded.findById(plan.id()).isEmpty());
    }

    @Test void toursFilterDestinationAndKeepMostRecentFirst() {
        var first = new TourRepository(directory.toString(), json);
        var old = new RegisteredTour(UUID.randomUUID(), "jeju", "{}", Instant.parse("2026-01-01T00:00:00Z"));
        var recent = new RegisteredTour(UUID.randomUUID(), "jeju", "{}", Instant.parse("2026-12-01T00:00:00Z"));
        first.save(old); first.save(recent);
        first.save(new RegisteredTour(UUID.randomUUID(), "busan", "{}", Instant.now()));
        var reloaded = new TourRepository(directory.toString(), json);
        assertEquals(recent, reloaded.findByDestinationOrderByCheckedAtDesc("jeju").get(0));
        assertEquals(old, reloaded.findById(old.id()).orElseThrow());
        assertTrue(reloaded.findByDestinationOrderByCheckedAtDesc("seoul").isEmpty());
    }

    @Test void malformedJsonIsNeverSilentlyOverwritten() throws Exception {
        Path file = directory.resolve("registered-tours.json");
        Files.writeString(file, "broken-json");
        var repository = new TourRepository(directory.toString(), json);
        assertThrows(IllegalStateException.class, () -> repository.save(
                new RegisteredTour(UUID.randomUUID(), "jeju", "{}", Instant.now())));
        assertEquals("broken-json", Files.readString(file));
    }
}
