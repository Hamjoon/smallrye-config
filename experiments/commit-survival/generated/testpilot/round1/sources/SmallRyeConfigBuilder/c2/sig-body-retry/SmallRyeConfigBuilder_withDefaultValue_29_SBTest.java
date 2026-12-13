package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import java.util.stream.StreamSupport;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValue_29_SBTest {

    @Test
    public void testWithDefaultValue() {
        // Arrange: create a builder and register a default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.test.property", "default-value");

        // Act: build the configuration
        SmallRyeConfig config = builder.build();

        // Assert: the default value is present and can be retrieved
        String value = config.getValue("my.test.property", String.class);
        assertEquals("default-value", value);

        // Additionally, verify that the default does not appear as a named ConfigSource
        // (default values are injected by the builder, not exposed as a ConfigSource)
        boolean appearsAsSource = StreamSupport.stream(config.getConfigSources().spliterator(), false)
                .anyMatch(cs -> cs.getName().contains("my.test.property"));
        assertFalse("Default value should not be exposed as a ConfigSource", appearsAsSource);
    }
}
