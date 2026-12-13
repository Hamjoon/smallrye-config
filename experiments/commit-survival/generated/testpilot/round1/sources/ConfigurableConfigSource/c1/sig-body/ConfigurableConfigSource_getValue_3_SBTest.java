package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getValue(String)}.
 * The method in the base class simply returns {@code null}, so the test verifies this behaviour
 * for a concrete (anonymous) subclass that supplies the minimal required abstract members.
 */
public class ConfigurableConfigSource_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Create a minimal concrete instance of ConfigurableConfigSource.
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        // The default implementation should return null for any key.
        assertNull("Expected getValue to return null for an unknown key", source.getValue("some.key"));
        assertNull("Expected getValue to return null when the key itself is null", source.getValue(null));
    }
}
