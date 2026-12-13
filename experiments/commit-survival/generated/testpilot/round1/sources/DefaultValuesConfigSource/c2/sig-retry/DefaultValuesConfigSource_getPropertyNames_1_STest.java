package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link DefaultValuesConfigSource#getPropertyNames()}.
 *
 * The implementation of {@code getPropertyNames()} in {@code DefaultValuesConfigSource}
 * simply returns the key set of the underlying properties map. By spying on an
 * instance and stubbing {@code getProperties()} we can verify that the method
 * returns exactly those keys and that the returned set is immutable.
 */
public class DefaultValuesConfigSource_getPropertyNames_1_STest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a deterministic map of properties
        Map<String, String> stubProperties = new LinkedHashMap<>();
        stubProperties.put("first.prop", "value1");
        stubProperties.put("second.prop", "value2");
        stubProperties.put("third.prop", "value3");

        // DefaultValuesConfigSource does not have a no‑arg constructor.
        // Use the constructor that accepts a map of defaults (empty is fine here)
        // and then spy on the instance so we can stub getProperties().
        DefaultValuesConfigSource source = Mockito.spy(new DefaultValuesConfigSource(Collections.emptyMap()));

        // Stub getProperties() to return our deterministic map
        Mockito.doReturn(stubProperties).when(source).getProperties();

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set matches the keys of the stubbed map
        assertEquals("The set of property names should match the map's key set",
                stubProperties.keySet(), propertyNames);
        assertThat("The set should contain exactly the expected property names",
                propertyNames, Matchers.containsInAnyOrder("first.prop", "second.prop", "third.prop"));

        // The returned set should be unmodifiable – attempts to modify it must fail
        try {
            propertyNames.add("new.prop");
            fail("Expected UnsupportedOperationException when modifying the returned set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
