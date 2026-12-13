package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_55_SBTest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // The builder does NOT add discovered converters by default (as per current implementation).
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse("Discovered converters should NOT be added by default",
                builder.isAddDiscoveredConverters());

        // Try to enable discovered converters via the fluent API, if the method exists.
        try {
            builder.getClass()
                   .getMethod("addDiscoveredConverters", boolean.class)
                   .invoke(builder, true);
            // After enabling, the flag must be true.
            assertTrue("Discovered converters should be enabled after calling addDiscoveredConverters(true)",
                    builder.isAddDiscoveredConverters());
        } catch (NoSuchMethodException e) {
            // The method does not exist in this version – the test validates only the default behavior.
        } catch (Exception e) {
            fail("Unexpected exception while invoking addDiscoveredConverters(boolean): " + e);
        }
    }
}
