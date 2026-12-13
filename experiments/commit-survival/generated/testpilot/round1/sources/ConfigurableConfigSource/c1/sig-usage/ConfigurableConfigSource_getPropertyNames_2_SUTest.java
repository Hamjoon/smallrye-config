package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

public class ConfigurableConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a simple mutable configuration map
        Map<String, String> configuration = new HashMap<>();
        configuration.put("my.prop", "1234");
        configuration.put("another.prop", "5678");

        // Create a ConfigurableConfigSource that delegates to the map
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public int getOrdinal() {
                return 275;
            }

            @Override
            public Set<String> getPropertyNames() {
                // The contract of ConfigurableConfigSource#getPropertyNames is to return the key set
                return configuration.keySet();
            }

            @Override
            public String getValue(String propertyName) {
                return configuration.get(propertyName);
            }
        };

        // Act: retrieve the property names
        Set<String> propertyNames = source.getPropertyNames();

        // Assert: the set contains exactly the keys we put in the map
        assertNotNull("Property names set should not be null", propertyNames);
        assertEquals("Property names set should contain exactly 2 entries", 2, propertyNames.size());
        assertThat("Property names set should contain the expected keys",
                propertyNames, Matchers.containsInAnyOrder("my.prop", "another.prop"));
    }
}
