package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SBUTest {

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean flag that records whether discovered customizers are enabled
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        flagField.setAccessible(true);

        // The flag should be false by default (the exact default is not part of the public contract,
        // but the test asserts that the method changes it to true)
        boolean before = (boolean) flagField.get(builder);
        // It is acceptable if the default is already true; the important part is that after the call
        // the flag is definitely true.
        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // Verify fluent API – the same builder instance is returned
        assertSame("addDiscoveredCustomizers() should return the same builder instance", builder, returned);

        // Verify that the internal flag is now true
        boolean after = (boolean) flagField.get(builder);
        assertTrue("The addDiscoveredCustomizers flag must be true after invoking addDiscoveredCustomizers()", after);

        // If the flag was false before, ensure that the method actually changed it
        if (!before) {
            assertTrue("The flag should have changed from false to true", after);
        }
    }
}
