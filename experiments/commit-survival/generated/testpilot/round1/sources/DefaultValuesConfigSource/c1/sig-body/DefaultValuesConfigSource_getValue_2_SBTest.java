package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link DefaultValuesConfigSource#getValue(String)}.
 */
public class DefaultValuesConfigSource_getValue_2_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // Create the config source instance
        DefaultValuesConfigSource source = new DefaultValuesConfigSource();

        // ---- Prepare the 'properties' map (real map) ----
        Map<String, String> properties = new HashMap<>();
        properties.put("existing.prop", "propertyValue");
        // inject the map via reflection
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(source, properties);

        // ---- Prepare the 'wildcards' map (mocked) ----
        @SuppressWarnings("unchecked")
        Map<Object, String> wildcardsMock = (Map<Object, String>) Mockito.mock(Map.class);
        // When any PropertyName (or any key) is looked up, return a fixed wildcard value
        Mockito.when(wildcardsMock.get(any())).thenReturn("wildcardValue");
        // inject the mock via reflection
        Field wildcardsField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildcardsField.setAccessible(true);
        wildcardsField.set(source, wildcardsMock);

        // ---- Assertions ----
        // 1. Property present in the 'properties' map should be returned directly
        String valueFromProperties = source.getValue("existing.prop");
        assertThat(valueFromProperties, is("propertyValue"));

        // 2. Property absent from 'properties' should fall back to the 'wildcards' map
        String valueFromWildcards = source.getValue("non.existent.prop");
        assertThat(valueFromWildcards, is("wildcardValue"));
    }
}
