package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_62_SBTest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // By default the builder should add discovered converters (true)
        assertTrue("Default addDiscoveredConverters should be true", (boolean) flagField.get(builder));

        // Disable discovered converters
        builder.setAddDiscoveredConverters(false);
        assertFalse("addDiscoveredConverters should be false after disabling", (boolean) flagField.get(builder));

        // Re‑enable discovered converters
        builder.setAddDiscoveredConverters(true);
        assertTrue("addDiscoveredConverters should be true after re‑enabling", (boolean) flagField.get(builder));
    }
}
