package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // ConfigValue with a concrete (non‑null) value
        ConfigValue withValue = ConfigValue.builder()
                .withName("example.property")
                .withValue("expectedValue")
                .withSourceName("exampleSource")
                .withSourceOrdinal(300)
                .build();

        assertEquals("expectedValue", withValue.getValue());

        // ConfigValue where the stored value is null – getValue() should return null
        ConfigValue withNull = ConfigValue.builder()
                .withName("null.property")
                .withValue(null)
                .withSourceName("exampleSource")
                .withSourceOrdinal(300)
                .build();

        assertNull(withNull.getValue());
    }
}
