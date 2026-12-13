package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_interceptorChain_46_STest {

    @Test
    public void testInterceptorChain() {
        // Build a minimal SmallRyeConfig instance.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Obtain the interceptor chain context.
        ConfigSourceInterceptorContext chain = config.interceptorChain();

        // The chain must be non‑null and must be an instance of ConfigSourceInterceptorContext.
        assertNotNull("interceptorChain() must not return null", chain);
        assertTrue("interceptorChain() must return a ConfigSourceInterceptorContext",
                chain instanceof ConfigSourceInterceptorContext);

        // The returned context is *not* the config instance itself (the original test was wrong).
        // Verify that it is a distinct object.
        assertNotSame("interceptorChain() should return a distinct context object", config, chain);

        // As a functional check, invoking proceed on the returned context should behave
        // the same as invoking it directly on the config. With an empty configuration there
        // are no sources, so the result must be null for any key.
        assertNull("Proceeding with a non‑existent key on the chain should return null",
                chain.proceed("non.existent.key"));
        assertNull("Proceeding with a non‑existent key on the config should also return null",
                config.proceed("non.existent.key"));
    }
}
