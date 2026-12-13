package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.MatcherAssert;
import static org.hamcrest.Matchers.*;

import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code restart(String)} method of {@link SmallRyeConfigSourceInterceptorContext}.
 */
public class SmallRyeConfigSourceInterceptorContext_restart_2_SBTest {

    @Test
    public void testRestart() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the recursion‑count holder
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = Mockito.mock(SmallRyeConfigSourceInterceptorContext.RecursionCount.class);
        ThreadLocal<SmallRyeConfigSourceInterceptorContext.RecursionCount> rcHolder = new ThreadLocal<>();
        rcHolder.set(rc);

        // Mock the configuration and its interceptor chain
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        ConfigSourceInterceptorChain chain = Mockito.mock(ConfigSourceInterceptorChain.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);

        Mockito.when(config.interceptorChain()).thenReturn(chain);
        Mockito.when(chain.proceed("my.property")).thenReturn(expectedValue);

        // Mock the first interceptor and the next context (they are not used in this test)
        ConfigSourceInterceptor firstInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext nextContext = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Create the context under test using the public constructor
        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(firstInterceptor, nextContext, config);

        // Inject our ThreadLocal holder (the field is private, so we use reflection)
        Field holderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("recursionCountHolder");
        holderField.setAccessible(true);
        holderField.set(ctx, rcHolder);

        // ----- Act -----------------------------------------------------------
        ConfigValue actualValue = ctx.restart("my.property");

        // ----- Assert --------------------------------------------------------
        // The returned value must be the one produced by the interceptor chain
        assertSame("restart should return the ConfigValue from the interceptor chain",
                expectedValue, actualValue);

        // Verify the exact order of interactions: increment → proceed → decrement
        InOrder inOrder = Mockito.inOrder(rc, chain);
        inOrder.verify(rc).increment();
        inOrder.verify(chain).proceed("my.property");
        inOrder.verify(rc).decrement();

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(rc, chain, config);
    }
}
