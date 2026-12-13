package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SBUTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private flag that records whether discovered sources should be added
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);

        // By default the flag should be false (the builder does not add discovered sources unless requested)
        assertFalse("addDiscoveredSources flag should be false before calling the method",
                (Boolean) flagField.get(builder));

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();

        // The method must be fluent – it should return the same builder instance
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // After the call the internal flag must be true
        assertTrue("addDiscoveredSources flag should be true after calling the method",
                (Boolean) flagField.get(builder));
    }
}
