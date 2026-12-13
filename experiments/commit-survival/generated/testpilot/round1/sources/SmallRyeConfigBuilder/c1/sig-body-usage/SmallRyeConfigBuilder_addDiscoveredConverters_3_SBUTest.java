package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredConverters()}.
 *
 * The method is expected to:
 * <ul>
 *   <li>set the internal {@code addDiscoveredConverters} flag to {@code true}</li>
 *   <li>return the same {@link SmallRyeConfigBuilder} instance (fluent API)</li>
 * </ul>
 */
public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SBUTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Call the method under test and capture the returned instance
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // 1) The returned instance must be the same as the original (fluent API)
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);

        // 2) The private boolean field 'addDiscoveredConverters' must now be true.
        //    The field name is taken from the source code comment in the class description.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);
        assertTrue("The internal flag addDiscoveredConverters should be true after invocation", flagValue);
    }
}
