package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withInterceptors_25_STest {

    /**
     * Verifies that {@code SmallRyeConfigBuilder#withInterceptors} registers the supplied
     * {@link ConfigSourceInterceptor}s and that they are invoked when a configuration value
     * is retrieved.
     */
    @Test
    public void testWithInterceptors() {
        // --- a simple ConfigSource that always returns the same value for a known key
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> data = Collections.singletonMap("my.prop", "original");

            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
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

        // --- an interceptor that records whether it has been called and
        //     modifies the returned value to prove that it really participates
        class RecordingInterceptor implements ConfigSourceInterceptor {
            boolean called = false;

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                called = true;
                // proceed to the next interceptor / source
                ConfigValue original = context.proceed(name);
                // if a value is present, wrap it with a different value to prove the interceptor ran
                if (original != null) {
                    return ConfigValue.builder()
                            .withName(original.getName())
                            .withValue("intercepted")
                            .withConfigSourceName(original.getConfigSourceName())
                            .withConfigSourceOrdinal(original.getConfigSourceOrdinal())
                            .build();
                }
                return null;
            }

            @Override
            public Iterable<String> getPropertyNames(ConfigSourceInterceptorContext context) {
                called = true;
                return context.proceedNames();
            }
        }

        RecordingInterceptor interceptor = new RecordingInterceptor();

        // Build the configuration with the source and the interceptor
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withInterceptors(interceptor)
                .build();

        // Retrieve the value – the interceptor should have been invoked
        String value = config.getValue("my.prop", String.class);

        // Verify that the interceptor was called
        assertTrue("Interceptor should have been invoked", interceptor.called);
        // Verify that the interceptor actually changed the value
        assertEquals("intercepted", value);
    }
}
