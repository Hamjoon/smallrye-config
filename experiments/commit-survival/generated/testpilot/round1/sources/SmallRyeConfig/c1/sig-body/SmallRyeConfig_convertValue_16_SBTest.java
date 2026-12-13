package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_16_SBTest {

    @Test
    public void testConvertValue() {
        // set a system property that the config will read
        System.setProperty("test.int", "42");

        // build a SmallRyeConfig that includes the default sources (system properties, env, etc.)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // -----------------------------------------------------------------
        // 1) Successful conversion of a present property
        // -----------------------------------------------------------------
        ConfigValue present = config.getConfigValue("test.int");
        assertNotNull("ConfigValue for existing key must not be null", present);
        assertEquals("42", present.getValue());

        Integer converted = config.convertValue(present, Converters.newConverter(Integer.class));
        assertEquals(Integer.valueOf(42), converted);

        // -----------------------------------------------------------------
        // 2) Missing property – should result in NoSuchElementException
        // -----------------------------------------------------------------
        ConfigValue missing = config.getConfigValue("non.existent.property");
        assertNotNull("ConfigValue for missing key must not be null", missing);
        assertNull("Missing ConfigValue must have null value", missing.getValue());

        try {
            config.convertValue(missing, Converters.newConverter(Integer.class));
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException e) {
            // the message should contain the property name
            assertTrue(e.getMessage().contains("non.existent.property"));
        } finally {
            // clean up the system property we added
            System.clearProperty("test.int");
        }
    }
}
