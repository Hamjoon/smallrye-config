package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SBTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // Verify that the method returns the same builder (fluent API)
        assertSame("addDiscoveredConverters should return the same builder instance", builder, returned);

        // Use reflection to inspect the private flag that the method sets
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);

        // The flag must be true after the call
        assertTrue("The addDiscoveredConverters flag should be true after invocation", flagValue);
    }
}
