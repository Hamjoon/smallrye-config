package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Collections;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;

public class DefaultValuesConfigSource_addDefault_4_SBTest {

    @Test
    public void testAddDefault() throws Exception {
        // create the config source under test using the public constructor that accepts a defaults map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        // -------------------------------------------------
        // 1. non‑wildcard property should be stored in 'properties'
        // -------------------------------------------------
        source.addDefault("my.prop", "value1");

        // obtain the private 'properties' map via reflection
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> props = (Map<String, String>) propsField.get(source);

        // verify the entry is present
        assertThat("properties map should contain the added key/value",
                props, hasEntry("my.prop", "value1"));

        // -------------------------------------------------
        // 2. wildcard property should be stored in 'wildcards'
        // -------------------------------------------------
        source.addDefault("my.*.prop", "wildValue");

        // obtain the private 'wildcards' map via reflection
        Field wildField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, String> wildcards = (Map<?, String>) wildField.get(source);

        // the key type is DefaultValuesConfigSource.PropertyName; we only need to
        // verify that a key with the expected name exists and that its value is correct
        Object wildcardKey = wildcards.keySet().stream()
                .filter(k -> {
                    try {
                        Field nameField = k.getClass().getDeclaredField("name");
                        nameField.setAccessible(true);
                        return "my.*.prop".equals(nameField.get(k));
                    } catch (Exception e) {
                        return false;
                    }
                })
                .findFirst()
                .orElse(null);

        assertNotNull("Wildcard key should be present in the wildcards map", wildcardKey);
        assertThat("Wildcard key should have the correct name property",
                wildcardKey, hasProperty("name", equalTo("my.*.prop")));
        assertEquals("wildValue", wildcards.get(wildcardKey));

        // -------------------------------------------------
        // 3. subsequent addDefault with the same non‑wildcard name must NOT overwrite
        // -------------------------------------------------
        source.addDefault("my.prop", "newValue");
        assertEquals("Original value must remain unchanged after a duplicate add",
                "value1", props.get("my.prop"));
    }
}
