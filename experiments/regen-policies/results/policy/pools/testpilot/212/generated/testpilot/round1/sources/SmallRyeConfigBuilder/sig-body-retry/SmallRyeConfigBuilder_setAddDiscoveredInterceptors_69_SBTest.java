package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_69_SBTest {

    @Test
    public void testSetAddDiscoveredInterceptors() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The actual default value of addDiscoveredInterceptors in SmallRyeConfigBuilder is false.
        // Verify the default via reflection.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        assertFalse("Default addDiscoveredInterceptors should be false", (boolean) flagField.get(builder));

        // Set to false explicitly and verify the returned builder is the same instance
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(false);
        assertSame("setAddDiscoveredInterceptors should return the same builder instance", builder, returned);
        assertFalse("addDiscoveredInterceptors should be false after setter", (boolean) flagField.get(builder));

        // Set back to true and verify the flag changes accordingly
        builder.setAddDiscoveredInterceptors(true);
        assertTrue("addDiscoveredInterceptors should be true after setter", (boolean) flagField.get(builder));
    }
}
