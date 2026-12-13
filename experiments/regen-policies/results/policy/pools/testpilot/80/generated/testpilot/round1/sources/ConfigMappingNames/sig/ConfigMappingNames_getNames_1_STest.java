package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ConfigMappingNames_getNames_1_STest {

    @Test
    public void testGetNames() {
        // Build the expected nested map structure
        PropertyName innerKey = PropertyName.of("my.prop");
        List<PropertyName> innerValues = Arrays.asList(
                PropertyName.of("my.prop.sub1"),
                PropertyName.of("my.prop.sub2")
        );

        Map<PropertyName, List<PropertyName>> innerMap = new HashMap<>();
        innerMap.put(innerKey, innerValues);

        Map<String, Map<PropertyName, List<PropertyName>>> expected = new HashMap<>();
        expected.put("my.mapping", innerMap);

        // Create the ConfigMappingNames instance (using the public factory method)
        ConfigMappingNames configMappingNames = ConfigMappingNames.of(expected);

        // Retrieve the map via getNames()
        Map<String, Map<PropertyName, List<PropertyName>>> actual = configMappingNames.getNames();

        // Verify that the returned map is equal to the one we supplied
        assertThat(actual, is(equalTo(expected)));

        // Verify that the outer map is unmodifiable
        try {
            actual.put("another.mapping", Collections.emptyMap());
            fail("Expected UnsupportedOperationException when modifying the outer map");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }

        // Verify that the inner map is also unmodifiable
        try {
            actual.get("my.mapping").put(PropertyName.of("new.prop"), Collections.emptyList());
            fail("Expected UnsupportedOperationException when modifying the inner map");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }

        // Verify that the list of PropertyName values is unmodifiable
        try {
            actual.get("my.mapping").get(innerKey).add(PropertyName.of("my.prop.sub3"));
            fail("Expected UnsupportedOperationException when modifying the list of PropertyName values");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }
    }
}
