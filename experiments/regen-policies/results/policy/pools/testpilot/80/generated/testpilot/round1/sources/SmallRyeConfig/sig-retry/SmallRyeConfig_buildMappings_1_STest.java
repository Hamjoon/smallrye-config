package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests the {@code SmallRyeConfig#buildMappings(SmallRyeConfigBuilder)} method.
 */
public class SmallRyeConfig_buildMappings_1_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String value();
    }

    @Test
    public void testBuildMappings() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a builder that knows about the mapping interface
        // ------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Register the mapping class
        builder.withMapping(MyConfig.class);
        // Provide a value for the required property so that validation succeeds
        builder.withDefaultValue("my.value", "someValue");

        // ------------------------------------------------------------
        // 2. Create a SmallRyeConfig instance – the constructor accepts the builder.
        // ------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfig(builder);

        // ------------------------------------------------------------
        // 3. Invoke the (non‑public) buildMappings method via reflection.
        // ------------------------------------------------------------
        Method buildMappings = SmallRyeConfig.class
                .getDeclaredMethod("buildMappings", SmallRyeConfigBuilder.class);
        buildMappings.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Object>> mappings =
                (Map<Class<?>, Map<String, Object>>) buildMappings.invoke(config, builder);

        // ------------------------------------------------------------
        // 4. Verify the result.
        // ------------------------------------------------------------
        assertNotNull("The mappings map must not be null", mappings);
        assertThat("Mappings must contain an entry for MyConfig", mappings, Matchers.hasKey(MyConfig.class));

        Map<String, Object> inner = mappings.get(MyConfig.class);
        assertNotNull("The inner map for MyConfig must not be null", inner);
        // The mapping should expose a key for the property defined in the interface.
        assertThat("The inner map must contain the property name 'value'",
                inner.keySet(), Matchers.hasItem("value"));
    }
}
