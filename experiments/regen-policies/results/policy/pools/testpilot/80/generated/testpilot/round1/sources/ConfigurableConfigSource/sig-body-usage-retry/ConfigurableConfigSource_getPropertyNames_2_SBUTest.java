package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Test for {@link ConfigurableConfigSource#getPropertyNames()}.
 */
public class ConfigurableConfigSource_getPropertyNames_2_SBUTest {

    /**
     * Simple {@link ConfigurableConfigSource} implementation that delegates to a backing {@link Map}.
     */
    private static final class SimpleConfigSource extends ConfigurableConfigSource {
        SimpleConfigSource(final Map<String, String> configuration) {
            super(configuration);
        }

        @Override
        public String getName() {
            return "simple-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a backing map with known keys
        final Map<String, String> backingMap = new HashMap<>();
        backingMap.put("my.prop.one", "123");
        backingMap.put("my.prop.two", "456");
        backingMap.put("my.prop.three", "789");

        final ConfigurableConfigSource source = new SimpleConfigSource(backingMap);

        // Act: retrieve the property names
        final Set<String> propertyNames = source.getPropertyNames();

        // Assert: the returned set contains exactly the keys we put in
        assertEquals("Unexpected number of property names", 3, propertyNames.size());
        assertTrue("Missing property name: my.prop.one", propertyNames.contains("my.prop.one"));
        assertTrue("Missing property name: my.prop.two", propertyNames.contains("my.prop.two"));
        assertTrue("Missing property name: my.prop.three", propertyNames.contains("my.prop.three"));
    }
}
