package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultValuesConfigSource#addDefault(String, String)}.
 */
public class DefaultValuesConfigSource_addDefault_4_SBTest {

    @Test
    public void testAddDefault() throws Exception {
        // Create the config source under test.
        // The public constructors require an initial properties map, a name and an ordinal.
        // We provide an empty map, a dummy name and a default ordinal.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>(), "test-source", 0);

        // Access the internal maps via reflection
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> properties = (Map<String, String>) propsField.get(source);

        Field wildcardsField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildcardsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, String> wildcards = (Map<?, String>) wildcardsField.get(source);

        // -----------------------------------------------------------------
        // 1. Non‑wildcard property: should be stored in the properties map,
        //    and subsequent calls with the same name must not overwrite it.
        // -----------------------------------------------------------------
        source.addDefault("my.prop", "value1");
        assertEquals("value1", properties.get("my.prop"));
        assertTrue(wildcards.isEmpty());

        // Attempt to add the same key with a different value – it must stay unchanged
        source.addDefault("my.prop", "value2");
        assertEquals("value1", properties.get("my.prop"));
        assertEquals(1, properties.size());

        // -----------------------------------------------------------------
        // 2. Wildcard property: should be stored in the wildcards map,
        //    using a PropertyName key.
        // -----------------------------------------------------------------
        source.addDefault("my.*.prop", "wildValue");
        assertEquals(1, wildcards.size());

        // Verify the stored value
        String storedWildcardValue = wildcards.values().iterator().next();
        assertEquals("wildValue", storedWildcardValue);

        // Verify the key is a PropertyName whose string representation matches the original name
        Object key = wildcards.keySet().iterator().next();
        assertThat(key.toString(), Matchers.equalTo("my.*.prop"));

        // Ensure the regular properties map is unchanged
        assertEquals(1, properties.size());
        assertTrue(properties.containsKey("my.prop"));
    }
}
