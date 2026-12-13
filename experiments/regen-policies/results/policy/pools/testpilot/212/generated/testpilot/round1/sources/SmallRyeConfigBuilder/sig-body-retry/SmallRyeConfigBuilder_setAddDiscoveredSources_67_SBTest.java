package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_67_SBTest {

    @Test
    public void testSetAddDiscoveredSources() throws Exception {
        // Create a new builder – by default it should NOT add discovered sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);

        // Verify the default value is false (current behaviour of SmallRyeConfigBuilder)
        assertFalse("Default addDiscoveredSources should be false", (boolean) flagField.get(builder));

        // Enable the addition of discovered sources
        builder.setAddDiscoveredSources(true);
        // Verify the flag has been updated to true
        assertTrue("addDiscoveredSources should be true after setter call", (boolean) flagField.get(builder));

        // Disable it again and verify
        builder.setAddDiscoveredSources(false);
        assertFalse("addDiscoveredSources should be false after setter call", (boolean) flagField.get(builder));
    }
}
