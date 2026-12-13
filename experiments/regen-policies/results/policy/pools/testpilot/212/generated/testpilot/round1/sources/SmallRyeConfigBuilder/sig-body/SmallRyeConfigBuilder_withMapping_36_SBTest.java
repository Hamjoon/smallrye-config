package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_36_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String value();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple property source that supplies a value for the mapping
        java.util.Map<String, String> props = java.util.Collections.singletonMap("my.value", "test");
        PropertiesConfigSource source = new PropertiesConfigSource(props, "test-source");

        // Create the builder and register the source
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source);

        // Obtain the ConfigClass representation of the mapping interface
        ConfigMappings.ConfigClass configClass = ConfigMappings.getConfigClass(MyConfig.class);

        // Call withMapping and verify the fluent API contract
        SmallRyeConfigBuilder returned = builder.withMapping(configClass);
        assertSame("withMapping should return the same builder instance", builder, returned);

        // Build the configuration and retrieve the mapping
        SmallRyeConfig config = builder.build();
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);

        // Verify that the mapping is present and the property value is correctly injected
        assertNotNull("Config mapping should be available after withMapping", myConfig);
        assertEquals("The value from the property source should be injected into the mapping",
                "test", myConfig.value());
    }
}
