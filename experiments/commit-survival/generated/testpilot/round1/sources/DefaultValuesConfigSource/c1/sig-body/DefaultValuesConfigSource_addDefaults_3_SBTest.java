package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultValuesConfigSource#addDefaults(java.util.Map)}.
 */
public class DefaultValuesConfigSource_addDefaults_3_SBTest {

    @Test
    public void testAddDefaults() {
        // Arrange: create a spy of the class under test and a map with two entries
        DefaultValuesConfigSource source = Mockito.spy(new DefaultValuesConfigSource());

        Map<String, String> properties = new HashMap<>();
        properties.put("first.key", "firstValue");
        properties.put("second.key", "secondValue");

        // Act: invoke the method under test
        source.addDefaults(properties);

        // Assert: verify that addDefault was called once for each entry with the correct arguments
        Mockito.verify(source).addDefault("first.key", "firstValue");
        Mockito.verify(source).addDefault("second.key", "secondValue");

        // No other interactions (e.g., no extra calls to addDefault)
        Mockito.verifyNoMoreInteractions(source);
    }
}
