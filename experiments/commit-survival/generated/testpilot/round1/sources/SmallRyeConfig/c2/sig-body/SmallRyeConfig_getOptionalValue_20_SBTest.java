package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_20_SBTest {

    @Test
    public void testGetOptionalValue() {
        // Build a SmallRyeConfig with a couple of known properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addKeyValue("my.int", "42")
                .addKeyValue("my.bool", "true")
                .build();

        // 1. Existing property – should return a present Optional with the converted value
        Optional<Integer> intOpt = config.getOptionalValue("my.int", Converters::toInteger);
        assertTrue("Optional should be present for existing key", intOpt.isPresent());
        assertEquals("Converted value should match the supplied property", Integer.valueOf(42), intOpt.get());

        // 2. Existing property with a different converter – Boolean conversion
        Optional<Boolean> boolOpt = config.getOptionalValue("my.bool", Converters::toBoolean);
        assertTrue("Optional should be present for existing boolean key", boolOpt.isPresent());
        assertEquals("Converted boolean value should be true", Boolean.TRUE, boolOpt.get());

        // 3. Missing property – should return an empty Optional
        Optional<String> missingOpt = config.getOptionalValue("non.existent", Converters::toString);
        assertFalse("Optional should be empty for a missing key", missingOpt.isPresent());

        // 4. Existing property but with an incompatible converter – should result in an empty Optional
        // The value "42" cannot be converted to a Boolean, so the optional should be empty.
        Optional<Boolean> badConversionOpt = config.getOptionalValue("my.int", Converters::toBoolean);
        assertFalse("Optional should be empty when conversion fails", badConversionOpt.isPresent());
    }
}
