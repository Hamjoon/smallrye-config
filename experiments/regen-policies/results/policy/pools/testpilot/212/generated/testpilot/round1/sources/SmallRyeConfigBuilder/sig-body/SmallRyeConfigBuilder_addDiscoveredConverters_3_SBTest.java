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

        // Access the private boolean field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // Verify the default value is false (or not true)
        boolean before = (boolean) flagField.get(builder);
        assertFalse("Discovered converters flag should be false before calling addDiscoveredConverters()", before);

        // Call the method under test and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        assertSame("addDiscoveredConverters should return the same builder instance", builder, returned);

        // Verify the flag has been set to true
        boolean after = (boolean) flagField.get(builder);
        assertTrue("Discovered converters flag should be true after calling addDiscoveredConverters()", after);
    }
}
