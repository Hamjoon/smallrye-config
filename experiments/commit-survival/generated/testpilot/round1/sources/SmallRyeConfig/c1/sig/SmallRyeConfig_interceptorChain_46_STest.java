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

        // The interceptorChain() method is expected to return the config itself,
        // because SmallRyeConfig implements ConfigSourceInterceptorContext.
        ConfigSourceInterceptorContext chain = config.interceptorChain();

        // Verify that the returned context is the same instance as the config.
        assertSame("interceptorChain() should return the config instance itself", config, chain);

        // As a secondary check, invoking proceed on the returned context should behave
        // like invoking it directly on the config. With an empty configuration there
        // are no sources, so the result must be null.
        assertNull("Proceeding with a non‑existent key should return null", chain.proceed("non.existent.key"));
    }
}
