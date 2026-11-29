package com.smartcampus.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.smartcampus.ai.config.AiGatewayProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Reads concrete campus details through the gateway at assistant request time:
 * the menu of the day with its dishes, and the next upcoming events. Counts are
 * already provided by {@link KpiContextService}; this service supplies the
 * specific facts needed to answer questions such as "what is served today?" or
 * "which events are coming?". Every source is additive and fails independently.
 */
@Service
public class FeatureContextService {

    private static final Logger log = LoggerFactory.getLogger(FeatureContextService.class);

    private static final String HEADER =
            "LIVE CAMPUS FEATURE CONTEXT (measured at request time from the gateway; "
                    + "use only these values for specific claims):";
    private static final int MAX_ITEMS = 12;
    private static final int MAX_EVENTS = 5;

    private final AiGatewayProperties properties;
    private final FeatureFetcher fetcher;
    private final Executor executor;

    @Autowired
    public FeatureContextService(AiGatewayProperties properties,
                                 @Qualifier("kpiRestClient") RestClient client,
                                 @Qualifier("aiKpiExecutor") Executor executor) {
        this(properties, httpFetcher(client), executor);
    }

    /** Deterministic constructor for tests; no HTTP client or async threads. */
    public FeatureContextService(FeatureFetcher fetcher) {
        this(new AiGatewayProperties(), fetcher, Runnable::run);
    }

    private FeatureContextService(AiGatewayProperties properties, FeatureFetcher fetcher, Executor executor) {
        this.properties = properties;
        this.fetcher = fetcher;
        this.executor = executor;
    }

    private static FeatureFetcher httpFetcher(RestClient client) {
        return (path, authorization) -> {
            var request = client.get().uri(path);
            if (authorization != null && !authorization.isBlank()) {
                request.header(HttpHeaders.AUTHORIZATION, authorization);
            }
            return request.retrieve().body(JsonNode.class);
        };
    }

    /** Always returns a string; an outage must never block the assistant. */
    public String describe(String authorization) {
        CompletableFuture<String> menu = CompletableFuture.supplyAsync(
                () -> describeMenu(authorization), executor);
        CompletableFuture<String> events = CompletableFuture.supplyAsync(
                () -> describeEvents(authorization), executor);

        try {
            CompletableFuture.allOf(menu, events)
                    .get(Math.max(1, properties.getTimeoutMs()) + 1_000L, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            menu.cancel(true);
            events.cancel(true);
            return unavailable("interrupted");
        } catch (TimeoutException e) {
            menu.cancel(true);
            events.cancel(true);
            return unavailable("timed out");
        } catch (ExecutionException e) {
            menu.cancel(true);
            events.cancel(true);
            return unavailable("request failed");
        }

        return HEADER
                + "\n" + result(menu, "- Today's menu: unavailable. Do not invent dishes.")
                + "\n" + result(events, "- Upcoming events: unavailable. Do not invent events.")
                + "\nThese are current snapshots. Do not present modelled values as measured facts.";
    }

    private String describeMenu(String authorization) {
        try {
            JsonNode menu = fetcher.fetch("/api/v1/menus/today", authorization);
            if (menu == null || !menu.isObject()) {
                return "- Today's menu: no menu published. Do not invent dishes.";
            }

            StringBuilder line = new StringBuilder("- Today's menu: ")
                    .append(orUnknown(text(menu, "building")))
                    .append(" / ")
                    .append(orUnknown(text(menu, "meal")));
            String hours = text(menu, "openingHours");
            if (!hours.isBlank()) {
                line.append("; opening hours ").append(hours);
            }

            String id = text(menu, "id");
            if (!id.isBlank()) {
                JsonNode items = fetcher.fetch("/api/v1/menus/" + id + "/items", authorization);
                List<String> dishes = new ArrayList<>();
                if (items != null && items.isArray()) {
                    for (JsonNode item : items) {
                        if (dishes.size() >= MAX_ITEMS) {
                            break;
                        }
                        String name = text(item, "name");
                        if (name.isBlank()) {
                            continue;
                        }
                        String price = text(item, "price");
                        String dish = price.isBlank() ? name : name + " (" + price + ")";
                        String labels = text(item, "dietaryLabelsCsv");
                        if (!labels.isBlank()) {
                            dish += " [" + labels + "]";
                        }
                        dishes.add(dish);
                    }
                }
                line.append("; dishes: ").append(dishes.isEmpty() ? "none listed" : String.join(", ", dishes));
            }
            return line.toString();
        } catch (Exception e) {
            log.warn("Live menu context unavailable: {}", e.getMessage());
            return "- Today's menu: unavailable (" + reason(e) + "). Do not invent dishes.";
        }
    }

    private String describeEvents(String authorization) {
        try {
            String from = URLEncoder.encode(Instant.now().toString(), StandardCharsets.UTF_8);
            JsonNode events = fetcher.fetch("/api/v1/events?from=" + from, authorization);
            if (events == null || !events.isArray() || events.size() == 0) {
                return "- Upcoming events: none scheduled. Do not invent events.";
            }

            List<String> upcoming = new ArrayList<>();
            for (JsonNode event : events) {
                if (upcoming.size() >= MAX_EVENTS) {
                    break;
                }
                String title = text(event, "title");
                if (title.isBlank()) {
                    continue;
                }
                String entry = title;
                String date = text(event, "date");
                if (!date.isBlank()) {
                    entry += " on " + date;
                }
                String location = text(event, "location");
                if (!location.isBlank()) {
                    entry += " at " + location;
                }
                upcoming.add(entry);
            }
            return "- Upcoming events: "
                    + (upcoming.isEmpty() ? "none listed" : String.join("; ", upcoming));
        } catch (Exception e) {
            log.warn("Live event context unavailable: {}", e.getMessage());
            return "- Upcoming events: unavailable (" + reason(e) + "). Do not invent events.";
        }
    }

    private static String result(CompletableFuture<String> future, String fallback) {
        try {
            return future.join();
        } catch (Exception e) {
            return fallback;
        }
    }

    private static String unavailable(String reason) {
        return HEADER
                + "\n- Today's menu: unavailable (" + reason + "). Do not invent dishes."
                + "\n- Upcoming events: unavailable (" + reason + "). Do not invent events.";
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? "" : value.asText();
    }

    private static String orUnknown(String value) {
        return value.isBlank() ? "unknown building" : value;
    }

    private static String reason(Exception e) {
        if (e instanceof TimeoutException || e instanceof ResourceAccessException) {
            return "timed out";
        }
        return "request failed";
    }

    @FunctionalInterface
    public interface FeatureFetcher {
        JsonNode fetch(String path, String authorization);
    }
}
