package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;   // <-- added import
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingContext#getMappings()}.
 */
public class ConfigMappingContext_getMappings_11_STest {

    @Test
    public void testGetMappings() {
        // ------------------------------------------------------------
        // 1️⃣ Define a simple config‑mapping interface
        // ------------------------------------------------------------
        @ConfigMapping(prefix = "my")
        interface MyConfig {
            String name();
        }

        // ------------------------------------------------------------
        // 2️⃣ Build a SmallRyeConfig that contains a value for the mapping
        // ------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withMapping(MyConfig.class)          // register the mapping
                .withDefaultValue("my.name", "hello") // provide a concrete value
                .build();

        // ------------------------------------------------------------
        // 3️⃣ Obtain the ConfigMappingContext that the builder created
        // ------------------------------------------------------------
        ConfigMappingContext context = ConfigMappingLoader.getConfigMappingContext((Config) config);
        // (cast to the MicroProfile Config interface required by the loader)

        // ------------------------------------------------------------
        // 4️⃣ Retrieve the mappings and verify their content
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, Object>> mappings = context.getMappings();

        // the outer map must contain an entry for the mapping interface
        assertNotNull("Mappings map must not be null", mappings);
        assertThat("Mappings must contain the MyConfig class", mappings, hasKey(MyConfig.class));

        // the inner map must contain the fully‑qualified property name with the value we set
        Map<String, Object> inner = mappings.get(MyConfig.class);
        assertNotNull("Inner map for MyConfig must not be null", inner);
        assertEquals("The property value must be the one supplied via the builder",
                "hello", inner.get("my.name"));
    }
}
