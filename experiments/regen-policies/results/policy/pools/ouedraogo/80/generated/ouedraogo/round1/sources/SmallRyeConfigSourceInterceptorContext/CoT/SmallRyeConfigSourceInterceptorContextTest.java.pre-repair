package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link SmallRyeConfigSourceInterceptorContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal delegation behaviour of {@code proceed}, {@code iterateNames} and {@code restart}</li>
 *   <li>Recursion‑count handling (increment, decrement, thread‑local clean‑up)</li>
 *   <li>Edge case where the recursion limit (20) is exceeded</li>
 * </ul>
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    private ConfigSourceInterceptor mockInterceptor;
    private ConfigSourceInterceptorContext mockNextContext;
    private SmallRyeConfig mockConfig;
    private SmallRyeConfigSourceInterceptorContext context;

    private static final String TEST_NAME = "my.property";

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Mockito mocks for the collaborators
        mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        mockNextContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        mockConfig = Mockito.mock(SmallRyeConfig.class);

        // Build the context under test
        context = new SmallRyeConfigSourceInterceptorContext(mockInterceptor, mockNextContext, mockConfig);
    }

    @After
    public void tearDown() throws Exception {
        // Ensure the thread‑local recursion counter does not leak between tests
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        rcHolder.remove();
    }

    /**
     * Verify that {@code proceed(String)} simply delegates to the interceptor's {@code getValue}
     * method and returns the value supplied by the interceptor.
     */
    @Test
    public void testProceedDelegatesToInterceptor() {
        ConfigValue expected = ConfigValue.builder()
                .withName(TEST_NAME)
                .withValue("value")
                .build();

        Mockito.when(mockInterceptor.getValue(mockNextContext, TEST_NAME)).thenReturn(expected);

        ConfigValue actual = context.proceed(TEST_NAME);

        assertSame("Proceed should return the ConfigValue from the interceptor", expected, actual);
        Mockito.verify(mockInterceptor, Mockito.times(1)).getValue(mockNextContext, TEST_NAME);
    }

    /**
     * Verify that {@code iterateNames()} delegates to {@code interceptor.iterateNames(next)}.
     */
    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        List<String> names = List.of("a", "b", "c");
        Iterator<String> iterator = names.iterator();

        Mockito.when(mockInterceptor.iterateNames(mockNextContext)).thenReturn(iterator);

        Iterator<String> result = context.iterateNames();

        assertSame("iterateNames should return the iterator supplied by the interceptor", iterator, result);
        Mockito.verify(mockInterceptor, Mockito.times(1)).iterateNames(mockNextContext);
    }

    /**
     * Verify that {@code restart(String)} increments the recursion counter, calls the
     * config's interceptor chain, and finally decrements the counter, cleaning the thread‑local.
     */
    @Test
    public void testRestartDelegatesAndCleansRecursionCount() throws Exception {
        // Mock the interceptor chain inside SmallRyeConfig
        ConfigSourceInterceptorContext mockChainContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = ConfigValue.builder()
                .withName(TEST_NAME)
                .withValue("restarted")
                .build();

        // The chain object returned by config.interceptorChain()
        ConfigSourceInterceptorContext chain = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(chain.proceed(TEST_NAME)).thenReturn(expected);
        // We need a wrapper object that has a method interceptorChain() returning the chain.
        // Since SmallRyeConfig does not expose such a method in the provided API, we mock it via reflection.
        // Mockito can mock the concrete class and stub the method.
        Mockito.when(mockConfig.interceptorChain()).thenReturn(chain);

        ConfigValue actual = context.restart(TEST_NAME);

        assertSame("restart should return the ConfigValue from the interceptor chain", expected, actual);
        Mockito.verify(chain, Mockito.times(1)).proceed(TEST_NAME);

        // Verify that the recursion counter is back to zero (i.e. the ThreadLocal was removed)
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        Object rc = rcHolder.get(); // a new RecursionCount instance
        Field countField = rc.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        int count = (int) countField.get(rc);
        assertEquals("Recursion count must be reset to zero after restart", 0, count);
    }

    /**
     * Verify that the recursion counter enforces the hard limit of 20 nested calls.
     * The 21st call to {@code restart} must throw {@link IllegalStateException}.
     */
    @Test
    public void testRecursionCountLimitExceeded() throws Exception {
        // Prepare a chain that simply returns a dummy ConfigValue
        ConfigSourceInterceptorContext chain = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue dummy = ConfigValue.builder()
                .withName(TEST_NAME)
                .withValue("dummy")
                .build();
        Mockito.when(chain.proceed(Mockito.anyString())).thenReturn(dummy);
        Mockito.when(mockConfig.interceptorChain()).thenReturn(chain);

        // Call restart 20 times – should succeed
        for (int i = 0; i < 20; i++) {
            ConfigValue cv = context.restart(TEST_NAME);
            assertSame("Each restart should return the dummy ConfigValue", dummy, cv);
        }

        // The 21st call must fail
        thrown.expect(IllegalStateException.class);
        thrown.expectMessage("Too many recursive interceptor actions");
        context.restart(TEST_NAME);
    }

    /**
     * Direct unit test for the inner {@code RecursionCount} class.
     * Checks increment, limit enforcement and correct decrement return value.
     */
    @Test
    public void testRecursionCountBehaviour() throws Exception {
        // Access the private static inner class
        Class<?> rcClass = Class.forName("io.smallrye.config.SmallRyeConfigSourceInterceptorContext$RecursionCount");
        Object rcInstance = rcClass.getDeclaredConstructor().newInstance();

        // Increment up to the limit (20)
        for (int i = 0; i < 20; i++) {
            rcClass.getMethod("increment").invoke(rcInstance);
        }

        // Next increment should throw IllegalStateException
        thrown.expect(IllegalStateException.class);
        thrown.expectMessage("Too many recursive interceptor actions");
        rcClass.getMethod("increment").invoke(rcInstance);
    }

    /**
     * Verify that {@code decrement()} returns true only when the counter reaches zero.
     */
    @Test
    public void testRecursionCountDecrementReturnValue() throws Exception {
        Class<?> rcClass = Class.forName("io.smallrye.config.SmallRyeConfigSourceInterceptorContext$RecursionCount");
        Object rcInstance = rcClass.getDeclaredConstructor().newInstance();

        // Increment once
        rcClass.getMethod("increment").invoke(rcInstance);

        // First decrement should bring count to zero and return true
        boolean result = (boolean) rcClass.getMethod("decrement").invoke(rcInstance);
        assertTrue("decrement should return true when count reaches zero", result);
    }
}
