/*
 * CoreFx - JavaFX utility library
 * Tests for RestUrl
 * Package: io.github.dinamo541.corews.rest
 */
package io.github.dinamo541.corews.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link RestUrl}. As {@code RestUrl} is a process-wide
 * singleton, each test saves its state before running and restores it
 * afterward to stay isolated.
 */
class RestUrlTest {

    private final RestUrl restUrl = RestUrl.INSTANCE;

    private String savedBaseUrl;
    private Map<String, String> savedAlternateUrls;

    @BeforeEach
    void reset() {
        savedBaseUrl = restUrl.getBaseUrl();
        savedAlternateUrls = new HashMap<>(restUrl.getAlternateUrls());
        clearAlternateUrls();
    }

    @AfterEach
    void cleanup() {
        restUrl.setBaseUrl(savedBaseUrl);
        clearAlternateUrls();
        savedAlternateUrls.forEach(restUrl::putAlternateUrl);
    }

    private void clearAlternateUrls() {
        for (String name : new HashMap<>(restUrl.getAlternateUrls()).keySet()) {
            restUrl.removeAlternateUrl(name);
        }
    }

    // ---------------------------------------------------------------------
    // Singleton
    // ---------------------------------------------------------------------

    @Test
    void instanceIsTheOnlyConstant() {
        assertSame(RestUrl.INSTANCE, RestUrl.valueOf("INSTANCE"));
        assertEquals(1, RestUrl.values().length);
    }

    // ---------------------------------------------------------------------
    // Base URL
    // ---------------------------------------------------------------------

    @Test
    void baseUrlDefaultsToUnprovide() {
        // Every test in this module restores the base URL, so the value seen
        // here is the one the enum was initialized with.
        assertEquals("Unprovide", restUrl.getBaseUrl());
    }

    @Test
    void setBaseUrlReplacesValue() {
        restUrl.setBaseUrl("https://api.example.com");
        assertEquals("https://api.example.com", restUrl.getBaseUrl());

        restUrl.setBaseUrl("https://other.example.com");
        assertEquals("https://other.example.com", restUrl.getBaseUrl());
    }

    @Test
    void setBaseUrlRejectsNullAndKeepsPreviousValue() {
        restUrl.setBaseUrl("https://api.example.com");
        assertThrows(NullPointerException.class, () -> restUrl.setBaseUrl(null));
        assertEquals("https://api.example.com", restUrl.getBaseUrl());
    }

    // ---------------------------------------------------------------------
    // Alternate URLs
    // ---------------------------------------------------------------------

    @Test
    void putThenGetAlternateUrl() {
        restUrl.putAlternateUrl("auth", "https://auth.example.com");
        assertEquals("https://auth.example.com", restUrl.getAlternateUrl("auth"));
        assertTrue(restUrl.hasAlternateUrl("auth"));
    }

    @Test
    void putAlternateUrlReplacesExistingValue() {
        restUrl.putAlternateUrl("auth", "https://auth.example.com");
        restUrl.putAlternateUrl("auth", "https://auth2.example.com");
        assertEquals("https://auth2.example.com", restUrl.getAlternateUrl("auth"));
        assertEquals(1, restUrl.getAlternateUrls().size());
    }

    @Test
    void putAlternateUrlRejectsNulls() {
        assertThrows(NullPointerException.class, () -> restUrl.putAlternateUrl(null, "https://auth.example.com"));
        assertThrows(NullPointerException.class, () -> restUrl.putAlternateUrl("auth", null));
        assertFalse(restUrl.hasAlternateUrl("auth"));
        assertTrue(restUrl.getAlternateUrls().isEmpty());
    }

    @Test
    void missingAlternateUrl() {
        assertNull(restUrl.getAlternateUrl("missing"));
        assertFalse(restUrl.hasAlternateUrl("missing"));
        assertNull(restUrl.removeAlternateUrl("missing"));
    }

    @Test
    void removeAlternateUrlReturnsRemovedValue() {
        restUrl.putAlternateUrl("reports", "https://reports.example.com");
        assertEquals("https://reports.example.com", restUrl.removeAlternateUrl("reports"));
        assertFalse(restUrl.hasAlternateUrl("reports"));
        assertNull(restUrl.getAlternateUrl("reports"));
    }

    @Test
    void nullNameLookupsThrow() {
        // The backing ConcurrentHashMap does not accept null keys.
        assertThrows(NullPointerException.class, () -> restUrl.getAlternateUrl(null));
        assertThrows(NullPointerException.class, () -> restUrl.hasAlternateUrl(null));
        assertThrows(NullPointerException.class, () -> restUrl.removeAlternateUrl(null));
    }

    @Test
    void alternateUrlsAreIndependentFromBaseUrl() {
        restUrl.setBaseUrl("https://api.example.com");
        restUrl.putAlternateUrl("auth", "https://auth.example.com");
        assertEquals("https://api.example.com", restUrl.getBaseUrl());

        restUrl.setBaseUrl("https://other.example.com");
        assertEquals("https://auth.example.com", restUrl.getAlternateUrl("auth"));
    }

    // ---------------------------------------------------------------------
    // Read-only view
    // ---------------------------------------------------------------------

    @Test
    void getAlternateUrlsIsReadOnly() {
        restUrl.putAlternateUrl("auth", "https://auth.example.com");
        Map<String, String> view = restUrl.getAlternateUrls();

        assertThrows(UnsupportedOperationException.class, () -> view.put("x", "https://x.example.com"));
        assertThrows(UnsupportedOperationException.class, () -> view.remove("auth"));
        assertThrows(UnsupportedOperationException.class, view::clear);
        assertEquals("https://auth.example.com", restUrl.getAlternateUrl("auth"));
    }

    @Test
    void getAlternateUrlsReflectsLaterChanges() {
        Map<String, String> view = restUrl.getAlternateUrls();
        assertTrue(view.isEmpty());

        restUrl.putAlternateUrl("auth", "https://auth.example.com");
        assertEquals(Map.of("auth", "https://auth.example.com"), view);

        restUrl.removeAlternateUrl("auth");
        assertTrue(view.isEmpty());
    }

}
