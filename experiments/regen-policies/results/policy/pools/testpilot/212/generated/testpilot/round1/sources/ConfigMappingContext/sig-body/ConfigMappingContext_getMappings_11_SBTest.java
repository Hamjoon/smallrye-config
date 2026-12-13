package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import sun.misc.Unsafe;

/**
 * Tests the {@link ConfigMappingContext#getMappings()} method.
 */
public class ConfigMappingContext_getMappings_11_SBTest {

    @Test
    public void testGetMappings() throws Exception {
        // Prepare a sample mappings structure
        Map<String, Object> inner = new HashMap<>();
        inner.put("sampleKey", "sampleValue");

        Map<Class<?>, Map<String, Object>> expected = new HashMap<>();
        expected.put(String.class, inner);

        // Obtain Unsafe to instantiate ConfigMappingContext without invoking any constructor
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);

        ConfigMappingContext context = (ConfigMappingContext) unsafe.allocateInstance(ConfigMappingContext.class);

        // Inject the prepared mappings into the private field
        Field mappingsField = ConfigMappingContext.class.getDeclaredField("mappings");
        mappingsField.setAccessible(true);
        mappingsField.set(context, expected);

        // Verify that getMappings() returns the exact map we injected
        Map<Class<?>, Map<String, Object>> actual = context.getMappings();

        assertSame("The returned map should be the same instance that was injected", expected, actual);
        assertEquals("The content of the returned map should match the expected content", expected, actual);
    }
}
