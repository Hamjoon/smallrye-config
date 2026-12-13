package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class Expressions_isEnabled_Test {

    @Nested
    @DisplayName("Repeated calls stability")
    class RepeatedCallsStability {

        @Test
        @DisplayName("Multiple calls without touching ThreadLocal always return true")
        void multipleCallsDefaultTrue() {
            assertTrue(Expressions.isEnabled());
            assertTrue(Expressions.isEnabled());
            assertTrue(Expressions.isEnabled());
        }

        @Test
        @DisplayName("Multiple calls after setting false always return false")
        void multipleCallsAfterFalse() throws Exception {
            setEnable(Boolean.FALSE);
            assertFalse(Expressions.isEnabled());
            assertFalse(Expressions.isEnabled());
            assertFalse(Expressions.isEnabled());
        }
    }

    /**
     * Sets the ThreadLocal value for the current thread (may be {@code null}).
     */
    private static void setEnable(Boolean value) throws Exception {
        ThreadLocal<Boolean> tl = getThreadLocal();
        tl.set(value);
    }

    /**
     * Removes the ThreadLocal value for the current thread.
     */
    private static void removeEnable() throws Exception {
        ThreadLocal<Boolean> tl = getThreadLocal();
        tl.remove();
    }

    @Test
    @DisplayName("isEnabled() returns true when no thread‑local value is set")
    void defaultIsEnabled() {
        assertTrue(Expressions.isEnabled(), "When the thread‑local flag is not set, isEnabled() should return true");
    }

    @Test
    @DisplayName("withoutExpansion(Runnable) disables expansion only inside the runnable")
    void withoutExpansionRunnableDisablesOnlyInside() {
        // Outside the helper the flag must be true
        assertTrue(Expressions.isEnabled(), "Pre‑condition: expansion should be enabled");
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the flag must be false
            assertFalse(Expressions.isEnabled(), "Inside withoutExpansion the flag must be disabled");
        });
        // After the helper returns the flag must be restored to its original state
        assertTrue(Expressions.isEnabled(), "After withoutExpansion the flag must be restored to enabled");
    }

    @Test
    @DisplayName("withoutExpansion(Supplier) disables expansion only inside the supplier")
    void withoutExpansionSupplierDisablesOnlyInside() {
        // Outside the helper the flag must be true
        assertTrue(Expressions.isEnabled(), "Pre‑condition: expansion should be enabled");
        String result = Expressions.withoutExpansion(() -> {
            // Inside the supplier the flag must be false
            assertFalse(Expressions.isEnabled(), "Inside withoutExpansion the flag must be disabled");
            return "inner";
        });
        // Verify the supplier's return value is propagated correctly
        assertEquals("inner", result, "Supplier result must be returned unchanged");
        // After the helper returns the flag must be restored to its original state
        assertTrue(Expressions.isEnabled(), "After withoutExpansion the flag must be restored to enabled");
    }

    /**
     * Returns the {@code ThreadLocal<Boolean>} instance stored in {@link Expressions}.
     */
    @SuppressWarnings("unchecked")
    private static ThreadLocal<Boolean> getThreadLocal() throws Exception {
        Field f = Expressions.class.getDeclaredField("ENABLE");
        f.setAccessible(true);
        return (ThreadLocal<Boolean>) f.get(null);
    }

    @Test
    @DisplayName("Explicit true value set via reflection")
    void explicitTrueValue() throws Exception {
        setEnable(Boolean.TRUE);
        assertTrue(Expressions.isEnabled(), "When ENABLE is explicitly set to Boolean.TRUE, isEnabled() must return true");
    }

    @Test
    @DisplayName("Explicit false value set via reflection")
    void explicitFalseValue() throws Exception {
        setEnable(Boolean.FALSE);
        assertFalse(Expressions.isEnabled(), "When ENABLE is explicitly set to Boolean.FALSE, isEnabled() must return false");
    }

    @Test
    @DisplayName("ThreadLocal cleared after removal returns default true")
    void threadLocalClearedAfterRemoval() throws Exception {
        setEnable(Boolean.FALSE);
        // now remove the value
        removeEnable();
        assertTrue(Expressions.isEnabled(), "After ENABLE.remove() the method should fall back to the default true");
    }

    @Test
    @DisplayName("Thread isolation – main thread false, new thread default true")
    void threadIsolationDefaultTrueInNewThread() throws Exception {
        // Main thread sets false
        setEnable(Boolean.FALSE);
        assertFalse(Expressions.isEnabled(), "Main thread should see false after setting it");
        // New thread does NOT set anything
        Callable<Boolean> task = Expressions::isEnabled;
        ExecutorService exec = Executors.newSingleThreadExecutor();
        try {
            Future<Boolean> future = exec.submit(task);
            assertTrue(future.get(), "A fresh thread without a value must see the default true");
        } finally {
            exec.shutdownNow();
        }
    }

    @Test
    @DisplayName("Thread isolation – new thread sets false and sees false")
    void threadIsolationSetFalseInNewThread() throws Exception {
        Callable<Boolean> task = () -> {
            setEnable(Boolean.FALSE);
            return Expressions.isEnabled();
        };
        ExecutorService exec = Executors.newSingleThreadExecutor();
        try {
            Future<Boolean> future = exec.submit(task);
            assertFalse(future.get(), "Thread that sets ENABLE to false must see false");
        } finally {
            exec.shutdownNow();
        }
    }

    @Test
    @DisplayName("Toggle value within the same thread")
    void toggleValueWithinSameThread() throws Exception {
        // start with true
        setEnable(Boolean.TRUE);
        assertTrue(Expressions.isEnabled(), "Initially set to true");
        // switch to false
        setEnable(Boolean.FALSE);
        assertFalse(Expressions.isEnabled(), "After switching to false");
        // back to true
        setEnable(Boolean.TRUE);
        assertTrue(Expressions.isEnabled(), "After switching back to true");
    }

    @Test
    @DisplayName("Explicit null value is treated as default true")
    void explicitNullValue() throws Exception {
        // ThreadLocal.set(null) is allowed
        setEnable(null);
        assertTrue(Expressions.isEnabled(), "Explicit null should be interpreted as the default true");
    }

    @Test
    @DisplayName("Concurrent threads with mixed values")
    void concurrentThreadsWithMixedValues() throws Exception {
        // Prepare three callables, each representing a different scenario
        // never sets ENABLE
        Callable<Boolean> a = Expressions::isEnabled;
        Callable<Boolean> b = () -> {
            setEnable(Boolean.TRUE);
            return Expressions.isEnabled();
        };
        Callable<Boolean> c = () -> {
            setEnable(Boolean.FALSE);
            return Expressions.isEnabled();
        };
        ExecutorService exec = Executors.newFixedThreadPool(3);
        try {
            List<Future<Boolean>> futures = exec.invokeAll(List.of(a, b, c));
            List<Boolean> results = new ArrayList<>();
            for (Future<Boolean> f : futures) {
                results.add(f.get());
            }
            // Expected order corresponds to the order of submission
            assertTrue(results.get(0), "Thread‑A (no value) must see true");
            assertTrue(results.get(1), "Thread‑B (true) must see true");
            assertFalse(results.get(2), "Thread‑C (false) must see false");
        } finally {
            exec.shutdownNow();
        }
    }

    @Test
    @DisplayName("ThreadLocal removal after being set to true restores default true")
    void threadLocalRemovalAfterTrue() throws Exception {
        setEnable(Boolean.TRUE);
        // remove it
        removeEnable();
        assertTrue(Expressions.isEnabled(), "After removal the method should revert to default true");
    }

    @Test
    @DisplayName("ThreadLocal removal after being set to false restores default true")
    void threadLocalRemovalAfterFalse() throws Exception {
        setEnable(Boolean.FALSE);
        // remove it
        removeEnable();
        assertTrue(Expressions.isEnabled(), "After removal the method should revert to default true");
    }

    @ParameterizedTest(name = "isEnabled() returns {1} when ThreadLocal is set to {0}")
    @CsvSource({ "true, true", "false, false", "null, true" })
    @DisplayName("Parameterized test covering explicit true/false/null values")
    void parameterizedExplicitValues(String valueStr, boolean expected) throws Exception {
        Boolean value = "null".equals(valueStr) ? null : Boolean.valueOf(valueStr);
        setEnable(value);
        assertEquals(expected, Expressions.isEnabled(), () -> "With ENABLE set to " + value + " expected isEnabled() to be " + expected);
    }
}
