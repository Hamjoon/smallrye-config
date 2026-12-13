package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultValuesConfigSource#getValue(String)}.
 */
public class DefaultValuesConfigSource_getValue_2_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a map that contains a concrete property
        Map<String, String> properties = new HashMap<>();
        properties.put("my.prop", "concrete-value");

        // a map that contains a wildcard entry (the PropertyName class implements
        // the matching logic used by DefaultValuesConfigSource)
        Map<PropertyName, String> wildcards = new HashMap<>();
        wildcards.put(new PropertyName("my.*"), "wildcard-value");

        // create the source – the public API does not expose a constructor that
        // accepts both maps, so we instantiate it with the empty‑map constructor
        // (the class has a public no‑arg constructor) and then inject the fields
        // via reflection.
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(new HashMap<>());

        // inject the 'properties' field
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(source, properties);

        // inject the 'wildcards' field
        Field wildField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildField.setAccessible(true);
        wildField.set(source, wildcards);

        // ----- act & assert ---------------------------------------------------
        // 1. concrete property should be returned directly
        assertEquals("concrete-value", source.getValue("my.prop"));

        // 2. property not present in the concrete map but matching a wildcard
        //    should be resolved via the wildcard map
        assertEquals("wildcard-value", source.getValue("my.other"));
    }
}
