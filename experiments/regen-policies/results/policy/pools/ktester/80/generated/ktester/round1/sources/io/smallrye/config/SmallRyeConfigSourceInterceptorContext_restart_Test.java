package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSourceInterceptorContext_restart_Test {

    @Mock
    ConfigSourceInterceptor interceptor;

    @Mock
    SmallRyeConfig config;

    @Mock
    ConfigSourceInterceptorContext chain;

    @Mock
    ConfigValue configValue;

    /**
     * Instance under test
     */
    SmallRyeConfigSourceInterceptorContext context;

    @BeforeEach
    void setupBeforeEach() {
        // Build the context with mocked dependencies
        context = new SmallRyeConfigSourceInterceptorContext(interceptor, null, config);
        // Stub the interceptor chain lookup – mark it as lenient so that tests which
        // never hit this stub (e.g., those that throw before the chain is consulted)
        // do not cause UnnecessaryStubbingException.
        lenient().when(config.interceptorChain()).thenReturn(chain);
        // Ensure a clean ThreadLocal before each test
        try {
            getThreadLocalHolder().remove();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the ThreadLocal to avoid cross‑test contamination
        try {
            getThreadLocalHolder().remove();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the ThreadLocal holding the RecursionCount for the class under test.
     */
    private static ThreadLocal<?> getThreadLocalHolder() throws Exception {
        Field holder = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        holder.setAccessible(true);
        return (ThreadLocal<?>) holder.get(null);
    }

    /**
     * Returns the RecursionCount instance currently stored for the calling thread.
     */
    private static Object getRecursionCount() throws Exception {
        ThreadLocal<?> holder = getThreadLocalHolder();
        return holder.get();
    }

    /**
     * Sets the recursion count for the current thread to the supplied value.
     */
    private static void setRecursionCount(int value) throws Exception {
        // creates a new instance if absent
        Object rc = getRecursionCount();
        Field countField = rc.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(rc, value);
    }

    /**
     * Returns the current value of the recursion count for the calling thread.
     */
    private static int getCurrentCount() throws Exception {
        Object rc = getRecursionCount();
        Field countField = rc.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        return countField.getInt(rc);
    }

    @Test
    void restartShouldDelegateToInterceptorChainProceed() {
        // given
        String name = "my.property";
        when(chain.proceed(name)).thenReturn(configValue);
        // when
        ConfigValue result = context.restart(name);
        // then
        assertSame(configValue, result, "restart must return the value from the interceptor chain");
        verify(chain, times(1)).proceed(name);
        // the ThreadLocal must have been cleared (count == 0)
        assertDoesNotThrow(() -> assertEquals(0, getCurrentCount(), "Recursion count should be reset to zero after a successful call"));
    }

    @Test
    void restartShouldResetRecursionCountBetweenCalls() {
        // given
        String name = "my.property";
        when(chain.proceed(name)).thenReturn(configValue);
        // first call – establishes normal behaviour
        ConfigValue first = context.restart(name);
        assertSame(configValue, first);
        // second call – recursion count must have been cleared, so no IllegalStateException
        ConfigValue second = context.restart(name);
        assertSame(configValue, second);
        verify(chain, times(2)).proceed(name);
    }

    @Test
    void restartShouldPropagateExceptionFromChain() {
        // given
        String name = "bad.property";
        RuntimeException boom = new RuntimeException("boom");
        when(chain.proceed(name)).thenThrow(boom);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.restart(name));
        assertSame(boom, thrown, "restart must propagate exceptions from the interceptor chain");
        verify(chain).proceed(name);
    }

    @Test
    void restartShouldLeaveThreadLocalWhenCountWasNonZero() throws Exception {
        // pre‑populate recursion count = 1
        setRecursionCount(1);
        String name = "some.property";
        when(chain.proceed(name)).thenReturn(configValue);
        // capture the original RecursionCount instance
        Object originalRc = getRecursionCount();
        // when
        ConfigValue result = context.restart(name);
        // then
        assertSame(configValue, result);
        verify(chain, times(1)).proceed(name);
        // after the call the count must be back to 1 and the same instance must remain
        assertEquals(1, getCurrentCount(), "Recursion count should be decremented back to the original value (1)");
        assertSame(originalRc, getRecursionCount(), "ThreadLocal entry must remain because count is non‑zero");
    }

    @Test
    void restartShouldThrowWhenRecursionLimitExceeded() throws Exception {
        // set count to the maximum allowed value (20)
        setRecursionCount(20);
        String name = "overflow.property";
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> context.restart(name), "Expected IllegalStateException when recursion limit is exceeded");
        assertEquals("Too many recursive interceptor actions", ise.getMessage());
        // verify that the interceptor chain was never consulted
        verifyNoInteractions(chain);
        // the ThreadLocal must still contain the count = 20 (increment never succeeded)
        assertEquals(20, getCurrentCount(), "Recursion count must remain unchanged after limit exception");
    }

    @Test
    void restartShouldPropagateExceptionFromChainAndCleanup() throws Exception {
        String name = "failing.property";
        RuntimeException boom = new RuntimeException("boom");
        when(chain.proceed(name)).thenThrow(boom);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.restart(name), "restart must re‑throw the exception from the interceptor chain");
        assertSame(boom, thrown);
        verify(chain).proceed(name);
        // after exception the ThreadLocal must be cleared (count == 0)
        assertEquals(0, getCurrentCount(), "Recursion count must be cleared even when the chain throws");
    }

    @Test
    void restartIsThreadLocalIsolatedBetweenThreads() throws Exception {
        // Thread‑2 will set its own recursion count to 5 and then wait
        CountDownLatch thread2Ready = new CountDownLatch(1);
        CountDownLatch thread2Continue = new CountDownLatch(1);
        Thread thread2 = new Thread(() -> {
            try {
                setRecursionCount(5);
                // signal that count is set
                thread2Ready.countDown();
                // wait until main thread finishes
                thread2Continue.await(5, TimeUnit.SECONDS);
                // after main thread finishes, verify its own count is still 5
                assertEquals(5, getCurrentCount(), "Thread‑2's recursion count must remain unchanged");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        thread2.start();
        // Ensure Thread‑2 has populated its ThreadLocal
        assertTrue(thread2Ready.await(5, TimeUnit.SECONDS), "Thread‑2 did not initialise in time");
        // In the main test thread (Thread‑1) the ThreadLocal is empty
        String name = "thread1.property";
        when(chain.proceed(name)).thenReturn(configValue);
        ConfigValue result = context.restart(name);
        assertSame(configValue, result);
        verify(chain).proceed(name);
        // After the call the main thread's ThreadLocal must be cleared
        assertEquals(0, getCurrentCount(), "Thread‑1's recursion count must be cleared after restart");
        // Allow Thread‑2 to finish its verification
        thread2Continue.countDown();
        thread2.join();
    }

    @Test
    void restartWithNullConfigShouldThrowNPEAndCleanup() throws Exception {
        // Build a context with a null SmallRyeConfig reference
        SmallRyeConfigSourceInterceptorContext nullConfigContext = new SmallRyeConfigSourceInterceptorContext(interceptor, null, null);
        // Ensure the ThreadLocal is clean before the call
        getThreadLocalHolder().remove();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> nullConfigContext.restart("any.property"), "Calling restart with a null config should throw NPE");
        // The NPE is expected because config is dereferenced; the exact message is not important
        assertNotNull(npe);
        // The finally block must still run, cleaning up the ThreadLocal
        assertEquals(0, getCurrentCount(), "Recursion count must be cleared even when config is null");
    }

    @Test
    void restartWithNullInterceptorChainShouldThrowNPEAndCleanup() throws Exception {
        // config.interceptorChain() returns null
        when(config.interceptorChain()).thenReturn(null);
        // Ensure clean ThreadLocal before the call
        getThreadLocalHolder().remove();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> context.restart("some.property"), "Calling restart when interceptorChain() returns null should throw NPE");
        assertNotNull(npe);
        verify(config).interceptorChain();
        // Finally block must have decremented and removed the count
        assertEquals(0, getCurrentCount(), "Recursion count must be cleared after NPE from null chain");
    }

    @Test
    void restartWithNullNameShouldPropagateChainExceptionAndCleanup() throws Exception {
        // Configure the chain to throw NPE when proceed(null) is called
        when(chain.proceed(null)).thenThrow(new NullPointerException("name is null"));
        // Ensure clean ThreadLocal before the call
        getThreadLocalHolder().remove();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> context.restart(null), "restart should propagate the exception thrown by the chain for a null name");
        assertEquals("name is null", npe.getMessage());
        verify(chain).proceed(null);
        // Finally block must have cleared the ThreadLocal
        assertEquals(0, getCurrentCount(), "Recursion count must be cleared after exception with null name");
    }
}
