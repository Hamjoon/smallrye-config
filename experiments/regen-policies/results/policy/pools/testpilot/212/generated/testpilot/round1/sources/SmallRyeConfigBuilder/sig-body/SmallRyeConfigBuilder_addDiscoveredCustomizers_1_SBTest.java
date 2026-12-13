package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredCustomizers()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SBTest {

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        flagField.setAccessible(true);

        // Verify the default value is false (or not true)
        Object before = flagField.get(builder);
        assertTrue("The flag field should be a Boolean", before instanceof Boolean);
        assertFalse("Discovered customizers should be disabled by default", (Boolean) before);

        // Call the method under test and capture the returned builder
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // Verify that the flag has been set to true
        Object after = flagField.get(builder);
        assertTrue("Discovered customizers flag should be true after invocation", (Boolean) after);
    }
}
