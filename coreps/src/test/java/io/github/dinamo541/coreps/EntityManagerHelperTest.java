/*
 * CoreFx - JavaFX utility library
 * Tests for EntityManagerHelper
 * Package: io.github.dinamo541.coreps
 */
package io.github.dinamo541.coreps;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Objects;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Unit tests for {@link EntityManagerHelper}. As the helper is a process-wide
 * singleton that can be initialized only once and offers no way to undo it,
 * the tests for the uninitialized state run first and every later test shares
 * a single registered supplier that delegates to a per-test factory. Each test
 * discards the cached manager before and after running to stay isolated.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EntityManagerHelperTest {

    /** Factory used by the registered supplier; replaced by each test. */
    private static Supplier<?> factory = FakeManager::new;

    /** Number of times the registered supplier has been invoked. */
    private static int supplierCalls = 0;

    private final EntityManagerHelper helper = EntityManagerHelper.getInstance();

    @BeforeEach
    void reset() {
        helper.resetManager();
        factory = FakeManager::new;
        supplierCalls = 0;
    }

    @AfterEach
    void cleanup() {
        helper.resetManager();
    }

    /** Registers the delegating supplier unless a previous test already did. */
    private void ensureInitialized() {
        if (!helper.isInitialized()) {
            helper.initialize(EntityManagerHelperTest::supply);
        }
    }

    private static Object supply() {
        supplierCalls++;
        return factory.get();
    }

    // ---------------------------------------------------------------------
    // Fake managers
    // ---------------------------------------------------------------------

    /** Plain manager that is not {@link AutoCloseable}. */
    private static class FakeManager {
    }

    /** Manager that records how many times it was closed. */
    private static class CloseableManager extends FakeManager implements AutoCloseable {

        int closeCalls = 0;

        @Override
        public void close() throws Exception {
            closeCalls++;
        }
    }

    /** Manager whose {@code close()} always fails. */
    private static final class FailingCloseManager extends CloseableManager {

        @Override
        public void close() throws Exception {
            super.close();
            throw new Exception("close failed");
        }
    }

    // ---------------------------------------------------------------------
    // Before initialization
    // ---------------------------------------------------------------------

    @Test
    @Order(1)
    void notInitializedByDefault() {
        assertFalse(helper.isInitialized());
        assertFalse(helper.hasManager());
        assertEquals("EntityManagerHelper{initialized=false, hasManager=false}", helper.toString());
    }

    @Test
    @Order(2)
    void getManagerBeforeInitializeThrows() {
        assertThrows(IllegalStateException.class, helper::getManager);
        assertThrows(IllegalStateException.class, () -> helper.getManager(FakeManager.class));
        assertFalse(helper.hasManager());
    }

    @Test
    @Order(3)
    void resetAndCloseBeforeInitializeDoNothing() {
        assertDoesNotThrow(helper::resetManager);
        assertDoesNotThrow(helper::close);
        assertFalse(helper.isInitialized());
        assertFalse(helper.hasManager());
    }

    @Test
    @Order(4)
    void initializeRejectsNullAndStaysUninitialized() {
        assertThrows(NullPointerException.class, () -> helper.initialize(null));
        assertFalse(helper.isInitialized());
    }

    // ---------------------------------------------------------------------
    // Initialization
    // ---------------------------------------------------------------------

    @Test
    @Order(5)
    void initializeRegistersSupplierWithoutInvokingIt() {
        helper.initialize(EntityManagerHelperTest::supply);

        assertTrue(helper.isInitialized());
        assertFalse(helper.hasManager());
        assertEquals(0, supplierCalls);
    }

    @Test
    void initializeTwiceThrows() {
        ensureInitialized();
        assertThrows(IllegalStateException.class, () -> helper.initialize(FakeManager::new));

        // The first registration is kept.
        helper.getManager();
        assertEquals(1, supplierCalls);
    }

    @Test
    void initializeRejectsNullWhenAlreadyInitialized() {
        ensureInitialized();
        assertThrows(NullPointerException.class, () -> helper.initialize(null));
        assertTrue(helper.isInitialized());
    }

    // ---------------------------------------------------------------------
    // Singleton
    // ---------------------------------------------------------------------

    @Test
    void getInstanceReturnsSameInstance() {
        assertSame(EntityManagerHelper.getInstance(), EntityManagerHelper.getInstance());
    }

    // ---------------------------------------------------------------------
    // Lazy creation and caching
    // ---------------------------------------------------------------------

    @Test
    void getManagerCreatesLazilyAndCaches() {
        ensureInitialized();
        FakeManager expected = new FakeManager();
        factory = () -> expected;

        assertFalse(helper.hasManager());
        assertEquals(0, supplierCalls);

        assertSame(expected, helper.getManager());
        assertTrue(helper.hasManager());
        assertSame(expected, helper.getManager());
        assertSame(expected, helper.getManager(FakeManager.class));
        assertEquals(1, supplierCalls);
    }

    @Test
    void supplierReturningNullThrowsAndIsRetried() {
        ensureInitialized();
        factory = () -> null;

        IllegalStateException ex = assertThrows(IllegalStateException.class, helper::getManager);
        assertEquals("The manager supplier returned null.", ex.getMessage());
        assertFalse(helper.hasManager());

        FakeManager expected = new FakeManager();
        factory = () -> expected;
        assertSame(expected, helper.getManager());
        assertEquals(2, supplierCalls);
    }

    @Test
    void supplierFailureIsWrapped() {
        ensureInitialized();
        RuntimeException failure = new IllegalArgumentException("boom");
        factory = () -> {
            throw failure;
        };

        IllegalStateException ex = assertThrows(IllegalStateException.class, helper::getManager);
        assertEquals("Failed to create the persistence manager.", ex.getMessage());
        assertSame(failure, ex.getCause());
        assertFalse(helper.hasManager());
    }

    @Test
    void supplierIllegalStateExceptionIsRethrownAsIs() {
        ensureInitialized();
        IllegalStateException failure = new IllegalStateException("not ready");
        factory = () -> {
            throw failure;
        };

        assertSame(failure, assertThrows(IllegalStateException.class, helper::getManager));
        assertFalse(helper.hasManager());
    }

    // ---------------------------------------------------------------------
    // Typed retrieval
    // ---------------------------------------------------------------------

    @Test
    void getManagerByExactType() {
        ensureInitialized();
        CloseableManager expected = new CloseableManager();
        factory = () -> expected;

        CloseableManager manager = helper.getManager(CloseableManager.class);
        assertSame(expected, manager);
    }

    @Test
    void getManagerBySupertype() {
        ensureInitialized();
        CloseableManager expected = new CloseableManager();
        factory = () -> expected;

        assertSame(expected, helper.getManager(FakeManager.class));
        assertSame(expected, helper.getManager(AutoCloseable.class));
        assertSame(expected, helper.getManager(Object.class));
        assertEquals(1, supplierCalls);
    }

    @Test
    void getManagerWithWrongTypeThrowsAndKeepsManager() {
        ensureInitialized();
        FakeManager expected = new FakeManager();
        factory = () -> expected;

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> helper.getManager(String.class));
        assertEquals("The persistence manager is of type " + FakeManager.class.getName()
                + " and cannot be viewed as java.lang.String.", ex.getMessage());

        assertTrue(helper.hasManager());
        assertSame(expected, helper.getManager());
        assertEquals(1, supplierCalls);
    }

    @Test
    void getManagerWithNullTypeThrows() {
        ensureInitialized();
        assertThrows(NullPointerException.class, () -> helper.getManager((Class<Object>) null));
        assertFalse(helper.hasManager());
        assertEquals(0, supplierCalls);
    }

    // ---------------------------------------------------------------------
    // Reset
    // ---------------------------------------------------------------------

    @Test
    void resetManagerDiscardsWithoutClosing() {
        ensureInitialized();
        factory = CloseableManager::new;
        CloseableManager first = helper.getManager(CloseableManager.class);

        helper.resetManager();

        assertFalse(helper.hasManager());
        assertTrue(helper.isInitialized());
        assertEquals(0, first.closeCalls);
    }

    @Test
    void getManagerAfterResetCreatesNewInstance() {
        ensureInitialized();
        Object first = helper.getManager();

        helper.resetManager();
        Object second = helper.getManager();

        assertNotSame(first, second);
        assertTrue(helper.hasManager());
        assertEquals(2, supplierCalls);
    }

    @Test
    void resetManagerWithoutManagerDoesNothing() {
        ensureInitialized();
        assertDoesNotThrow(helper::resetManager);
        assertFalse(helper.hasManager());
        assertEquals(0, supplierCalls);
    }

    // ---------------------------------------------------------------------
    // Close
    // ---------------------------------------------------------------------

    @Test
    void closeClosesAutoCloseableManagerAndDiscardsIt() {
        ensureInitialized();
        factory = CloseableManager::new;
        CloseableManager first = helper.getManager(CloseableManager.class);

        helper.close();

        assertEquals(1, first.closeCalls);
        assertFalse(helper.hasManager());
        assertTrue(helper.isInitialized());
    }

    @Test
    void closeSwallowsCloseFailure() {
        ensureInitialized();
        factory = FailingCloseManager::new;
        FailingCloseManager first = helper.getManager(FailingCloseManager.class);

        assertDoesNotThrow(helper::close);

        assertEquals(1, first.closeCalls);
        assertFalse(helper.hasManager());
    }

    @Test
    void closeDiscardsNonCloseableManager() {
        ensureInitialized();
        helper.getManager();

        assertDoesNotThrow(helper::close);

        assertFalse(helper.hasManager());
    }

    @Test
    void closeWithoutManagerDoesNothing() {
        ensureInitialized();
        assertDoesNotThrow(helper::close);
        assertFalse(helper.hasManager());
        assertEquals(0, supplierCalls);
    }

    @Test
    void closeTwiceClosesManagerOnce() {
        ensureInitialized();
        factory = CloseableManager::new;
        CloseableManager first = helper.getManager(CloseableManager.class);

        helper.close();
        helper.close();

        assertEquals(1, first.closeCalls);
    }

    @Test
    void getManagerAfterCloseCreatesNewInstance() {
        ensureInitialized();
        factory = CloseableManager::new;
        CloseableManager first = helper.getManager(CloseableManager.class);

        helper.close();
        CloseableManager second = helper.getManager(CloseableManager.class);

        assertNotSame(first, second);
        assertEquals(0, second.closeCalls);
        assertEquals(2, supplierCalls);
    }

    // ---------------------------------------------------------------------
    // Object contract
    // ---------------------------------------------------------------------

    @Test
    void toStringReflectsState() {
        ensureInitialized();
        assertEquals("EntityManagerHelper{initialized=true, hasManager=false}", helper.toString());

        helper.getManager();
        assertEquals("EntityManagerHelper{initialized=true, hasManager=true}", helper.toString());
    }

    @Test
    void equalsAndHashCode() {
        assertEquals(helper, EntityManagerHelper.getInstance());
        assertNotEquals(null, helper);
        assertNotEquals("EntityManagerHelper", helper);
        assertNotEquals(helper, new Object());

        assertEquals(Objects.hash(), helper.hashCode());
        assertEquals(helper.hashCode(), EntityManagerHelper.getInstance().hashCode());
    }
}
