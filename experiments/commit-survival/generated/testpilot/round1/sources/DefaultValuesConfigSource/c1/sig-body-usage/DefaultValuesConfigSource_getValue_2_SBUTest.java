package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_getValue_2_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // Prepare a properties map with a concrete entry
        Map<String, String> properties = new HashMap<>();
        properties.put("simple.key", "simpleValue");

        // Prepare a wildcards map – the key is a PropertyName that will match the lookup name
        Map<PropertyName, String> wildcards = new HashMap<>();
        PropertyName wildcardKey = new PropertyName("wildcard.key");
        wildcards.put(wildcardKey, "wildcardValue");

        // Instantiate DefaultValuesConfigSource via reflection (the constructor is not public)
        DefaultValuesConfigSource source = DefaultValuesConfigSource.class
                .getDeclaredConstructor()
                .newInstance();

        // Inject the prepared maps into the private fields
        Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(source, properties);

        Field wildcardsField = DefaultValuesConfigSource.class.getDeclaredField("wildcards");
        wildcardsField.setAccessible(true);
        wildcardsField.set(source, wildcards);

        // 1. Value found in the properties map
        assertEquals("simpleValue", source.getValue("simple.key"));

        // 2. Value not in properties but present in the wildcards map
        assertEquals("wildcardValue", source.getValue("wildcard.key"));

        // 3. Value absent from both maps should return null
        assertNull(source.getValue("non.existent"));
    }
}
