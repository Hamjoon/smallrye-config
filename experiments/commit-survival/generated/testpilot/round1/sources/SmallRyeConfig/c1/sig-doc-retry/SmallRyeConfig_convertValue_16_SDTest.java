package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SmallRyeConfig_convertValue_16_SDTest {

    @Test
    public void testConvertValue() {
        // -----------------------------------------------------------------
        // 1. Successful conversion of a non‑null value
        // -----------------------------------------------------------------
        ConfigValue cv = new ConfigValueImpl("my.prop", "42", "test-source", 100);

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // we do not really need any source for this test
                .build();

        Integer intResult = config.convertValue(cv, (Converter<Integer>) Integer::valueOf);
        assertEquals(Integer.valueOf(42), intResult);

        // -----------------------------------------------------------------
        // 2. Converter returns null → should result in NoSuchElementException
        // -----------------------------------------------------------------
        Converter<String> nullReturningConverter = s -> null;
        try {
            config.convertValue(cv, nullReturningConverter);
            fail("Expected NoSuchElementException when converter returns null");
        } catch (NoSuchElementException expected) {
            // expected exception
        }

        // -----------------------------------------------------------------
        // 3. Converter throws IllegalArgumentException → should be propagated
        // -----------------------------------------------------------------
        Converter<Integer> illegalConverter = s -> {
            throw new IllegalArgumentException("cannot convert");
        };
        try {
            config.convertValue(cv, illegalConverter);
            fail("Expected IllegalArgumentException from the converter");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
