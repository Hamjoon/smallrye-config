package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_68_SBTest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Enable discovered converters and verify the internal flag
        builder.setAddDiscoveredConverters(true);
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);
        assertTrue("addDiscoveredConverters should be true after setting true", 
                   (boolean) flagField.get(builder));

        // Disable discovered converters and verify the internal flag
        builder.setAddDiscoveredConverters(false);
        assertFalse("addDiscoveredConverters should be false after setting false", 
                    (boolean) flagField.get(builder));
    }
}
