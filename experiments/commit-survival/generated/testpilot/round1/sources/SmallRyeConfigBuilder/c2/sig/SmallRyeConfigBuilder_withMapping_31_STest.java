package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_STest {

    @ConfigMapping(prefix = "test")
    public interface TestMapping {
        @WithDefault("hello")
        String greeting();
    }

    @Test
    public void testWithMapping() {
        // Create a builder and invoke withMapping
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMapping(TestMapping.class);

        // Verify the method is fluent
        assertSame("withMapping should return the same builder instance", builder, returned);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Retrieve the generated mapping implementation
        TestMapping mapping = config.getConfigMapping(TestMapping.class);
        assertNotNull("Config mapping should not be null", mapping);

        // No external source provides a value, so the default should be used
        assertEquals("Default value should be used when no config source provides the property",
                "hello", mapping.greeting());
    }
}
