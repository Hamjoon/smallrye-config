package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addPropertiesSources()}.
 *
 * The method is expected to set the internal {@code addPropertiesSources} flag to {@code true}
 * and return the same builder instance to allow fluent usage.
 */
public class SmallRyeConfigBuilder_addPropertiesSources_13_SBTest {

    @Test
    public void testAddPropertiesSources() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // --------------------------------------------------------------------
        // 1. Verify the internal flag is initially false (the default state)
        // --------------------------------------------------------------------
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addPropertiesSources");
        flagField.setAccessible(true);
        boolean initialFlag = (boolean) flagField.get(builder);
        assertFalse("addPropertiesSources flag should be false before the method call", initialFlag);

        // --------------------------------------------------------------------
        // 2. Invoke the method under test and verify it returns the same instance
        // --------------------------------------------------------------------
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        assertSame("addPropertiesSources should return the same builder instance", builder, returned);

        // --------------------------------------------------------------------
        // 3. Verify the internal flag is now true
        // --------------------------------------------------------------------
        boolean afterFlag = (boolean) flagField.get(builder);
        assertTrue("addPropertiesSources flag should be true after the method call", afterFlag);
    }
}
