package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import org.eclipse.microprofile.config.spi.ConfigProviderResolver;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.Config;
import io.smallrye.config.SmallRyeConfigBuilder;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link Expressions#withoutExpansion(Runnable)}.
 */
public class Expressions_withoutExpansion_2_SBUTest {

    @Test
    public void testWithoutExpansion() {
        // -----------------------------------------------------------------
        // 1. Build a small configuration containing an expression reference.
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "value");
        props.put("my.ref", "${my.prop}");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source);
        Config config = builder.build();

        // Register the config so that Expressions.expandValue can locate it.
        ConfigProviderResolver resolver = ConfigProviderResolver.instance();
        resolver.registerConfig(config, Thread.currentThread().getContextClassLoader());

        try {
            // -------------------------------------------------------------
            // 2. Normal expansion – the expression should be resolved.
            // -------------------------------------------------------------
            assertEquals("value", Expressions.expandValue("${my.prop}", config));
            assertEquals("value", Expressions.expandValue("${my.ref}", config));

            // -------------------------------------------------------------
            // 3. Inside withoutExpansion the expression must stay untouched.
            // -------------------------------------------------------------
            Expressions.withoutExpansion(() -> {
                assertEquals("${my.prop}", Expressions.expandValue("${my.prop}", config));
                assertEquals("${my.ref}", Expressions.expandValue("${my.ref}", config));
            });

            // -------------------------------------------------------------
            // 4. After the call expansion must be restored to normal behaviour.
            // -------------------------------------------------------------
            assertEquals("value", Expressions.expandValue("${my.prop}", config));
            assertEquals("value", Expressions.expandValue("${my.ref}", config));
        } finally {
            // Clean up the registered config to avoid side‑effects on other tests.
            resolver.releaseConfig(config);
        }
    }
}
