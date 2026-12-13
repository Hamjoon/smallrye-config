package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptorFactories(ConfigSourceInterceptorFactory[])}.
 */
public class SmallRyeConfigBuilder_withInterceptorFactories_23_SBTest {

    @Test
    public void testWithInterceptorFactories() {
        // -----------------------------------------------------------------
        // 1. Create a mock interceptor factory and a mock interceptor.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorFactory factory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);

        // The interceptor simply forwards the request to the next element in the chain.
        Mockito.when(interceptor.getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.anyString()))
                .thenAnswer(invocation -> {
                    ConfigSourceInterceptorContext ctx = invocation.getArgument(0);
                    String name = invocation.getArgument(1);
                    return ctx.proceed(name);
                });
        // Stub getConfigSources with the correct parameter type.
        Mockito.when(interceptor.getConfigSources(Mockito.any(ConfigSourceInterceptorContext.class)))
                .thenReturn(Collections.emptyList());

        // The factory returns the mock interceptor.
        Mockito.when(factory.getInterceptor(Mockito.any()))
                .thenReturn(interceptor);

        // -----------------------------------------------------------------
        // 2. Build a configuration using the builder and register the factory.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withInterceptorFactories(factory);

        SmallRyeConfig config = builder.build();

        // -----------------------------------------------------------------
        // 3. Trigger the interceptor chain by asking for a (non‑existent) key.
        //    The call is expected to go through the interceptor, even if the
        //    key is not present.
        // -----------------------------------------------------------------
        try {
            config.getValue("some.key", String.class);
        } catch (Exception ignored) {
            // The key may be missing – we only care that the interceptor was invoked.
        }

        // -----------------------------------------------------------------
        // 4. Verify that the factory was consulted and that the interceptor
        //    participated in the lookup.
        // -----------------------------------------------------------------
        Mockito.verify(factory, Mockito.atLeastOnce()).getInterceptor(Mockito.any());
        Mockito.verify(interceptor, Mockito.atLeastOnce())
                .getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.anyString());
    }
}
