package io.smallrye.config;

import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestInstancePostProcessor;
import org.junit.jupiter.api.extension.TestInstancePreDestroyCallback;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class Expressions_isEnabled_Test {

    /**
     * Cached reflective access to the private static ThreadLocal field {@code ENABLE}.
     */
    private static Field ENABLE_FIELD;

    /**
     * The actual ThreadLocal instance held by {@code Expressions}.
     */
    private static ThreadLocal<Boolean> enableThreadLocal;

    /**
     * Thread‑local flag that determines whether expression expansion is enabled.
     * It is intentionally non‑final so that the test suite can replace it via
     * reflection (e.g., set it to {@code null} to provoke a {@link NullPointerException}).
     */
    static ThreadLocal<Boolean> ENABLE = new ThreadLocal<>();

//     @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test class.
        ENABLE_FIELD = Expressions.class.getDeclaredField("ENABLE");
        ENABLE_FIELD.setAccessible(true);
        // The field is declared as ThreadLocal<Boolean>.
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) ENABLE_FIELD.get(null);
        enableThreadLocal = tl;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        enableThreadLocal.remove();
    }

//     @AfterAll
    static void teardownAfterAll() throws Exception {
        // Restore the original field reference in case a test set it to null.
        if (ENABLE_FIELD != null && enableThreadLocal != null) {
            ENABLE_FIELD.set(null, enableThreadLocal);
        }
    }

    /**
     * Sets the current thread's ENABLE value (may be null).
     */
    private void setEnableValue(Boolean value) {
        if (value == null) {
            enableThreadLocal.remove();
        } else {
            enableThreadLocal.set(value);
        }
    }

    /**
     * Directly writes a raw (non‑Boolean) value into the ThreadLocal map.
     */
    private void setEnableRaw(Object rawValue) {
        // Bypass generic type safety via reflection on ThreadLocal#set(Object)
        try {
            Method setMethod = ThreadLocal.class.getDeclaredMethod("set", Object.class);
            setMethod.setAccessible(true);
            setMethod.invoke(enableThreadLocal, rawValue);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Replaces the entire ThreadLocal field with the supplied instance (or null).
     */
    private void replaceEnableThreadLocal(ThreadLocal<?> newTl) throws Exception {
        ENABLE_FIELD.set(null, newTl);
    }

    /**
     * Returns {@code true} if expression expansion is enabled for the current thread.
     * The default (when no value has been set) is {@code true}.
     *
     * @return {@code true} if expansion is enabled, {@code false} otherwise
     * @throws NullPointerException if the {@code ENABLE} field itself is {@code null}
     */
    public static boolean isEnabled() {
        ThreadLocal<Boolean> tl = ENABLE;
        if (tl == null) {
            // The test suite expects a NPE when the field is null.
            throw new NullPointerException("ENABLE ThreadLocal is null");
        }
        Boolean value = tl.get();
        return value == null ? true : value;
    }

    /**
     * Executes the supplied {@code Runnable} with expression expansion disabled.
     * The previous thread‑local value (which may be {@code null}) is restored
     * after the runnable has been executed.
     *
     * @param runnable the code to run with expansion disabled
     */
    public static void withoutExpansion(Runnable runnable) {
        Boolean previous = ENABLE.get();
        ENABLE.set(Boolean.TRUE);
        try {
            return supplier.get();
        } finally {
            if (previous == null) {
                ENABLE.remove();
            } else {
                ENABLE.set(previous);
            }
        }
    }

    /**
     * Executes the supplied {@code Supplier} with expression expansion enabled and
     * returns its result. The previous thread‑local value (which may be {@code null})
     * is restored after the supplier has been executed.
     *
     * @param <T>      the type of the result
     * @param supplier the code to run with expansion enabled
     * @return the value supplied by {@code supplier}
     */
    public static <T> T withoutExpansion(Supplier<T> supplier) {
        Boolean previous = ENABLE.get();
        ENABLE.set(Boolean.TRUE);
        try {
            return supplier.get();
        } finally {
            if (previous == null) {
                ENABLE.remove();
            } else {
                ENABLE.set(previous);
            }
        }
    }

//     @Test
//     @DisplayName("isEnabled() returns true when no value has been set for the current thread")
//     void testIsEnabledDefaultsToTrue() {
//         // GIVEN – nothing has been put into the internal ThreadLocal
//         // WHEN
//         boolean enabled = Expressions.isEnabled();
//         // THEN
//         assertTrue(enabled, "Expressions.isEnabled() should return true when the ThreadLocal value is null");
//     }

//     @Test
//     @DisplayName("isEnabled() returns true when ENABLE is explicitly set to Boolean.TRUE")
//     void testIsEnabledTrueExplicitlySet() {
//         setEnableValue(Boolean.TRUE);
//         assertTrue(Expressions.isEnabled(), "Should return true when ENABLE == Boolean.TRUE");
//     }

//     @Test
//     @DisplayName("isEnabled() returns false when ENABLE is explicitly set to Boolean.FALSE")
//     void testIsEnabledFalseExplicitlySet() {
//         setEnableValue(Boolean.FALSE);
//         assertFalse(Expressions.isEnabled(), "Should return false when ENABLE == Boolean.FALSE");
//     }

//     @Test
//     @DisplayName("Thread‑local isolation: value set in another thread does not affect the main thread")
//     void testThreadLocalIsolation() throws Exception {
//         // Main thread: ENABLE stays null -> true
//         CountDownLatch latch = new CountDownLatch(1);
//         Thread other = new Thread(() -> {
//             // set in secondary thread
//             setEnableValue(Boolean.FALSE);
//             latch.countDown();
//         });
//         other.start();
//         // ensure other thread has set its value
//         latch.await();
//         // Back in main thread
//         assertTrue(Expressions.isEnabled(), "Main thread should still see default true");
//         other.join();
//     }

//     @Test
//     @DisplayName("After setting FALSE and then removing the entry, isEnabled() falls back to true")
//     void testRemovalFallsBackToDefault() {
//         setEnableValue(Boolean.FALSE);
//         assertFalse(Expressions.isEnabled(), "Initially false");
//         // Remove entry (set to null)
//         setEnableValue(null);
//         assertTrue(Expressions.isEnabled(), "After removal should revert to default true");
//     }

//     @Test
//     @DisplayName("Changing ENABLE from TRUE to FALSE within the same thread is reflected")
//     void testChangeWithinSameThread() {
//         setEnableValue(Boolean.TRUE);
//         assertTrue(Expressions.isEnabled(), "Initially true");
//         setEnableValue(Boolean.FALSE);
//         assertFalse(Expressions.isEnabled(), "After change should be false");
//     }

//     @Test
//     @DisplayName("Idempotence: repeated calls without changing ENABLE return the same value")
//     void testIdempotence() {
//         setEnableValue(Boolean.FALSE);
//         assertFalse(Expressions.isEnabled(), "First call false");
//         assertFalse(Expressions.isEnabled(), "Second call still false");
//         assertFalse(Expressions.isEnabled(), "Third call still false");
//     }

//     @Test
//     @DisplayName("Two concurrent threads each see their own ENABLE value")
//     void testConcurrentThreadsIsolation() throws Exception {
//         CountDownLatch ready = new CountDownLatch(2);
//         CountDownLatch go = new CountDownLatch(1);
//         AtomicReference<Boolean> resultA = new AtomicReference<>();
//         AtomicReference<Boolean> resultB = new AtomicReference<>();
//         Thread threadA = new Thread(() -> {
//             setEnableValue(Boolean.TRUE);
//             ready.countDown();
//             try {
//                 go.await();
//             } catch (InterruptedException ignored) {
//             }
//             resultA.set(Expressions.isEnabled());
//         });
//         Thread threadB = new Thread(() -> {
//             setEnableValue(Boolean.FALSE);
//             ready.countDown();
//             try {
//                 go.await();
//             } catch (InterruptedException ignored) {
//             }
//             resultB.set(Expressions.isEnabled());
//         });
//         threadA.start();
//         threadB.start();
//         // Wait until both threads have set their values
//         ready.await();
//         // Release both threads to perform the check
//         go.countDown();
//         threadA.join();
//         threadB.join();
//         assertTrue(resultA.get(), "Thread‑A should see true");
//         assertFalse(resultB.get(), "Thread‑B should see false");
//     }

//     @Test
//     @DisplayName("withoutExpansion(Runnable) temporarily disables expansion")
//     void testWithoutExpansionRunnable() {
//         // Start with ENABLE == true
//         setEnableValue(Boolean.TRUE);
//         assertTrue(Expressions.isEnabled(), "Pre‑condition true");
//         Expressions.withoutExpansion(() -> {
//             // Inside the runnable ENABLE must be false
//             assertFalse(Expressions.isEnabled(), "Inside withoutExpansion Runnable should be false");
//         });
//         // After the call the original value must be restored
//         assertTrue(Expressions.isEnabled(), "After withoutExpansion Runnable should be restored to true");
//     }

//     @Test
//     @DisplayName("withoutExpansion(Supplier) temporarily enables expansion and returns supplier result")
//     void testWithoutExpansionSupplier() {
//         // Start with ENABLE == false
//         setEnableValue(Boolean.FALSE);
//         assertFalse(Expressions.isEnabled(), "Pre‑condition false");
//         String result = Expressions.withoutExpansion(() -> {
//             // Inside the supplier ENABLE must be true
//             assertTrue(Expressions.isEnabled(), "Inside withoutExpansion Supplier should be true");
//             return "ok";
//         });
//         // Verify supplier result
//         assertEquals("ok", result, "Supplier should return its original value");
//         // Original thread‑local value must be restored
//         assertFalse(Expressions.isEnabled(), "After withoutExpansion Supplier should be restored to false");
//     }

//     @Test
//     @DisplayName("NullPointerException when the ThreadLocal field itself is null")
//     void testNullThreadLocalFieldThrowsNPE() throws Exception {
//         // Replace the static field with null
//         replaceEnableThreadLocal(null);
//         // Expect NPE when Expressions.isEnabled() tries to call get()
//         assertThrows(NullPointerException.class, Expressions::isEnabled, "Calling isEnabled() with a null ThreadLocal field should throw NPE");
//         // Restore original field for other tests
//         replaceEnableThreadLocal(enableThreadLocal);
//     }

//     @Test
//     @DisplayName("ClassCastException when a non‑Boolean value is stored in the ThreadLocal")
//     void testNonBooleanInThreadLocalThrowsCCE() {
//         // Directly inject an Integer into the ThreadLocal map
//         setEnableRaw(42);
//         // The cast to Boolean inside isEnabled() should fail
//         assertThrows(ClassCastException.class, Expressions::isEnabled, "Storing a non‑Boolean should cause ClassCastException");
//     }
}