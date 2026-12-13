package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext.RecursionCount;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@code restart(String)} method of {@link SmallRyeConfigSourceInterceptorContext}.
 */
public class SmallRyeConfigSourceInterceptorContext_restart_2_SBTest {

    @Test
    public void testRestart() throws Exception {
        // ----- Arrange ---------------------------------------------------------

        // Mock the value that the interceptor chain should return
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);

        // Mock the interceptor chain – it must return the expected value
        SmallRyeConfig.InterceptorChain mockChain = Mockito.mock(SmallRyeConfig.InterceptorChain.class);
        Mockito.when(mockChain.proceed("my.property")).thenReturn(expectedValue);

        // Mock the SmallRyeConfig – it must return the mocked interceptor chain
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(mockConfig.interceptorChain()).thenReturn(mockChain);

        // Mock the RecursionCount – we want to see that increment() and decrement()
        // are called and that decrement() returns true so the ThreadLocal is cleared.
        RecursionCount mockRc = Mockito.mock(RecursionCount.class);
        Mockito.doNothing().when(mockRc).increment();
        Mockito.when(mockRc.decrement()).thenReturn(true);

        // Create a ThreadLocal that returns the mocked RecursionCount and records
        // whether its remove() method has been invoked.
        final boolean[] removed = { false };
        ThreadLocal<RecursionCount> rcHolder = new ThreadLocal<RecursionCount>() {
            @Override
            public RecursionCount get() {
                return mockRc;
            }

            @Override
            public void remove() {
                removed[0] = true;
            }
        };

        // Mock the other constructor arguments – they are not used by restart()
        ConfigSourceInterceptor mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext mockParentContext = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Instantiate the class under test using the real constructor.
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(mockInterceptor, mockParentContext, mockConfig);

        // Use reflection to inject the mocked ThreadLocal (rcHolder) into the instance.
        java.lang.reflect.Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class
                .getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        rcHolderField.set(context, rcHolder);

        // ----- Act -------------------------------------------------------------

        ConfigValue actual = context.restart("my.property");

        // ----- Assert ----------------------------------------------------------

        // The returned value must be the one supplied by the mocked interceptor chain.
        assertThat(actual, is(sameInstance(expectedValue)));

        // Verify that the recursion count was incremented and then decremented.
        Mockito.verify(mockRc, Mockito.times(1)).increment();
        Mockito.verify(mockRc, Mockito.times(1)).decrement();

        // Because decrement() returned true, the ThreadLocal's remove() must have been called.
        assertTrue("ThreadLocal.remove() should have been invoked", removed[0]);
    }
}
