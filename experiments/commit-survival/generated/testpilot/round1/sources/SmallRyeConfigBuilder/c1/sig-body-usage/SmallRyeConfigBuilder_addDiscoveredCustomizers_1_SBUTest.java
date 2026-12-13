package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SBUTest {

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Create a fresh builder – by default the flag should be false
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        flagField.setAccessible(true);

        // Verify the default value (no customizers discovered yet)
        assertFalse("addDiscoveredCustomizers should be false before the method call",
                (Boolean) flagField.get(builder));

        // Invoke the method under test
        builder.addDiscoveredCustomizers();

        // Verify that the flag has been switched on
        assertTrue("addDiscoveredCustomizers should be true after the method call",
                (Boolean) flagField.get(builder));
    }
}
