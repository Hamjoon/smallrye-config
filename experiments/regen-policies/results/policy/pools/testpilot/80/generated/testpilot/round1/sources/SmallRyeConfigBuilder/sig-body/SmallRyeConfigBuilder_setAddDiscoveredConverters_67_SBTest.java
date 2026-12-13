package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_67_SBTest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        // default builder should have addDiscoveredConverters = true (the default in the source)
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        field.setAccessible(true);
        assertTrue("Default should add discovered converters", (boolean) field.get(defaultBuilder));

        // set to false and verify the internal flag changes
        SmallRyeConfigBuilder falseBuilder = new SmallRyeConfigBuilder();
        falseBuilder.setAddDiscoveredConverters(false);
        assertFalse("Builder should not add discovered converters after setting false",
                (boolean) field.get(falseBuilder));

        // set back to true and verify again
        falseBuilder.setAddDiscoveredConverters(true);
        assertTrue("Builder should add discovered converters after setting true",
                (boolean) field.get(falseBuilder));
    }
}
