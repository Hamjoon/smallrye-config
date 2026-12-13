package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Properties;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMapping(Class, String)}.
 */
public class SmallRyeConfigBuilder_withMapping_32_STest {

    // Simple config mapping interface – no @ConfigMapping annotation is required
    // because the prefix is supplied via {@code withMapping}.
    public interface MyConfig {
        String name();

        int age();
    }

    @Test
    public void testWithMapping() {
        // ------------------------------------------------------------
        // 1. Prepare a ConfigSource containing the properties we want to map
        // ------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("my.name", "bob");
        props.setProperty("my.age", "30");

        // The PropertiesConfigSourceProvider creates a ConfigSource from the
        // supplied Properties instance. The ordinal (100) is arbitrary but must be > 0.
        ConfigSource configSource = new PropertiesConfigSourceProvider()
                .getConfigSource("test-properties", props, 100);

        // ------------------------------------------------------------
        // 2. Build the SmallRyeConfig, registering the mapping with a prefix
        // ------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(configSource)          // make the properties visible
                .withMapping(MyConfig.class, "my") // register the mapping
                .build();

        // ------------------------------------------------------------
        // 3. Retrieve the mapping and verify the values are correctly bound
        // ------------------------------------------------------------
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("bob", mapping.name());
        assertEquals(30, mapping.age());
    }
}
