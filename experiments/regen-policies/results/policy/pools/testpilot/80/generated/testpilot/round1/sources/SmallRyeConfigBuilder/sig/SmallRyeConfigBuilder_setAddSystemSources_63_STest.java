package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddSystemSources_63_STest {

    @Test
    public void testSetAddSystemSources() {
        // Arrange: set a known system property
        final String key = "smallrye.config.test.prop";
        final String value = "testValue";
        System.setProperty(key, value);

        try {
            // Act 1: build config with system sources disabled
            SmallRyeConfigBuilder builderNoSys = new SmallRyeConfigBuilder()
                    .setAddSystemSources(false);
            SmallRyeConfig configNoSys = builderNoSys.build();

            // Assert 1: the system property must NOT be visible
            assertFalse("System property should be ignored when addSystemSources is false",
                    configNoSys.getOptionalValue(key, String.class).isPresent());

            // Act 2: build config with system sources enabled (default behaviour)
            SmallRyeConfigBuilder builderWithSys = new SmallRyeConfigBuilder()
                    .setAddSystemSources(true);
            SmallRyeConfig configWithSys = builderWithSys.build();

            // Assert 2: the system property must be visible and equal to the value we set
            assertEquals("System property should be available when addSystemSources is true",
                    value, configWithSys.getValue(key, String.class));
        } finally {
            // Clean up the system property to avoid side‑effects for other tests
            System.clearProperty(key);
        }
    }
}
