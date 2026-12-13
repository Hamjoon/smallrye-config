package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_STest {

    @ConfigMapping(prefix = "my")
    public static interface MyConfig {
        // Make the property optional so that the configuration can be built without a value.
        Optional<String> name();
    }

    @Test
    public void testWithMapping() {
        // Normal usage: register a mapping class and verify it is present in the built config
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMapping(MyConfig.class);
        SmallRyeConfig config = builder.build();

        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping should be present after withMapping()", mapping);
        // No config source is provided, so the optional value should be empty
        assertFalse("Mapping property should be empty when not configured", mapping.name().isPresent());

        // Edge case: passing null should result in a NullPointerException
        try {
            new SmallRyeConfigBuilder().withMapping(null);
            fail("Expected NullPointerException when withMapping(null) is called");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
