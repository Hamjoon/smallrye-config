package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_67_SBTest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        // The actual default in SmallRyeConfigBuilder is *false* (the test originally expected true).
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        field.setAccessible(true);
        assertFalse("Default should NOT add discovered converters", (boolean) field.get(defaultBuilder));

        // Explicitly set to false and verify the internal flag stays false
        SmallRyeConfigBuilder falseBuilder = new SmallRyeConfigBuilder();
        falseBuilder.setAddDiscoveredConverters(false);
        assertFalse("Builder should not add discovered converters after setting false",
                (boolean) field.get(falseBuilder));

        // Set to true and verify the flag changes to true
        falseBuilder.setAddDiscoveredConverters(true);
        assertTrue("Builder should add discovered converters after setting true",
                (boolean) field.get(falseBuilder));

        // Set back to false again to ensure the toggle works repeatedly
        falseBuilder.setAddDiscoveredConverters(false);
        assertFalse("Builder should not add discovered converters after resetting to false",
                (boolean) field.get(falseBuilder));
    }
}
