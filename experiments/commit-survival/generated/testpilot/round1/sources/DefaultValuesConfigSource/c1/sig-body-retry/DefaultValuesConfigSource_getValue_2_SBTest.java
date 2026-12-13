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
        // -----------------------------------------------------------------
        // 1. Create the config source instance using the constructor that
        //    accepts a properties map (the map will be replaced via reflection
        //    later, so we can pass an empty one here).
        // -----------------------------------------------------------------
        Map<String, String> dummyMap = new HashMap<>();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(dummyMap);

        // -----------------------------------------------------------------
        // 2. Prepare the real 'properties' map that the test wants to use.
        // -----------------------------------------------------------------
        Map<String, String> properties = new HashMap<>();
        properties.put("existing.prop", "propertyValue");

        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(source, properties);

        // -----------------------------------------------------------------
        // 3. Prepare a mocked 'wildcards' map.  The mock will return a fixed
        //    value for any key that is looked up.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, String> wildcardsMock = (Map<Object, String>) Mockito.mock(Map.class);
        Mockito.when(wildcardsMock.get(any())).thenReturn("wildcardValue");

        Field wildcardsField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildcardsField.setAccessible(true);
        wildcardsField.set(source, wildcardsMock);

        // -----------------------------------------------------------------
        // 4. Assertions
        // -----------------------------------------------------------------
        // 1) Property present in the 'properties' map should be returned directly.
        String valueFromProperties = source.getValue("existing.prop");
        assertThat(valueFromProperties, is("propertyValue"));

        // 2) Property absent from 'properties' should fall back to the 'wildcards' map.
        String valueFromWildcards = source.getValue("non.existent.prop");
        assertThat(valueFromWildcards, is("wildcardValue"));
    }
}
