package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SBUTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private 'addDiscoveredConverters' flag via reflection
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // Verify the default value is false
        assertFalse("addDiscoveredConverters should be false by default", (Boolean) flagField.get(builder));

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // Verify the method returns the same builder (fluent API)
        assertSame("addDiscoveredConverters should return the same builder instance", builder, returned);

        // Verify the flag is now true
        assertTrue("addDiscoveredConverters should be true after invocation", (Boolean) flagField.get(builder));
    }
}
