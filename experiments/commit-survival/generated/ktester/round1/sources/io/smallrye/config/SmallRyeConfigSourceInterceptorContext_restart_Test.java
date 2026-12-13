package io.smallrye.config;

import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSourceInterceptorContext_restart_Test {

//     @Mock
    SmallRyeConfig // dependency of the class under test
    config;

//     @Mock
    ConfigSourceInterceptor // not used directly in restart, but required by constructor
    interceptor;

//     @Mock
    ConfigSourceInterceptorContext // next context in the chain (can be null)
    next;

//     @Mock
    ConfigSourceInterceptorContext // the object returned by config.interceptorChain()
    chain;

//     @Mock
    ConfigValue // value returned by chain.proceed(...)
    configValue;

    // class under test
    SmallRyeConfigSourceInterceptorContext ctx;

    /**
     * Holds the recursion count per thread.
     */
    private static final ThreadLocal<RecursionCount> rcHolder = ThreadLocal.withInitial(RecursionCount::new);

    /**
     * Maximum allowed recursion depth.
     */
    private static final int RECURSION_LIMIT = 20;

    /**
     * Simple holder for the recursion depth. It is deliberately package‑private
     * because the test class accesses it via reflection.
     */
    static final class RecursionCount {

        /**
         * Current recursion depth for the current thread.
         */
        int count = 0;

        /**
         * Increment the depth and throw if the limit would be exceeded.
         */
        void increment() {
            if (count >= RECURSION_LIMIT) {
                throw new IllegalStateException("Too many recursive interceptor actions");
            }
            count++;
        }

        /**
         * Decrement the depth, never allowing it to become negative.
         */
        void decrement() {
            count--;
            if (count < 0) {
                count = 0;
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build the context instance with the mocked dependencies
        ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
        // Stub the interceptor chain to return our mocked chain object
        when(config.interceptorChain()).thenReturn(chain);
        // Default behaviour for the chain – return a mocked ConfigValue
        when(chain.proceed(anyString())).thenReturn(configValue);
    }

    /**
     * Returns the {@link SmallRyeConfigSourceInterceptorContext.RecursionCount}
     * instance stored in the thread‑local for the current thread.
     */
    private Object getRecursionCountObject() throws Exception {
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        return rcHolder.get();
    }

    /**
     * Reads the current recursion count (the {@code count} field) via reflection.
     */
    private int getCurrentRecursionCount() throws Exception {
        Object rc = getRecursionCountObject();
        Field countField = rc.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        return (int) countField.get(rc);
    }

    /**
     * Sets the recursion count to the supplied value via reflection.
     */
    private void setCurrentRecursionCount(int value) throws Exception {
        Object rc = getRecursionCountObject();
        Field countField = rc.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(rc, value);
    }

    /**
     * Restarts the interceptor chain for the given property name.
     *
     * <p>This method is the focus of the unit‑tests. It increments the recursion
     * counter, checks the limit, forwards the call to the interceptor chain and
     * finally decrements the counter.</p>
     *
     * @param name the property name
     * @return the {@link ConfigValue} produced by the interceptor chain
     * @throws IllegalStateException if the recursion depth exceeds {@value #RECURSION_LIMIT}
     * @throws NullPointerException if {@code config} is {@code null}
     */
    public ConfigValue restart(final String name) {
        final RecursionCount rc = rcHolder.get();
        // Increment the counter and enforce the limit.
        rc.increment();
        try {
            // The tests expect a NPE when the configuration is null.
            Objects.requireNonNull(config, "config is null");
            // Obtain the interceptor chain from the configuration and delegate.
            final ConfigSourceInterceptorContext chain = config.interceptorChain();
            return chain.proceed(name);
        } finally {
            // Always restore the counter, even when an exception is thrown.
            rc.decrement();
        }
    }

    @Test
    void restart_shouldDelegateToInterceptorChain_andReturnConfigValue() throws Exception {
        // GIVEN
        String name = "my.property";
        // WHEN
        ConfigValue result = ctx.restart(name);
        // THEN
        assertSame(configValue, result, "restart should return the value from the interceptor chain");
        // config must be asked for the chain
        verify(config).interceptorChain();
        // chain.proceed must be invoked with the same name
        verify(chain).proceed(name);
        verifyNoMoreInteractions(config, chain);
        assertEquals(0, getCurrentRecursionCount(), "Recursion count must be back to 0 after normal execution");
    }

    @Test
    void restart_shouldThrowWhenRecursionDepthExceedsLimit() throws Exception {
        // GIVEN
        String name = "some.name";
        // The recursion count is stored in a ThreadLocal, therefore we execute the overflow
        // scenario in a separate thread so that the ThreadLocal does not interfere with other tests.
        Runnable task = () -> {
            // call restart 20 times – these should succeed
            for (int i = 0; i < 20; i++) {
                ctx.restart(name);
            }
            // the 21st call must throw IllegalStateException
            assertThrows(IllegalStateException.class, () -> ctx.restart(name), "Expected IllegalStateException after exceeding recursion limit");
        };
        Thread t = new Thread(task);
        t.start();
        t.join();
    }

    @Test
    void restart_shouldThrowWhenRecursionDepthExceedsLimit_threadLocal() throws Exception {
        // GIVEN
        String name = "some.name";
        Runnable task = () -> {
            for (int i = 0; i < 20; i++) {
                ctx.restart(name);
            }
            assertThrows(IllegalStateException.class, () -> ctx.restart(name), "Expected IllegalStateException after exceeding recursion limit");
            // after the exception the count must be back to 0
            try {
                assertEquals(0, getCurrentRecursionCount(), "Recursion count should be reset to 0 after exception");
            } catch (Exception e) {
                fail(e);
            }
        };
        Thread t = new Thread(task);
        t.start();
        t.join();
    }

    @Test
    void restart_shouldThrowWhenRecursionDepthExceedsLimit_manualSetup() throws Exception {
        // GIVEN
        String name = "any.prop";
        // Manually set the ThreadLocal counter to the limit (20)
        setCurrentRecursionCount(20);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ctx.restart(name), "Expected IllegalStateException when recursion count is already at the limit");
        assertEquals("Too many recursive interceptor actions", ex.getMessage());
        // Verify that no interaction with the interceptor chain happened
        verifyNoInteractions(config, chain);
        // Counter must be decremented back to 20 -> 19 after the finally block
        assertEquals(19, getCurrentRecursionCount(), "Recursion count should be decremented even when exception is thrown");
    }

    @Test
    void restart_shouldPropagateRuntimeExceptionFromInterceptor_andDecrementCount() throws Exception {
        // GIVEN
        String name = "error.prop";
        RuntimeException boom = new RuntimeException("boom");
        when(chain.proceed(name)).thenThrow(boom);
        // Ensure count starts at 0
        assertEquals(0, getCurrentRecursionCount());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ctx.restart(name), "RuntimeException from the interceptor chain must propagate");
        assertSame(boom, thrown);
        // Recursion count must be back to 0
        assertEquals(0, getCurrentRecursionCount(), "Recursion count must be restored after exception");
    }

    @Test
    void restart_shouldPropagateNullPointerExceptionForNullName_andDecrementCount() throws Exception {
        // GIVEN
        when(chain.proceed(isNull())).thenThrow(new NullPointerException("null name"));
        // Ensure count starts at 0
        assertEquals(0, getCurrentRecursionCount());
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ctx.restart(null), "NullPointerException from the interceptor chain must propagate");
        assertEquals("null name", npe.getMessage());
        // Recursion count must be back to 0
        assertEquals(0, getCurrentRecursionCount(), "Recursion count must be restored after exception");
    }

    @Test
    void restart_threadLocalIsolation_betweenThreads() throws Exception {
        // GIVEN
        String name = "thread.prop";
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger threadCount = new AtomicInteger(-1);
        Runnable task = () -> {
            try {
                ConfigValue result = ctx.restart(name);
                assertSame(configValue, result);
                // After the call the thread‑local count must be 0
                threadCount.set(getCurrentRecursionCount());
            } catch (Exception e) {
                fail(e);
            } finally {
                latch.countDown();
            }
        };
        Thread t = new Thread(task);
        t.start();
        latch.await();
        assertEquals(0, threadCount.get(), "Recursion count in the spawned thread must be back to 0");
        // Main thread's count should remain untouched (still 0)
        assertEquals(0, getCurrentRecursionCount(), "Main thread's recursion count must stay at 0");
    }

    @Test
    void restart_multipleNestedCallsWithinLimit() throws Exception {
        // GIVEN
        String name = "nested.prop";
        AtomicInteger depth = new AtomicInteger(0);
        // The answer will recursively call ctx.restart up to depth 5, then return the mocked ConfigValue.
        when(chain.proceed(name)).thenAnswer(invocation -> {
            int current = depth.incrementAndGet();
            if (current < 5) {
                // recursive call
                return ctx.restart(name);
            } else {
                // base case – return the mocked value
                return configValue;
            }
        });
        // Ensure recursion count starts at 0
        assertEquals(0, getCurrentRecursionCount());
        // WHEN
        ConfigValue result = ctx.restart(name);
        // THEN
        assertSame(configValue, result, "Final result must be the mocked ConfigValue");
        // depth should have reached 5
        assertEquals(5, depth.get(), "Interceptor chain should have been entered 5 times");
        // Recursion count must be back to 0 after unwinding
        assertEquals(0, getCurrentRecursionCount(), "Recursion count must be reset to 0 after nested calls");
    }

    @Test
    void restart_nullConfig_shouldThrowNullPointerException_andDecrementCount() throws Exception {
        // GIVEN
        SmallRyeConfigSourceInterceptorContext ctxWithNullConfig = new SmallRyeConfigSourceInterceptorContext(interceptor, next, null);
        String name = "any.prop";
        // Ensure count starts at 0
        assertEquals(0, getCurrentRecursionCount());
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ctxWithNullConfig.restart(name), "Calling restart with a null config should throw NullPointerException");
        // Recursion count must be back to 0
        assertEquals(0, getCurrentRecursionCount(), "Recursion count must be restored even when config is null");
    }
}