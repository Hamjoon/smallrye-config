package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Create the config source under test with an empty defaults map.
        // The constructor requires a Map<String,String> of default values.
        Map<String, String> defaults = Collections.emptyMap();
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Retrieve the property names
        Set<String> propertyNames = source.getPropertyNames();

        // The result must never be null
        assertNotNull("The set of property names must not be null", propertyNames);

        // The set should be consistent with the values returned by the source:
        // every name reported must have a non‑null value associated with it.
        for (String name : propertyNames) {
            String value = source.getValue(name);
            assertNotNull(
                "Property '" + name + "' is reported by getPropertyNames() but getValue() returned null",
                value);
        }

        // As a sanity check, the set should be immutable – attempts to modify it must fail.
        // This guards against accidental exposure of the internal mutable collection.
        try {
            propertyNames.add("should.not.be.allowed");
            fail("The set of property names should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
