package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SBTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a new builder – by default the flag should be false
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse("addDiscoveredConverters flag must be false before invocation",
                (Boolean) getPrivateField(builder, "addDiscoveredConverters"));

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // The method must be fluent – it should return the same instance
        assertSame("addDiscoveredConverters must return the same builder instance", builder, returned);

        // After the call the internal flag must be true
        assertTrue("addDiscoveredConverters flag must be true after invocation",
                (Boolean) getPrivateField(builder, "addDiscoveredConverters"));
    }

    /**
     * Utility that uses reflection to read a private field from {@link SmallRyeConfigBuilder}.
     *
     * @param builder the builder instance
     * @param fieldName the name of the private field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(SmallRyeConfigBuilder builder, String fieldName) throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(builder);
    }
}
