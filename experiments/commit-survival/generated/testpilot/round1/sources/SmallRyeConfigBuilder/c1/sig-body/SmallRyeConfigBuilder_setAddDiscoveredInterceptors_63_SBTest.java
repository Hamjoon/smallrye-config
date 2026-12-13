package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_63_SBTest {

    @Test
    public void testSetAddDiscoveredInterceptors() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value of the flag is true (the builder's default behaviour)
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        assertTrue("Default addDiscoveredInterceptors should be true", (boolean) flagField.get(builder));

        // Call the setter with false and verify the method returns the same builder instance
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(false);
        assertSame("Setter should return the same builder instance", builder, returned);

        // Verify the internal flag has been updated to false
        assertFalse("addDiscoveredInterceptors should be false after setter call", (boolean) flagField.get(builder));

        // Call the setter again with true and verify the flag flips back
        builder.setAddDiscoveredInterceptors(true);
        assertTrue("addDiscoveredInterceptors should be true after setter call", (boolean) flagField.get(builder));
    }
}
