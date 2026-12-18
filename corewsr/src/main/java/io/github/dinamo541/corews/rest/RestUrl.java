/*
 * The MIT License
 *
 * Copyright 2026 Dominique.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package io.github.dinamo541.corews.rest;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Single-element enum that acts as a Singleton centralizing the base URL
 * used by RESTful web service requests, and optionally holding any number
 * of additional named URLs (for example, alternate endpoints, environments,
 * or microservices).
 *
 * <p>
 * A single-element enum is the idiomatic way to implement the Singleton
 * pattern in Java: the JVM guarantees that exactly one instance
 * ({@link #INSTANCE}) is ever created, construction is thread-safe by
 * default, and the instance is inherently serialization-safe. Because the
 * instance is shared, any component that calls {@link #setBaseUrl(String)}
 * or {@link #putAlternateUrl(String, String)} changes the value seen by
 * every other component that reads it afterward.
 * </p>
 *
 * <p>
 * Typical usage:
 * </p>
 *
 * <pre>{@code
 * // Configure once, e.g. at application startup.
 * RestUrl.INSTANCE.setBaseUrl("https://api.example.com");
 * RestUrl.INSTANCE.putAlternateUrl("auth", "https://auth.example.com");
 *
 * // Read anywhere else in the application.
 * String base = RestUrl.INSTANCE.getBaseUrl();
 * String authUrl = RestUrl.INSTANCE.getAlternateUrl("auth");
 * }</pre>
 *
 * @author Dominique
 * @version 2.0.0
 * @since 2026-06-10
 * @apiNote This enum keeps the original purpose (storing the base URL used
 *          for HTTP requests) while adding storage for extra, named URLs so
 *          multiple endpoints can be tracked without introducing new
 *          singletons. The internal map is a {@link ConcurrentHashMap}, so
 *          reads and writes are safe to perform from multiple threads.
 * @see Request
 */
public enum RestUrl {

    /**
     * The single instance of this enum, used as the Singleton access point.
     */
    INSTANCE;

    /**
     * Value returned by {@link #getBaseUrl()} before {@link #setBaseUrl(String)}
     * has ever been called.
     */
    private static final String DEFAULT_BASE_URL = "Unprovide";

    /**
     * The primary/base URL used to build RESTful web service requests.
     */
    private volatile String baseUrl = DEFAULT_BASE_URL;

    /**
     * Additional URLs, keyed by an application-defined name (e.g. "auth",
     * "reports", "staging"). Backed by a {@link ConcurrentHashMap} so it can
     * be read and modified safely from multiple threads.
     */
    private final Map<String, String> alternateUrls = new ConcurrentHashMap<>();

    /**
     * Returns the primary/base URL currently configured.
     *
     * @return the base URL, or {@code "Unprovide"} if none has been set yet
     */
    public String getBaseUrl() {
        return this.baseUrl;
    }

    /**
     * Sets the primary/base URL used to build RESTful web service requests.
     *
     * @param newBaseUrl the new base URL; must not be {@code null}
     * @throws NullPointerException if {@code newBaseUrl} is {@code null}
     */
    public void setBaseUrl(String newBaseUrl) {
        this.baseUrl = Objects.requireNonNull(newBaseUrl, "newBaseUrl must not be null");
    }

    /**
     * Registers or replaces an additional, named URL alongside the base URL.
     * Useful when the application needs to talk to more than one endpoint
     * (e.g. an authentication server, a secondary API, a different
     * environment).
     *
     * @param name     the identifier used to look up this URL later (e.g.
     *                 "auth", "reports"); must not be {@code null}
     * @param urlValue the URL to associate with {@code name}; must not be
     *                 {@code null}
     * @throws NullPointerException if {@code name} or {@code urlValue} is
     *                               {@code null}
     */
    public void putAlternateUrl(String name, String urlValue) {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(urlValue, "urlValue must not be null");
        this.alternateUrls.put(name, urlValue);
    }

    /**
     * Retrieves a previously registered additional URL.
     *
     * @param name the identifier used when the URL was registered via
     *             {@link #putAlternateUrl(String, String)}
     * @return the associated URL, or {@code null} if no URL is registered
     *         under {@code name}
     */
    public String getAlternateUrl(String name) {
        return this.alternateUrls.get(name);
    }

    /**
     * Checks whether an additional URL has been registered under the given
     * name.
     *
     * @param name the identifier to check
     * @return {@code true} if a URL is registered under {@code name},
     *         {@code false} otherwise
     */
    public boolean hasAlternateUrl(String name) {
        return this.alternateUrls.containsKey(name);
    }

    /**
     * Removes a previously registered additional URL.
     *
     * @param name the identifier of the URL to remove
     * @return the removed URL, or {@code null} if no URL was registered
     *         under {@code name}
     */
    public String removeAlternateUrl(String name) {
        return this.alternateUrls.remove(name);
    }

    /**
     * Returns a read-only view of every additional URL currently registered.
     * Changes made afterward through {@link #putAlternateUrl(String, String)}
     * or {@link #removeAlternateUrl(String)} are reflected in the returned
     * view.
     *
     * @return an unmodifiable view of the additional URLs, keyed by name
     */
    public Map<String, String> getAlternateUrls() {
        return Collections.unmodifiableMap(this.alternateUrls);
    }

}
