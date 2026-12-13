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
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the internal flag is initially false
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        flagField.setAccessible(true);
        assertFalse("addDiscoveredCustomizers should be false before invocation",
                (boolean) flagField.get(builder));

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // Verify the internal flag is now true
        assertTrue("addDiscoveredCustomizers should be true after invocation",
                (boolean) flagField.get(builder));
    }
}
