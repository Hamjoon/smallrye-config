package io.smallrye.config;

import org.junit.Test;

import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ConfigMappingNames_getNames_1_STest {

    @Test
    public void testGetNames() {
        // Build the expected nested map structure using plain strings (the API works with String keys/values)
        String innerKey = "my.prop";
        List<String> innerValues = Arrays.asList(
                "my.prop.sub1",
                "my.prop.sub2"
        );

        Map<String, List<String>> innerMap = new HashMap<>();
        innerMap.put(innerKey, innerValues);

        Map<String, Map<String, List<String>>> expected = new HashMap<>();
        expected.put("my.mapping", innerMap);

        // Create the ConfigMappingNames instance (the public factory method works with String based maps)
        ConfigMappingNames configMappingNames = ConfigMappingNames.of(expected);

        // Retrieve the map via getNames()
        Map<String, Map<String, List<String>>> actual = configMappingNames.getNames();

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
            actual.get("my.mapping").put("new.prop", Collections.emptyList());
            fail("Expected UnsupportedOperationException when modifying the inner map");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }

        // Verify that the list of values is unmodifiable
        try {
            actual.get("my.mapping").get(innerKey).add("my.prop.sub3");
            fail("Expected UnsupportedOperationException when modifying the list of values");
        } catch (UnsupportedOperationException expectedException) {
            // expected
        }
    }
}
