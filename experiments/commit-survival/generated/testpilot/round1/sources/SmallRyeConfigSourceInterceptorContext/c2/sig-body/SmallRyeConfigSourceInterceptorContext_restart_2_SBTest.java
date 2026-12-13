package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#restart(String)}.
 */
public class SmallRyeConfigSourceInterceptorContext_restart_2_SBTest {

    @Test
    public void testRestart() {
        // ----- arrange -------------------------------------------------------
        // mock the ConfigValue that the interceptor chain will return
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);

        // mock the interceptor chain – it must return the expected ConfigValue
        SmallRyeConfig.InterceptorChain chainMock = Mockito.mock(SmallRyeConfig.InterceptorChain.class);
        Mockito.when(chainMock.proceed("my.property")).thenReturn(expectedValue);

        // mock the SmallRyeConfig – it must return the mocked chain
        SmallRyeConfig configMock = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configMock.interceptorChain()).thenReturn(chainMock);

        // mock the RecursionCount – we only care that increment() and decrement() are called
        SmallRyeConfigSourceInterceptorContext.RecursionCount rcMock =
                Mockito.mock(SmallRyeConfigSourceInterceptorContext.RecursionCount.class);

        // a ThreadLocal that always returns the mocked RecursionCount
        ThreadLocal<SmallRyeConfigSourceInterceptorContext.RecursionCount> rcHolder =
                new ThreadLocal<SmallRyeConfigSourceInterceptorContext.RecursionCount>() {
                    @Override
                    public SmallRyeConfigSourceInterceptorContext.RecursionCount get() {
                        return rcMock;
                    }
                };

        // create the context under test – the constructor used by the library is package‑private,
        // but it is accessible from the same package (io.smallrye.config)
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(configMock, rcHolder);

        // ----- act -----------------------------------------------------------
        ConfigValue actual = context.restart("my.property");

        // ----- assert --------------------------------------------------------
        // the returned value must be the one supplied by the interceptor chain
        assertThat(actual, is(sameInstance(expectedValue)));

        // verify that recursion count was incremented before proceeding
        Mockito.verify(rcMock, Mockito.times(1)).increment();

        // verify that the interceptor chain was asked to proceed with the exact name
        Mockito.verify(chainMock, Mockito.times(1)).proceed("my.property");

        // verify that recursion count was decremented after proceeding (in finally block)
        Mockito.verify(rcMock, Mockito.times(1)).decrement();
    }
}
