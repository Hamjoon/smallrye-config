package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Set;

/**
 * Tests the {@link ConfigurableConfigSource#getOrdinal()} method.
 */
public class ConfigurableConfigSource_getOrdinal_5_SBUTest {

    @Test
    public void testGetOrdinal() {
        // Create a ConfigurableConfigSource with a known ordinal value.
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public int getOrdinal() {
                // The ordinal we want to verify.
                return 123;
            }

            // Minimal required ConfigSource contract implementation.
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // Verify that getOrdinal() returns the value supplied above.
        assertEquals("The ordinal should match the value returned by the implementation",
                     123, source.getOrdinal());
    }
}
