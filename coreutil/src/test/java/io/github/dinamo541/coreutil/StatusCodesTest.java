/*
 * CoreFx - JavaFX utility library
 * Tests for StatusCodes
 * Package: io.github.dinamo541.coreutil
 */
package io.github.dinamo541.coreutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import io.github.dinamo541.coreutil.StatusCodes.Series;

/**
 * Unit tests for {@link StatusCodes}. Covers the accessors, series
 * classification of both constants and raw codes, and the two lookup styles.
 */
class StatusCodesTest {

    // ---------------------------------------------------------------------
    // Accessors
    // ---------------------------------------------------------------------

    @Test
    void exposesCodeAndDescription() {
        assertEquals(404, StatusCodes.NOT_FOUND.getCode());
        assertEquals("Not Found", StatusCodes.NOT_FOUND.getDescription());
    }

    @Test
    void toStringRendersStatusLineForm() {
        assertEquals("404 Not Found", StatusCodes.NOT_FOUND.toString());
        assertEquals("200 OK", StatusCodes.OK.toString());
    }

    @Test
    void everyConstantHasANonBlankDescription() {
        for (StatusCodes status : StatusCodes.values()) {
            assertFalse(status.getDescription() == null || status.getDescription().isBlank(),
                    status.name() + " has no description");
        }
    }

    // ---------------------------------------------------------------------
    // Registry integrity
    // ---------------------------------------------------------------------

    @Test
    void codesAreUniqueAcrossConstants() {
        Set<Integer> seen = new HashSet<>();
        for (StatusCodes status : StatusCodes.values()) {
            assertTrue(seen.add(status.getCode()),
                    "duplicate code " + status.getCode() + " on " + status.name());
        }
    }

    @Test
    void everyRealConstantFallsInTheValidRange() {
        for (StatusCodes status : StatusCodes.values()) {
            if (status.isUnknown()) {
                continue; // the sentinel deliberately sits outside the range
            }
            int code = status.getCode();
            assertTrue(code >= 100 && code <= 599,
                    status.name() + " is out of range: " + code);
        }
    }

    // ---------------------------------------------------------------------
    // Series
    // ---------------------------------------------------------------------

    @Test
    void classifiesConstantsIntoTheRightSeries() {
        assertEquals(Series.INFORMATIONAL, StatusCodes.CONTINUE.getSeries());
        assertEquals(Series.SUCCESSFUL, StatusCodes.OK.getSeries());
        assertEquals(Series.REDIRECTION, StatusCodes.FOUND.getSeries());
        assertEquals(Series.CLIENT_ERROR, StatusCodes.NOT_FOUND.getSeries());
        assertEquals(Series.SERVER_ERROR, StatusCodes.INTERNAL_SERVER_ERROR.getSeries());
    }

    @Test
    void booleanHelpersAgreeWithTheSeries() {
        assertTrue(StatusCodes.CONTINUE.isInformational());
        assertTrue(StatusCodes.OK.isSuccess());
        assertTrue(StatusCodes.FOUND.isRedirection());
        assertTrue(StatusCodes.NOT_FOUND.isClientError());
        assertTrue(StatusCodes.INTERNAL_SERVER_ERROR.isServerError());

        assertFalse(StatusCodes.OK.isError());
        assertTrue(StatusCodes.NOT_FOUND.isError());
        assertTrue(StatusCodes.INTERNAL_SERVER_ERROR.isError());
    }

    @Test
    void seriesExposesItsLeadingDigit() {
        assertEquals(1, Series.INFORMATIONAL.getLeadingDigit());
        assertEquals(5, Series.SERVER_ERROR.getLeadingDigit());
    }

    // ---------------------------------------------------------------------
    // Lookup
    // ---------------------------------------------------------------------

    @Test
    void fromCodeFindsDeclaredConstants() {
        assertSame(StatusCodes.NOT_FOUND, StatusCodes.fromCode(404).orElseThrow());
        assertSame(StatusCodes.OK, StatusCodes.fromCode(200).orElseThrow());
    }

    @Test
    void fromCodeIsEmptyForUndeclaredCodes() {
        assertEquals(Optional.empty(), StatusCodes.fromCode(299));
        assertEquals(Optional.empty(), StatusCodes.fromCode(-1));
        assertEquals(Optional.empty(), StatusCodes.fromCode(0));
    }

    @Test
    void everyRealConstantIsReachableByItsOwnCode() {
        for (StatusCodes status : StatusCodes.values()) {
            if (status.isUnknown()) {
                continue; // the sentinel is deliberately absent from the index
            }
            assertSame(status, StatusCodes.fromCode(status.getCode()).orElseThrow(),
                    "lookup failed for " + status.name());
        }
    }

    // ---------------------------------------------------------------------
    // Unknown sentinel
    // ---------------------------------------------------------------------

    @Test
    void orUnknownAlwaysYieldsAConstant() {
        assertSame(StatusCodes.NOT_FOUND, StatusCodes.orUnknown(404));
        assertSame(StatusCodes.UNKNOWN, StatusCodes.orUnknown(299));
        assertSame(StatusCodes.UNKNOWN, StatusCodes.orUnknown(600));
        assertSame(StatusCodes.UNKNOWN, StatusCodes.orUnknown(-42));
    }

    @Test
    void sentinelIsNotResolvableAsARealStatus() {
        assertEquals(Optional.empty(), StatusCodes.fromCode(-1));
        assertFalse(StatusCodes.isKnown(-1));
        assertThrows(IllegalArgumentException.class, () -> StatusCodes.of(-1));
    }

    @Test
    void sentinelReportsItselfAsUnknown() {
        assertTrue(StatusCodes.UNKNOWN.isUnknown());
        assertFalse(StatusCodes.NOT_FOUND.isUnknown());
    }

    @Test
    void sentinelHasItsOwnSeriesAndIsNeitherSuccessNorError() {
        assertEquals(Series.UNKNOWN, StatusCodes.UNKNOWN.getSeries());
        assertFalse(StatusCodes.UNKNOWN.isSuccess());
        assertFalse(StatusCodes.UNKNOWN.isError());
        assertFalse(StatusCodes.UNKNOWN.isClientError());
        assertFalse(StatusCodes.UNKNOWN.isServerError());
    }

    @Test
    void seriesFromCodeNeverReturnsTheUnknownSeries() {
        for (int code = 100; code <= 599; code++) {
            assertFalse(StatusCodes.seriesOf(code).orElseThrow() == Series.UNKNOWN,
                    "code " + code + " resolved to the UNKNOWN series");
        }
    }

    @Test
    void ofReturnsTheConstantOrThrows() {
        assertSame(StatusCodes.CONFLICT, StatusCodes.of(409));
        assertThrows(IllegalArgumentException.class, () -> StatusCodes.of(299));
    }

    @Test
    void isKnownReportsWhetherAConstantExists() {
        assertTrue(StatusCodes.isKnown(404));
        assertFalse(StatusCodes.isKnown(299));
    }

    // ---------------------------------------------------------------------
    // Classification of raw codes
    // ---------------------------------------------------------------------

    @Test
    void classifiesRawCodesEvenWhenUndeclared() {
        assertTrue(StatusCodes.isSuccess(299));
        assertTrue(StatusCodes.isServerError(599));
        assertTrue(StatusCodes.isClientError(499));
        assertTrue(StatusCodes.isRedirection(399));
        assertTrue(StatusCodes.isInformational(199));

        assertFalse(StatusCodes.isKnown(299));
    }

    @Test
    void isErrorCoversBothFailureSeries() {
        assertTrue(StatusCodes.isError(404));
        assertTrue(StatusCodes.isError(500));
        assertFalse(StatusCodes.isError(200));
        assertFalse(StatusCodes.isError(302));
    }

    @Test
    void seriesOfIsEmptyOutsideTheValidRange() {
        assertEquals(Optional.empty(), StatusCodes.seriesOf(99));
        assertEquals(Optional.empty(), StatusCodes.seriesOf(600));
        assertEquals(Optional.empty(), StatusCodes.seriesOf(-5));

        assertFalse(StatusCodes.isSuccess(600));
        assertFalse(StatusCodes.isError(600));
    }

    @Test
    void seriesBoundariesAreInclusive() {
        assertEquals(Series.SUCCESSFUL, StatusCodes.seriesOf(200).orElseThrow());
        assertEquals(Series.SUCCESSFUL, StatusCodes.seriesOf(299).orElseThrow());
        assertEquals(Series.REDIRECTION, StatusCodes.seriesOf(300).orElseThrow());
    }
}
