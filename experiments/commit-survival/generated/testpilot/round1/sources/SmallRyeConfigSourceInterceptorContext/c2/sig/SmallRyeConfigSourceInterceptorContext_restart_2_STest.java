package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigSourceInterceptorContext_restart_2_STest {

    @Test
    public void testRestart() {
        // a simple ConfigSource that always returns the same value for the key "test"
        ConfigSource configSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("test", "original");
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String key) {
                return "test".equals(key) ? "original" : null;
            }
        };

        // interceptor that counts how many times it is invoked
        final int[] invocationCount = {0};
        ConfigSourceInterceptor countingInterceptor = new ConfigSourceInterceptor() {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                invocationCount[0]++;               // count the call
                return context.proceed(name);       // delegate to the next interceptor / source
            }
        };

        // Build the SmallRyeConfigSourceInterceptorContext with the single interceptor and the source
        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(
                        Collections.singletonList(countingInterceptor),
                        configSource);

        // First call – interceptor should be invoked once
        ConfigValue first = ctx.getValue("test");
        assertNotNull(first);
        assertEquals("original", first.getValue());
        assertEquals(1, invocationCount[0]);

        // Restart – this should reset the interceptor chain and invoke the interceptor again
        ConfigValue restarted = ctx.restart("test");
        assertNotNull(restarted);
        assertEquals("original", restarted.getValue());

        // The interceptor must have been called a second time
        assertEquals(2, invocationCount[0]);
    }
}
