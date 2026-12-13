package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#interceptorChain()}.
 */
public class SmallRyeConfig_interceptorChain_46_SBTest {

    @Test
    public void testInterceptorChain() {
        // A simple ConfigSource that provides a single property.
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("test.key", "original");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // An interceptor that overrides the value of "test.key".
        ConfigSourceInterceptor interceptor = new ConfigSourceInterceptor() {
            @Override
            public String getValue(ConfigSourceInterceptorContext context, String name) {
                if ("test.key".equals(name)) {
                    return "intercepted";
                }
                // delegate to the next interceptor / config source
                return context.proceed(name);
            }
        };

        // Build the configuration with the source and the interceptor.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .addInterceptor(interceptor)
                .build();

        // Obtain the interceptor chain and query the value.
        ConfigSourceInterceptorContext chain = config.interceptorChain();

        // The interceptor should have transformed the value.
        String interceptedValue = chain.getValue("test.key");
        assertEquals("intercepted", interceptedValue);

        // A key that is not handled by the interceptor should fall back to the source.
        String originalValue = chain.getValue("unknown.key");
        assertNull(originalValue);
    }
}
