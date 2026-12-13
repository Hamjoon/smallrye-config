package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_55_SBTest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // The builder should enable discovered converters by default.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered converters should be added by default",
                builder.isAddDiscoveredConverters());

        // If the API provides a way to disable it, verify that the flag changes accordingly.
        // The SmallRyeConfigBuilder has a fluent method addDiscoveredConverters(boolean).
        // Guard against the method not existing by using reflection – this keeps the test
        // robust across minor version differences.
        try {
            builder.getClass()
                   .getMethod("addDiscoveredConverters", boolean.class)
                   .invoke(builder, false);
            // After disabling, the flag must be false.
            assertFalse("Discovered converters should be disabled after calling addDiscoveredConverters(false)",
                    builder.isAddDiscoveredConverters());
        } catch (NoSuchMethodException e) {
            // The method does not exist in this version – the test still validates the default behavior.
        } catch (Exception e) {
            fail("Unexpected exception while invoking addDiscoveredConverters(boolean): " + e);
        }
    }
}
