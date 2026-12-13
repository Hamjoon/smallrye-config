package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#restart(String)}.
 */
public class SmallRyeConfigSourceInterceptorContext_restart_2_SBTest {

    @Test
    public void testRestart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ConfigValue that the interceptor chain will return
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);

        // mock the interceptor chain – it must return the expected ConfigValue
        ConfigSourceInterceptorContext chainMock = Mockito.mock(ConfigSourceInterceptorContext.class);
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

        // replace the private static ThreadLocal field inside SmallRyeConfigSourceInterceptorContext
        Field rcField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("recursionCount");
        rcField.setAccessible(true);
        rcField.set(null, rcHolder);

        // create the context under test – the package‑private constructor expects
        // (ConfigSourceInterceptor, ConfigSourceInterceptorContext, SmallRyeConfig)
        ConfigSourceInterceptor interceptorMock = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext delegateMock = Mockito.mock(ConfigSourceInterceptorContext.class);
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptorMock, delegateMock, configMock);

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
