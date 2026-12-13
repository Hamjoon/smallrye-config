package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_interceptorChain_46_SBTest {

    @Test
    public void testInterceptorChain() {
        // A simple interceptor that returns a ConfigValue for a known key
        ConfigSourceInterceptor testInterceptor = (context, name) -> {
            if ("test.prop".equals(name)) {
                return ConfigValue.builder()
                        .withName(name)
                        .withValue("intercepted")
                        .withConfigSourceName("testInterceptor")
                        .build();
            }
            // otherwise continue the chain
            return context.proceed(name);
        };

        // Build a SmallRyeConfig that contains only the above interceptor
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // No default sources – we only want the interceptor to supply the value
                .addDefaultSources(false)
                .addDiscoveredSources(false)
                .addDiscoveredConverters(false)
                // Register the interceptor with a high priority so it is first in the chain
                .withInterceptors(new SmallRyeConfigBuilder.InterceptorWithPriority(testInterceptor, 100))
                .build();

        // Obtain the interceptor chain from the config
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull("interceptorChain() must not return null", chain);

        // The chain should honour the interceptor we added – asking for the known key must return the intercepted value
        ConfigValue intercepted = chain.proceed("test.prop");
        assertNotNull("The interceptor should have produced a ConfigValue", intercepted);
        assertEquals("intercepted", intercepted.getValue());

        // A key that the interceptor does not handle should result in null (no config sources are present)
        ConfigValue missing = chain.proceed("unknown.prop");
        assertNull("No ConfigValue should be produced for an unknown key", missing);
    }
}
