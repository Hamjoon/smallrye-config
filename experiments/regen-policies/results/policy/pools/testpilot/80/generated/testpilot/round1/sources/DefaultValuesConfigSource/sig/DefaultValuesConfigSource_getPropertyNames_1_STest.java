package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_STest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a map with a few distinct property names
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop.one", "value1");
        defaults.put("my.prop.two", "value2");
        defaults.put("my.prop.three", "value3");

        // Create the config source – the constructor that accepts a map is part of the public API
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(defaults);

        // Retrieve the property names
        Set<String> propertyNames = source.getPropertyNames();

        // The set must contain exactly the keys we supplied, no more, no less
        assertThat(propertyNames, is(equalTo(defaults.keySet())));

        // The returned set should be unmodifiable – attempts to modify it must fail
        try {
            propertyNames.add("new.prop");
            fail("Expected UnsupportedOperationException when modifying the returned set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Verify that the source still reports the original keys after the failed modification attempt
        assertThat(source.getPropertyNames(), is(equalTo(defaults.keySet())));
    }
}
