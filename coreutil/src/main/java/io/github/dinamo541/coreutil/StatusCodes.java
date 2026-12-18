/*
 * CoreFx - JavaFX utility library
 * Author: Dominique
 * Date: 19 ago 2026
 * Package: io.github.dinamo541.coreutil
 */
package io.github.dinamo541.coreutil;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * HTTP response status codes as defined by the IANA registry and RFC 9110.
 *
 * <p>
 * Each constant pairs the numeric {@link #getCode() code} sent on the wire with
 * its standard {@link #getDescription() reason phrase}, so callers never have to
 * hard-code magic numbers or spell out phrases by hand:
 * </p>
 *
 * <pre>{@code
 * if (response.statusCode() == StatusCodes.NOT_FOUND.getCode()) {
 *     return Answer.failure(StatusCodes.NOT_FOUND.getDescription());
 * }
 * }</pre>
 *
 * <p>
 * <b>Classifying a response.</b> Rather than comparing ranges by hand, use the
 * {@link Series} of a status or the boolean helpers derived from it. Both an
 * enum constant and a raw {@code int} can be classified, which matters because
 * real services do return codes that no registry lists:
 * </p>
 *
 * <pre>{@code
 * StatusCodes.NOT_FOUND.isClientError();   // true
 * StatusCodes.OK.getSeries();              // Series.SUCCESSFUL
 * StatusCodes.isSuccess(299);              // true - unknown, but still 2xx
 * }</pre>
 *
 * <p>
 * <b>Resilience guarantees.</b> Lookup by code goes through a pre-built
 * unmodifiable map, so {@link #fromCode(int)} is a constant-time operation and
 * never scans the constant array. Because the registry is open-ended and
 * servers may answer with custom or newer codes, {@link #fromCode(int)} returns
 * an {@link Optional} instead of {@code null} and the {@code static} classifiers
 * ({@link #isSuccess(int)}, {@link #seriesOf(int)}, and friends) work purely
 * from the numeric range — an unrecognised {@code 599} is still correctly
 * reported as a server error. Use {@link #of(int)} only when an unknown code
 * genuinely is a programming error, since it throws.
 * </p>
 *
 * <p>
 * Enum constants are immutable and inherently thread-safe; the lookup map is
 * built once during class initialization and never mutated afterwards.
 * </p>
 *
 * @author Carranza
 * @author Dominique
 * @version 2.0.0
 * @since 2026/08/19
 * @see Answer
 */
public enum StatusCodes {

    // ---------------------------------------------------------------------
    // 1xx - Informational
    // ---------------------------------------------------------------------

    /** 100: the client should continue sending the body of the request. */
    CONTINUE(100, "Continue"),
    /** 101: the server is switching to the protocol asked for in {@code Upgrade}. */
    SWITCHING_PROTOCOLS(101, "Switching Protocols"),
    /** 102: the server accepted the request but has not finished it yet (WebDAV). */
    PROCESSING(102, "Processing"),
    /** 103: preliminary headers sent so the client can start preloading resources. */
    EARLY_HINTS(103, "Early Hints"),
    /** 104: the server supports resumable uploads for this resource. */
    UPLOAD_RESUMPTION_SUPPORTED(104, "Upload Resumption Supported"),

    // ---------------------------------------------------------------------
    // 2xx - Success
    // ---------------------------------------------------------------------

    /** 200: the request succeeded and the body carries the result. */
    OK(200, "OK"),
    /** 201: the request succeeded and a new resource was created. */
    CREATED(201, "Created"),
    /** 202: the request was accepted for processing, which has not completed. */
    ACCEPTED(202, "Accepted"),
    /** 203: the response is a transformed copy from a proxy, not the origin. */
    NON_AUTHORITATIVE_INFORMATION(203, "Non-Authoritative Information"),
    /** 204: the request succeeded and there is deliberately no body to return. */
    NO_CONTENT(204, "No Content"),
    /** 205: the request succeeded; the client should reset the document view. */
    RESET_CONTENT(205, "Reset Content"),
    /** 206: only the byte range asked for in {@code Range} is being returned. */
    PARTIAL_CONTENT(206, "Partial Content"),
    /** 207: the body holds one status per sub-request (WebDAV). */
    MULTI_STATUS(207, "Multi-Status"),
    /** 208: the members of this binding were already enumerated (WebDAV). */
    ALREADY_REPORTED(208, "Already Reported"),
    /** 226: the response is the result of applying instance manipulations. */
    IM_USED(226, "IM Used"),

    // ---------------------------------------------------------------------
    // 3xx - Redirection
    // ---------------------------------------------------------------------

    /** 300: several representations exist and the client should pick one. */
    MULTIPLE_CHOICES(300, "Multiple Choices"),
    /** 301: the resource moved for good; future requests should use the new URI. */
    MOVED_PERMANENTLY(301, "Moved Permanently"),
    /** 302: the resource is temporarily elsewhere; keep using this URI. */
    FOUND(302, "Found"),
    /** 303: fetch the result from another URI using {@code GET}. */
    SEE_OTHER(303, "See Other"),
    /** 304: the cached copy is still fresh, so no body is sent. */
    NOT_MODIFIED(304, "Not Modified"),
    /** 305: the resource must be reached through the given proxy (deprecated). */
    USE_PROXY(305, "Use Proxy"),
    /** 307: like {@link #FOUND}, but the method must not change. */
    TEMPORARY_REDIRECT(307, "Temporary Redirect"),
    /** 308: like {@link #MOVED_PERMANENTLY}, but the method must not change. */
    PERMANENT_REDIRECT(308, "Permanent Redirect"),

    // ---------------------------------------------------------------------
    // 4xx - Client Error
    // ---------------------------------------------------------------------

    /** 400: the server could not parse the request (malformed syntax). */
    BAD_REQUEST(400, "Bad Request"),
    /** 401: authentication is required or the credentials supplied are invalid. */
    UNAUTHORIZED(401, "Unauthorized"),
    /** 402: reserved for payment-gated resources. */
    PAYMENT_REQUIRED(402, "Payment Required"),
    /** 403: the caller is authenticated but not allowed to do this. */
    FORBIDDEN(403, "Forbidden"),
    /** 404: no resource matches the requested URI. */
    NOT_FOUND(404, "Not Found"),
    /** 405: the URI exists but does not support this HTTP method. */
    METHOD_NOT_ALLOWED(405, "Method Not Allowed"),
    /** 406: no representation matches the client's {@code Accept} headers. */
    NOT_ACCEPTABLE(406, "Not Acceptable"),
    /** 407: like {@link #UNAUTHORIZED}, but the proxy demands the credentials. */
    PROXY_AUTHENTICATION_REQUIRED(407, "Proxy Authentication Required"),
    /** 408: the client took too long to send the request. */
    REQUEST_TIMEOUT(408, "Request Timeout"),
    /** 409: the request clashes with the current state of the resource. */
    CONFLICT(409, "Conflict"),
    /** 410: the resource is permanently gone and no forwarding address is known. */
    GONE(410, "Gone"),
    /** 411: the request needs a {@code Content-Length} header. */
    LENGTH_REQUIRED(411, "Length Required"),
    /** 412: a precondition in the request headers evaluated to false. */
    PRECONDITION_FAILED(412, "Precondition Failed"),
    /** 413: the request body is larger than the server is willing to process. */
    CONTENT_TOO_LARGE(413, "Content Too Large"),
    /** 414: the request URI is longer than the server will interpret. */
    URI_TOO_LONG(414, "URI Too Long"),
    /** 415: the body's media type is not supported for this resource. */
    UNSUPPORTED_MEDIA_TYPE(415, "Unsupported Media Type"),
    /** 416: the requested {@code Range} lies outside the resource's size. */
    RANGE_NOT_SATISFIABLE(416, "Range Not Satisfiable"),
    /** 417: the expectation in the {@code Expect} header cannot be met. */
    EXPECTATION_FAILED(417, "Expectation Failed"),
    /** 421: this server cannot produce a response for the requested authority. */
    MISDIRECTED_REQUEST(421, "Misdirected Request"),
    /** 422: the syntax is valid but the content is semantically wrong. */
    UNPROCESSABLE_CONTENT(422, "Unprocessable Content"),
    /** 423: the resource is locked (WebDAV). */
    LOCKED(423, "Locked"),
    /** 424: the request failed because a dependent request failed (WebDAV). */
    FAILED_DEPENDENCY(424, "Failed Dependency"),
    /** 425: the server refuses to risk processing a replayed early-data request. */
    TOO_EARLY(425, "Too Early"),
    /** 426: the client must switch to a different protocol to continue. */
    UPGRADE_REQUIRED(426, "Upgrade Required"),
    /** 428: the request must be conditional to avoid a lost update. */
    PRECONDITION_REQUIRED(428, "Precondition Required"),
    /** 429: the client exceeded its rate limit. */
    TOO_MANY_REQUESTS(429, "Too Many Requests"),
    /** 431: the header fields are collectively or individually too large. */
    REQUEST_HEADER_FIELDS_TOO_LARGE(431, "Request Header Fields Too Large"),
    /** 451: the resource is withheld for legal reasons. */
    UNAVAILABLE_FOR_LEGAL_REASONS(451, "Unavailable For Legal Reasons"),

    // ---------------------------------------------------------------------
    // 5xx - Server Error
    // ---------------------------------------------------------------------

    /** 500: an unexpected condition stopped the server fulfilling the request. */
    INTERNAL_SERVER_ERROR(500, "Internal Server Error"),
    /** 501: the server does not support the functionality the request needs. */
    NOT_IMPLEMENTED(501, "Not Implemented"),
    /** 502: an upstream server returned an invalid response. */
    BAD_GATEWAY(502, "Bad Gateway"),
    /** 503: the server is overloaded or down for maintenance; usually temporary. */
    SERVICE_UNAVAILABLE(503, "Service Unavailable"),
    /** 504: an upstream server did not answer in time. */
    GATEWAY_TIMEOUT(504, "Gateway Timeout"),
    /** 505: the HTTP version used in the request is not supported. */
    HTTP_VERSION_NOT_SUPPORTED(505, "HTTP Version Not Supported"),
    /** 506: content negotiation is misconfigured and loops on itself. */
    VARIANT_ALSO_NEGOTIATES(506, "Variant Also Negotiates"),
    /** 507: the server has no room left to store the representation (WebDAV). */
    INSUFFICIENT_STORAGE(507, "Insufficient Storage"),
    /** 508: an infinite loop was detected while processing (WebDAV). */
    LOOP_DETECTED(508, "Loop Detected"),
    /** 511: the client must authenticate with the network (captive portal). */
    NETWORK_AUTHENTICATION_REQUIRED(511, "Network Authentication Required"),

    // ---------------------------------------------------------------------
    // Sentinel
    // ---------------------------------------------------------------------

    /**
     * Sentinel for a status this enum does not declare.
     *
     * <p>
     * The HTTP registry is open-ended: services answer with newer codes and with
     * proprietary ones. {@link #orUnknown(int)} maps any such code to this
     * constant so callers always have something non-{@code null} to hold,
     * instead of juggling {@code null} or an empty {@link Optional}.
     * </p>
     *
     * <p>
     * It carries the reserved code {@code -1}, which is not a valid HTTP status,
     * and is deliberately kept out of the {@link #fromCode(int)} index — looking
     * up {@code -1} still finds nothing, and {@link #isKnown(int)} still reports
     * {@code false} for it.
     * </p>
     *
     * <p>
     * <b>It does not mean failure.</b> An unlisted {@code 299} is a successful
     * response and an unlisted {@code 599} is a server error, yet both resolve
     * here. When the numeric value still matters, classify it before converting:
     * {@link #isSuccess(int)} and its siblings work on raw codes precisely for
     * this case.
     * </p>
     */
    UNKNOWN(-1, "Unknown Status");

    // ---------------------------------------------------------------------
    // Series
    // ---------------------------------------------------------------------

    /**
     * The five classes of HTTP status code, identified by their leading digit.
     *
     * <p>
     * Working with a {@code Series} avoids the range arithmetic that tends to
     * creep into response handling, and it degrades gracefully: a code that no
     * registry lists still falls into the right series purely from its value.
     * </p>
     */
    public enum Series {

        /** 1xx: the request was received and the process is continuing. */
        INFORMATIONAL(1),
        /** 2xx: the request was received, understood and accepted. */
        SUCCESSFUL(2),
        /** 3xx: further action is needed to complete the request. */
        REDIRECTION(3),
        /** 4xx: the request is faulty and the client should not repeat it as-is. */
        CLIENT_ERROR(4),
        /** 5xx: the request looked valid but the server failed to fulfil it. */
        SERVER_ERROR(5),
        /**
         * The series of {@link StatusCodes#UNKNOWN}: no valid leading digit.
         *
         * <p>
         * Never returned by {@link #fromCode(int)}, which only ever resolves
         * codes in the 100-599 range.
         * </p>
         */
        UNKNOWN(-1);

        /** Leading digit shared by every code in this series. */
        private final int leadingDigit;

        Series(int leadingDigit) {
            this.leadingDigit = leadingDigit;
        }

        /**
         * Returns the leading digit shared by every code in this series.
         *
         * @return {@code 1} through {@code 5}
         */
        public int getLeadingDigit() {
            return leadingDigit;
        }

        /**
         * Resolves the series a raw status code belongs to.
         *
         * <p>
         * The code does not have to match a constant of {@link StatusCodes};
         * only its magnitude matters, so unknown or vendor-specific codes are
         * classified correctly.
         * </p>
         *
         * @param code the numeric status code
         * @return the matching series, or {@link Optional#empty()} if the code
         *         falls outside the 100-599 range
         */
        public static Optional<Series> fromCode(int code) {
            for (Series series : values()) {
                if (code / 100 == series.leadingDigit) {
                    return Optional.of(series);
                }
            }
            return Optional.empty();
        }
    }

    // ---------------------------------------------------------------------
    // Fields
    // ---------------------------------------------------------------------

    /** Numeric code sent on the wire, e.g. {@code 404}. */
    private final int code;

    /** Standard reason phrase for the code, e.g. {@code "Not Found"}. */
    private final String description;

    /**
     * Immutable {@code code -> constant} index backing {@link #fromCode(int)}.
     *
     * <p>
     * Built once during class initialization, after every constant exists, and
     * never mutated afterwards — which is what makes lookups both constant-time
     * and safe to share across threads.
     * </p>
     *
     * <p>
     * {@link #UNKNOWN} is excluded on purpose: it is a sentinel rather than a
     * real status, so its reserved {@code -1} must not be resolvable.
     * </p>
     */
    private static final Map<Integer, StatusCodes> BY_CODE;

    static {
        Map<Integer, StatusCodes> index = new HashMap<>();
        for (StatusCodes status : values()) {
            if (status != UNKNOWN) {
                index.put(status.code, status);
            }
        }
        BY_CODE = Collections.unmodifiableMap(index);
    }

    /**
     * Creates a status constant.
     *
     * @param code        the numeric status code
     * @param description the standard reason phrase
     */
    StatusCodes(int code, String description) {
        this.code = code;
        this.description = description;
    }

    // ---------------------------------------------------------------------
    // Accessors
    // ---------------------------------------------------------------------

    /**
     * Returns the numeric code sent on the wire.
     *
     * @return the status code, e.g. {@code 404}
     */
    public int getCode() {
        return code;
    }

    /**
     * Returns the standard reason phrase for this status.
     *
     * @return the reason phrase, e.g. {@code "Not Found"}; never {@code null}
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the class of status this constant belongs to.
     *
     * @return the matching {@link Series}, or {@link Series#UNKNOWN} for
     *         {@link #UNKNOWN}; never {@code null}
     */
    public Series getSeries() {
        if (this == UNKNOWN) {
            return Series.UNKNOWN;
        }
        return Series.fromCode(code).orElseThrow(
                () -> new IllegalStateException("Status code out of range: " + code));
    }

    /**
     * Whether this is the {@link #UNKNOWN} sentinel rather than a real status.
     *
     * @return {@code true} only for {@link #UNKNOWN}
     */
    public boolean isUnknown() {
        return this == UNKNOWN;
    }

    // ---------------------------------------------------------------------
    // Classification
    // ---------------------------------------------------------------------

    /**
     * Whether this is an informational (1xx) status.
     *
     * @return {@code true} if the series is {@link Series#INFORMATIONAL}
     */
    public boolean isInformational() {
        return getSeries() == Series.INFORMATIONAL;
    }

    /**
     * Whether this is a successful (2xx) status.
     *
     * @return {@code true} if the series is {@link Series#SUCCESSFUL}
     */
    public boolean isSuccess() {
        return getSeries() == Series.SUCCESSFUL;
    }

    /**
     * Whether this is a redirection (3xx) status.
     *
     * @return {@code true} if the series is {@link Series#REDIRECTION}
     */
    public boolean isRedirection() {
        return getSeries() == Series.REDIRECTION;
    }

    /**
     * Whether this is a client error (4xx) status.
     *
     * @return {@code true} if the series is {@link Series#CLIENT_ERROR}
     */
    public boolean isClientError() {
        return getSeries() == Series.CLIENT_ERROR;
    }

    /**
     * Whether this is a server error (5xx) status.
     *
     * @return {@code true} if the series is {@link Series#SERVER_ERROR}
     */
    public boolean isServerError() {
        return getSeries() == Series.SERVER_ERROR;
    }

    /**
     * Whether this status reports a failure of either side (4xx or 5xx).
     *
     * @return {@code true} for client and server errors alike
     */
    public boolean isError() {
        return isClientError() || isServerError();
    }

    // ---------------------------------------------------------------------
    // Lookup
    // ---------------------------------------------------------------------

    /**
     * Looks up the constant matching a numeric status code.
     *
     * <p>
     * The HTTP status registry is open-ended and services do return codes that
     * are newer or entirely proprietary, so an absent match is an ordinary
     * outcome rather than an error — hence the {@link Optional}. To classify a
     * code that has no constant, use {@link #seriesOf(int)} or one of the
     * {@code static} boolean helpers.
     * </p>
     *
     * @param code the numeric status code to resolve
     * @return the matching constant, or {@link Optional#empty()} if this enum
     *         does not declare that code
     * @see #of(int)
     */
    public static Optional<StatusCodes> fromCode(int code) {
        return Optional.ofNullable(BY_CODE.get(code));
    }

    /**
     * Returns the constant matching a numeric status code, or fails.
     *
     * <p>
     * Reserve this for codes your own application produces, where an unknown
     * value means a bug. When the code comes from a remote service — which may
     * legitimately answer with something unlisted — prefer
     * {@link #fromCode(int)}.
     * </p>
     *
     * @param code the numeric status code to resolve
     * @return the matching constant; never {@code null}
     * @throws IllegalArgumentException if no constant declares that code
     * @see #fromCode(int)
     */
    public static StatusCodes of(int code) {
        StatusCodes status = BY_CODE.get(code);
        if (status == null) {
            throw new IllegalArgumentException("Unknown HTTP status code: " + code);
        }
        return status;
    }

    /**
     * Returns the constant matching a numeric status code, or {@link #UNKNOWN}.
     *
     * <p>
     * The total counterpart to {@link #fromCode(int)}: it always yields a usable
     * constant, which is what makes it the right choice for a field that must
     * never be {@code null}, such as the status carried by an {@code Answer}.
     * </p>
     *
     * <p>
     * Converting to {@link #UNKNOWN} discards the original number, so classify
     * the raw code first when its series still matters:
     * </p>
     *
     * <pre>{@code
     * boolean ok = StatusCodes.isSuccess(raw);   // true for an unlisted 299
     * StatusCodes status = StatusCodes.orUnknown(raw);
     * }</pre>
     *
     * @param code the numeric status code to resolve
     * @return the matching constant, or {@link #UNKNOWN} if none declares that
     *         code; never {@code null}
     * @see #fromCode(int)
     */
    public static StatusCodes orUnknown(int code) {
        return BY_CODE.getOrDefault(code, UNKNOWN);
    }

    /**
     * Whether this enum declares a constant for the given code.
     *
     * <p>
     * Reports {@code false} for the reserved {@code -1} of {@link #UNKNOWN},
     * which is a sentinel rather than a real status.
     * </p>
     *
     * @param code the numeric status code to test
     * @return {@code true} if {@link #of(int)} would succeed for this code
     */
    public static boolean isKnown(int code) {
        return BY_CODE.containsKey(code);
    }

    // ---------------------------------------------------------------------
    // Classification of raw codes
    // ---------------------------------------------------------------------

    /**
     * Resolves the series a raw status code belongs to.
     *
     * <p>
     * Works for any code in the 100-599 range, declared here or not.
     * </p>
     *
     * @param code the numeric status code
     * @return the matching series, or {@link Optional#empty()} if the code lies
     *         outside the valid range
     */
    public static Optional<Series> seriesOf(int code) {
        return Series.fromCode(code);
    }

    /**
     * Whether a raw status code is informational (1xx).
     *
     * @param code the numeric status code
     * @return {@code true} for any code in the 100-199 range
     */
    public static boolean isInformational(int code) {
        return seriesOf(code).orElse(null) == Series.INFORMATIONAL;
    }

    /**
     * Whether a raw status code reports success (2xx).
     *
     * <p>
     * This is the check to run against a live response: it holds for
     * {@code 200} exactly as it does for an unlisted {@code 299}.
     * </p>
     *
     * @param code the numeric status code
     * @return {@code true} for any code in the 200-299 range
     */
    public static boolean isSuccess(int code) {
        return seriesOf(code).orElse(null) == Series.SUCCESSFUL;
    }

    /**
     * Whether a raw status code is a redirection (3xx).
     *
     * @param code the numeric status code
     * @return {@code true} for any code in the 300-399 range
     */
    public static boolean isRedirection(int code) {
        return seriesOf(code).orElse(null) == Series.REDIRECTION;
    }

    /**
     * Whether a raw status code is a client error (4xx).
     *
     * @param code the numeric status code
     * @return {@code true} for any code in the 400-499 range
     */
    public static boolean isClientError(int code) {
        return seriesOf(code).orElse(null) == Series.CLIENT_ERROR;
    }

    /**
     * Whether a raw status code is a server error (5xx).
     *
     * @param code the numeric status code
     * @return {@code true} for any code in the 500-599 range
     */
    public static boolean isServerError(int code) {
        return seriesOf(code).orElse(null) == Series.SERVER_ERROR;
    }

    /**
     * Whether a raw status code reports a failure of either side (4xx or 5xx).
     *
     * @param code the numeric status code
     * @return {@code true} for client and server errors alike
     */
    public static boolean isError(int code) {
        return isClientError(code) || isServerError(code);
    }

    // ---------------------------------------------------------------------
    // Object contract
    // ---------------------------------------------------------------------

    /**
     * Returns the status rendered the way it appears on a status line.
     *
     * @return the code followed by its reason phrase, e.g. {@code "404 Not Found"}
     */
    @Override
    public String toString() {
        return code + " " + description;
    }
}
