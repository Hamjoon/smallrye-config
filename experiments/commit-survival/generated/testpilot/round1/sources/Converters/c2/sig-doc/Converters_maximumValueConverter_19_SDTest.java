package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.eclipse.microprofile.config.ConfigException;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueConverter_19_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // Simple natural ordering comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;
        // Delegate converter that simply parses the string as an Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive maximum (value <= 10 is allowed) ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(comparator, delegate, 10, true);

        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // The maximum itself is accepted because the range is inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // A value greater than the maximum must cause a ConfigException
        try {
            inclusiveConverter.convert("11");
            fail("Expected ConfigException because 11 exceeds the inclusive maximum of 10");
        } catch (Exception e) {
            assertTrue("Exception should be a ConfigException", e instanceof ConfigException);
        }

        // ---------- Exclusive maximum (value < 10 is allowed) ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(comparator, delegate, 10, false);

        // Values below the maximum are still accepted
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));

        // The maximum itself is *not* accepted when the range is exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected ConfigException because 10 equals the exclusive maximum of 10");
        } catch (Exception e) {
            assertTrue("Exception should be a ConfigException", e instanceof ConfigException);
        }

        // A value greater than the maximum must also cause a ConfigException
        try {
            exclusiveConverter.convert("11");
            fail("Expected ConfigException because 11 exceeds the exclusive maximum of 10");
        } catch (Exception e) {
            assertTrue("Exception should be a ConfigException", e instanceof ConfigException);
        }
    }
}
