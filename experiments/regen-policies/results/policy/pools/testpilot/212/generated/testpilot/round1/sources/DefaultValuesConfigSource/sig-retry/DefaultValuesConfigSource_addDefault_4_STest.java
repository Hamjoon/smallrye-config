package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_addDefault_4_STest {

    @Test
    public void testAddDefault() {
        // Arrange: create a fresh DefaultValuesConfigSource with an empty defaults map
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(Collections.emptyMap());

        String key = "my.prop";
        String value = "myValue";

        // Pre‑condition: the key must not be present yet
        assertNull("Value should be null before adding a default", source.getValue(key));

        // Act: add a default entry
        source.addDefault(key, value);

        // Assert: the value can be retrieved via getValue()
        assertEquals("Value retrieved after addDefault must match the supplied value", value, source.getValue(key));

        // Additionally, the underlying properties map should contain the entry
        assertTrue("Properties map should contain the added key", source.getProperties().containsKey(key));
        assertEquals("Properties map should contain the correct value for the added key", value,
                source.getProperties().get(key));
    }
}
