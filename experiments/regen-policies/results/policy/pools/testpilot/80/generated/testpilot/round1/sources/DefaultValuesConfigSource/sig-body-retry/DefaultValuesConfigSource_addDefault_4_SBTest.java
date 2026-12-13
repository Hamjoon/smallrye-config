package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_addDefault_4_SBTest {

    @Test
    public void testAddDefault() throws Exception {
        // create the config source using the public constructor that requires the defaults map,
        // a name and an ordinal.  An empty map, a dummy name and ordinal 0 are sufficient for the test.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(
                Collections.emptyMap(),   // defaults map (empty)
                "test-source",            // source name
                0                         // ordinal
        );

        // access the internal maps via reflection (they are package‑private or private)
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> properties = (Map<String, String>) propsField.get(source);

        Field wildcardsField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildcardsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, String> wildcards = (Map<?, String>) wildcardsField.get(source);

        // 1. non‑wildcard entry – should go into properties
        source.addDefault("my.prop", "value1");
        assertEquals("value1", properties.get("my.prop"));
        assertTrue("wildcards map must stay empty after non‑wildcard add", wildcards.isEmpty());

        // 2. adding the same non‑wildcard again must NOT overwrite the existing value
        source.addDefault("my.prop", "newValue");
        assertEquals("value1", properties.get("my.prop")); // unchanged

        // 3. wildcard entry – should go into wildcards map
        source.addDefault("my.*.prop", "value2");
        assertEquals(1, wildcards.size());
        Object wildcardKey = wildcards.keySet().iterator().next();
        // the key should be a PropertyName whose string representation equals the original name
        assertEquals("my.*.prop", wildcardKey.toString());
        assertEquals("value2", wildcards.get(wildcardKey));

        // 4. adding the same wildcard again must NOT overwrite the existing value
        source.addDefault("my.*.prop", "anotherValue");
        assertEquals("value2", wildcards.get(wildcardKey)); // unchanged
    }
}
