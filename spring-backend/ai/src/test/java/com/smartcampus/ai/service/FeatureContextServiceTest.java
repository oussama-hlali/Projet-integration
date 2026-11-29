package com.smartcampus.ai.service;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FeatureContextServiceTest {

    @Test
    void buildsMenuAndUpcomingEventContextFromTheGateway() {
        var factory = JsonNodeFactory.instance;
        var menu = factory.objectNode()
                .put("id", "m1")
                .put("building", "Central")
                .put("meal", "Lunch")
                .put("openingHours", "11:30-14:00");
        ArrayNode items = factory.arrayNode().add(factory.objectNode()
                .put("name", "Pasta")
                .put("price", 3.5)
                .put("dietaryLabelsCsv", "VEGETARIAN"));
        ArrayNode events = factory.arrayNode().add(factory.objectNode()
                .put("title", "Career fair")
                .put("date", "2026-12-05T09:00:00Z")
                .put("location", "Main hall"));

        FeatureContextService service = new FeatureContextService((path, authorization) -> {
            if (path.equals("/api/v1/menus/today")) return menu;
            if (path.equals("/api/v1/menus/m1/items")) return items;
            if (path.startsWith("/api/v1/events?from=")) return events;
            return null;
        });

        String context = service.describe("Bearer token");

        assertThat(context).contains(
                "Today's menu: Central / Lunch",
                "opening hours 11:30-14:00",
                "Pasta (3.5) [VEGETARIAN]",
                "Upcoming events: Career fair on 2026-12-05T09:00:00Z at Main hall",
                "use only these values for specific claims");
    }

    @Test
    void keepsTheAssistantUsableWhenTheGatewayFails() {
        FeatureContextService service = new FeatureContextService((path, authorization) -> {
            throw new IllegalStateException("down");
        });

        String context = service.describe(null);

        assertThat(context).contains(
                "Today's menu: unavailable (request failed). Do not invent dishes.",
                "Upcoming events: unavailable (request failed). Do not invent events.");
    }
}
