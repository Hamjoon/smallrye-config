package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.NoSuchElementException;
import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_18_SUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Prepare a SmallRyeConfig instance containing a known property.
        // -----------------------------------------------------------------
        Properties props = new Properties();
        props.setProperty("my.int", "42");
        props.setProperty("my.bool", "true");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()               // keep default sources (system, env, …)
                .addDefaultInterceptors()          // keep default interceptors
                .withSources(new PropertiesConfigSource(props, "test-source")) // our test source
                .build();

        // -----------------------------------------------------------------
        // 1. Retrieve an Integer using a simple lambda converter.
        // -----------------------------------------------------------------
        Converter<Integer> intConverter = Integer::valueOf;
        Integer intValue = config.getValue("my.int", intConverter);
        assertEquals(Integer.valueOf(42), intValue);

        // -----------------------------------------------------------------
        // 2. Retrieve a Boolean using a simple lambda converter.
        // -----------------------------------------------------------------
        Converter<Boolean> boolConverter = Boolean::valueOf;
        Boolean boolValue = config.getValue("my.bool", boolConverter);
        assertTrue(boolValue);

        // -----------------------------------------------------------------
        // 3. Verify that a missing property results in NoSuchElementException.
        // -----------------------------------------------------------------
        try {
            config.getValue("missing.property", intConverter);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected – test passes
        }
    }
}
