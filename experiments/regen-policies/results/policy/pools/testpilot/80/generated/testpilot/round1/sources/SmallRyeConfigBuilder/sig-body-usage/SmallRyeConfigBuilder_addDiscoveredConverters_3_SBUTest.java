package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SBUTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private flag that records whether discovered converters are enabled
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // Verify the default state is false
        boolean before = (boolean) flagField.get(builder);
        assertFalse("Discovered converters should be disabled by default", before);

        // Call the method under test and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        assertSame("addDiscoveredConverters should return the same builder instance", builder, returned);

        // Verify the flag has been switched to true
        boolean after = (boolean) flagField.get(builder);
        assertTrue("Discovered converters should be enabled after calling addDiscoveredConverters()", after);
    }
}
