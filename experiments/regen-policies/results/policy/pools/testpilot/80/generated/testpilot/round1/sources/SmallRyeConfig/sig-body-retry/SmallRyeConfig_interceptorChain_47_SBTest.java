package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfig_interceptorChain_47_SBTest {

    @Test
    public void testInterceptorChain() throws Exception {
        // Create two mock interceptors with different priorities
        ConfigSourceInterceptor highPriority = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptor lowPriority = Mockito.mock(ConfigSourceInterceptor.class);

        // Build a SmallRyeConfig instance adding the interceptors with explicit priorities
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addInterceptor(highPriority, 200)   // higher priority
                .addInterceptor(lowPriority, 100)    // lower priority
                .build();

        // Obtain the interceptor chain from the config
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull("Interceptor chain must not be null", chain);

        // The concrete implementation of the chain is package‑private; use reflection to inspect its internal list
        Field interceptorsField = chain.getClass().getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptor> interceptors = (List<ConfigSourceInterceptor>) interceptorsField.get(chain);

        // Verify that both interceptors are present and ordered by priority (higher first)
        assertEquals("There should be exactly two interceptors in the chain", 2, interceptors.size());
        assertSame("High‑priority interceptor should be first in the chain", highPriority, interceptors.get(0));
        assertSame("Low‑priority interceptor should be second in the chain", lowPriority, interceptors.get(1));
    }
}
