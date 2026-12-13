package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_STest {

    @ConfigMapping(prefix = "my")
    public static interface MyConfig {
        String name();
    }

    @Test
    public void testWithMapping() {
        // Normal usage: register a mapping class and verify it is present in the built config
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMapping(MyConfig.class);
        SmallRyeConfig config = builder.build();

        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping should be present after withMapping()", mapping);
        // No config source is provided, so the value is expected to be null
        assertNull("Mapping property should be null when not configured", mapping.name());

        // Edge case: passing null should result in a NullPointerException
        try {
            new SmallRyeConfigBuilder().withMapping(null);
            fail("Expected NullPointerException when withMapping(null) is called");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
