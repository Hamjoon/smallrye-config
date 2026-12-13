package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_62_SBTest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        // First, verify that disabling discovered converters updates the internal flag
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.setAddDiscoveredConverters(false);

        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);
        assertFalse("addDiscoveredConverters should be false after disabling", (Boolean) flagField.get(builder));

        // Then, verify that enabling discovered converters updates the internal flag
        SmallRyeConfigBuilder builderEnabled = new SmallRyeConfigBuilder();
        builderEnabled.setAddDiscoveredConverters(true);
        assertTrue("addDiscoveredConverters should be true after enabling", (Boolean) flagField.get(builderEnabled));
    }
}
