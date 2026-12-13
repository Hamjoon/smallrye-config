package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SBTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the flag should be false (or not set). We verify it via reflection.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);
        Object defaultValue = flagField.get(builder);
        // The field is a primitive boolean, so the default should be false
        assertEquals("addDiscoveredSources should be false before calling the method", false, defaultValue);

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // After the call the internal flag must be true
        Object afterValue = flagField.get(builder);
        assertEquals("addDiscoveredSources should be true after calling the method", true, afterValue);
    }
}
