package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_toString_26_SBTest {

    @Test
    public void testToString() {
        // Create a ConfigValue instance with known data.
        // The constructor signature matches the fields used in the toString implementation.
        ConfigValue configValue = new ConfigValue(
                "my.name",          // name
                "myValue",          // value
                "myRaw",            // rawValue
                "dev",              // profile
                "mySource",         // configSourceName
                100,                // configSourceOrdinal
                1,                  // configSourcePosition
                42                  // lineNumber
        );

        // Build the expected string exactly as the toString implementation defines it.
        String expected = "ConfigValue{"
                + "name='my.name'"
                + ", value='myValue'"
                + ", rawValue='myRaw'"
                + ", profile='dev'"
                + ", configSourceName='mySource'"
                + ", configSourceOrdinal=100"
                + ", configSourcePosition=1"
                + ", lineNumber=42"
                + '}';

        // Verify that toString returns the expected representation.
        assertEquals(expected, configValue.toString());
    }
}
