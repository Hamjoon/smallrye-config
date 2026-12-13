package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_withInterceptorFactories_26_SBTest {

    @Test
    public void testWithInterceptorFactories() {
        // a simple ConfigSource providing two properties
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("test.prop", "original");
                put("other.prop", "value");
            }};

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "my-test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // an interceptor that overrides the value of "test.prop"
        ConfigSourceInterceptorFactory factory = new ConfigSourceInterceptorFactory() {
            @Override
            public ConfigSourceInterceptor getInterceptor(ConfigSource configSource) {
                return new ConfigSourceInterceptor() {
                    @Override
                    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                        if ("test.prop".equals(name)) {
                            return ConfigValue.builder()
                                    .withName(name)
                                    .withValue("intercepted")
                                    .withConfigSourceName("interceptor")
                                    .build();
                        }
                        // delegate to the next interceptor / source
                        return context.proceed(name);
                    }

                    @Override
                    public Iterable<ConfigSource> getConfigSources() {
                        // expose the original source so the builder can still see it
                        return Collections.singletonList(configSource);
                    }
                };
            }
        };

        // build the configuration using the source and the interceptor factory
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .withInterceptorFactories(factory)
                .build();

        // the intercepted property should be replaced
        assertEquals("intercepted", config.getValue("test.prop", String.class));
        // a non‑intercepted property should retain its original value
        assertEquals("value", config.getValue("other.prop", String.class));
    }
}
