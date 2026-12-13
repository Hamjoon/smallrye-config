package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfig_interceptorChain_46_STest {

    @Test
    public void testInterceptorChain() {
        // Capture the order in which interceptors are invoked
        List<String> invocationOrder = new ArrayList<>();

        // High‑priority interceptor (should be called first)
        ConfigSourceInterceptor highPriority = (context, name) -> {
            invocationOrder.add("high");
            // Continue the chain
            return context.proceed(name);
        };

        // Low‑priority interceptor (should be called after the high‑priority one)
        ConfigSourceInterceptor lowPriority = (context, name) -> {
            invocationOrder.add("low");
            return context.proceed(name);
        };

        // Build a SmallRyeConfig with the two interceptors, assigning explicit priorities
        SmallRyeConfigBuilder.InterceptorWithPriority high = new SmallRyeConfigBuilder.InterceptorWithPriority(highPriority)
                .withPriority(200);
        SmallRyeConfigBuilder.InterceptorWithPriority low = new SmallRyeConfigBuilder.InterceptorWithPriority(lowPriority)
                .withPriority(100);

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withInterceptors(high, low)
                .build();

        // Obtain the interceptor chain and trigger it
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull("interceptorChain() must not return null", chain);
        // The actual value is irrelevant for this test; we just want the chain to run
        chain.proceed("some.key");

        // Verify that the interceptors were invoked in priority order (high before low)
        assertEquals("Interceptors were not invoked in the expected order",
                List.of("high", "low"), invocationOrder);
    }
}
