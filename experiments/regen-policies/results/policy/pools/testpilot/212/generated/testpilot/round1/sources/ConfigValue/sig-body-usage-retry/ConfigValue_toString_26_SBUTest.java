package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ConfigValue#toString()} implementation.
 */
public class ConfigValue_toString_26_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Sample data for all fields
        String name = "my.name";
        String value = "myValue";
        String rawValue = "raw";
        String profile = "dev";
        String configSourceName = "mySource";
        int configSourceOrdinal = 100;
        int configSourcePosition = 1;
        int lineNumber = 42;

        // Minimal ConfigSource implementation that returns the required name and ordinal
        ConfigSource configSource = new ConfigSource() {
            @Override
            public String getName() {
                return configSourceName;
            }

            @Override
            public int getOrdinal() {
                return configSourceOrdinal;
            }

            @Override
            public java.util.Map<String, String> getProperties() {
                return java.util.Collections.emptyMap();
            }
        };

        // Use reflection to obtain the (likely) package‑private constructor of ConfigValueImpl
        Constructor<ConfigValue> ctor = ConfigValue.class.getDeclaredConstructor(
                String.class, String.class, String.class, String.class,
                ConfigSource.class, int.class, int.class);
        ctor.setAccessible(true);
        ConfigValue configValue = ctor.newInstance(
                name, value, rawValue, profile,
                configSource, configSourcePosition, lineNumber);

        // Expected string as defined in ConfigValue#toString()
        String expected = "ConfigValue{"
                + "name='my.name'"
                + ", value='myValue'"
                + ", rawValue='raw'"
                + ", profile='dev'"
                + ", configSourceName='mySource'"
                + ", configSourceOrdinal=100"
                + ", configSourcePosition=1"
                + ", lineNumber=42"
                + '}';

        assertEquals("ConfigValue#toString() should produce the expected representation",
                expected, configValue.toString());
    }
}
