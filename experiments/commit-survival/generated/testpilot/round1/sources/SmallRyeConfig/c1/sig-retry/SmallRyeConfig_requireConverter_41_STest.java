package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_requireConverter_41_STest {

    // A simple class for which no built‑in converter exists.
    private static class NoConverterClass {
    }

    @Test
    public void testRequireConverter() {
        // Build a SmallRyeConfig instance – the builder registers the built‑in converters automatically.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -----------------------------------------------------------------
        // Positive case: a built‑in converter (e.g. Integer) must be present.
        // -----------------------------------------------------------------
        Converter<Integer> intConverter = config.requireConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        Integer converted = intConverter.convert("42");
        assertEquals("Converter should correctly convert a numeric string", Integer.valueOf(42), converted);

        // -----------------------------------------------------------------
        // Negative case: a type without a registered converter must cause an
        // IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            config.requireConverter(NoConverterClass.class);
            fail("requireConverter should have thrown IllegalArgumentException for an unknown type");
        } catch (IllegalArgumentException expected) {
            // Expected path – optionally verify the message contains the class name.
            assertTrue("Exception message should mention the missing type",
                    expected.getMessage().contains(NoConverterClass.class.getName()));
        }
    }
}
