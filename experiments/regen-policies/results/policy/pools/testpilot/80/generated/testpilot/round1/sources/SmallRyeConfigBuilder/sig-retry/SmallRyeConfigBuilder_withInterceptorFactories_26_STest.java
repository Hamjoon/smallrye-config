package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptorFactories(ConfigSourceInterceptorFactory...)}.
 */
public class SmallRyeConfigBuilder_withInterceptorFactories_26_STest {

    /**
     * Verifies that a {@link ConfigSourceInterceptorFactory} supplied to the builder is invoked
     * and that the interceptor it creates can modify configuration values.
     */
    @Test
    public void testWithInterceptorFactories() {
        // --------------------------------------------------------------------
        // 1. Prepare a simple ConfigSource that returns a known property.
        // --------------------------------------------------------------------
        final String PROP_NAME = "test.key";
        final String PROP_VALUE = "original";

        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap(PROP_NAME, PROP_VALUE);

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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // low ordinal to make sure it is considered
                return 100;
            }
        };

        // --------------------------------------------------------------------
        // 2. Create an interceptor factory that prefixes every value with
        //    "intercepted-".  The factory also records that it has been called.
        // --------------------------------------------------------------------
        final boolean[] factoryInvoked = { false };

        ConfigSourceInterceptorFactory prefixFactory = new ConfigSourceInterceptorFactory() {
            @Override
            public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
                factoryInvoked[0] = true;
                return new ConfigSourceInterceptor() {
                    @Override
                    public ConfigValue getValue(String name) {
                        ConfigValue original = context.proceed(name);
                        if (original == null) {
                            return null;
                        }
                        // Build a new ConfigValue that wraps the original but with a prefixed value.
                        return ConfigValue.builder()
                                .withName(original.getName())
                                .withValue("intercepted-" + original.getValue())
                                .withConfigSourceName(original.getConfigSourceName())
                                .withOrdinal(original.getOrdinal())
                                .build();
                    }

                    @Override
                    public Iterable<ConfigSource> getConfigSources() {
                        // Delegate to the next interceptor / source chain.
                        return context.proceed();
                    }
                };
            }
        };

        // --------------------------------------------------------------------
        // 3. Build the configuration using the builder, supplying the source
        //    and the interceptor factory.
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withInterceptorFactories(prefixFactory)
                .build();

        // --------------------------------------------------------------------
        // 4. Verify that the factory was indeed invoked during the build.
        // --------------------------------------------------------------------
        assertTrue("Interceptor factory should have been invoked", factoryInvoked[0]);

        // --------------------------------------------------------------------
        // 5. Retrieve the property and assert that the interceptor modified it.
        // --------------------------------------------------------------------
        String intercepted = config.getValue(PROP_NAME, String.class);
        assertThat("The value should be prefixed by the interceptor",
                intercepted, is("intercepted-" + PROP_VALUE));
    }
}
