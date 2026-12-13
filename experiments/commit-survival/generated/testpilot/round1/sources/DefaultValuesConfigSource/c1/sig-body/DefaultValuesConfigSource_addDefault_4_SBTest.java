package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code addDefault(String, String)} method of {@link DefaultValuesConfigSource}.
 *
 * <p>The method has two distinct behaviours:
 * <ul>
 *   <li>If the name does not contain a wildcard character ('*'), the value is stored in the
 *       {@code properties} map using {@code putIfAbsent} – i.e. an existing entry is not
 *       overwritten.</li>
 *   <li>If the name contains a wildcard, the value is stored in the {@code wildcards} map
 *       keyed by a {@code PropertyName} instance.</li>
 * </ul>
 *
 * <p>This test verifies both branches using reflection to inspect the private maps.</p>
 */
public class DefaultValuesConfigSource_addDefault_4_SBTest {

    @Test
    public void testAddDefault() throws Exception {
        // Create the config source under test
        DefaultValuesConfigSource source = new DefaultValuesConfigSource();

        // --------------------------------------------------------------------
        // 1. Non‑wildcard name – should be stored in the 'properties' map
        // --------------------------------------------------------------------
        source.addDefault("my.prop", "value1");

        // Access the private 'properties' field via reflection
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> properties = (Map<String, String>) propsField.get(source);

        assertNotNull("properties map should have been initialised", properties);
        assertEquals("value1", properties.get("my.prop"));

        // Adding the same name again must NOT overwrite the existing value (putIfAbsent)
        source.addDefault("my.prop", "value2");
        assertEquals("value1", properties.get("my.prop")); // still the first value

        // --------------------------------------------------------------------
        // 2. Wildcard name – should be stored in the 'wildcards' map
        // --------------------------------------------------------------------
        String wildcardName = "wild.*.prop";
        source.addDefault(wildcardName, "wildValue");

        // Access the private 'wildcards' field via reflection
        Field wildcardsField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildcardsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, String> wildcards = (Map<?, String>) wildcardsField.get(source);

        assertNotNull("wildcards map should have been initialised", wildcards);
        assertEquals(1, wildcards.size());

        // The key is a PropertyName instance – we only need to verify that its string
        // representation matches the original name and that the associated value is correct.
        Object key = wildcards.keySet().iterator().next();
        assertEquals(wildcardName, key.toString());
        assertEquals("wildValue", wildcards.get(key));
    }
}
