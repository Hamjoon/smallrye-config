package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingNames#get(String, String)}.
 */
public class ConfigMappingNames_get_1_SUTest {

    @Test
    public void testGet() {
        // Normal usage – a non‑null, non‑empty set is returned and contains the expected PropertyName
        Set<PropertyName> result = ConfigMappingNames.get("my.mapping", "my.name");
        assertNotNull("Result must not be null", result);
        // The fully qualified property name is the concatenation of the mapping and the name
        PropertyName expected = PropertyName.of("my.mapping.my.name");
        assertThat("Result should contain the expected PropertyName", result, Matchers.hasItem(expected));

        // Passing a null mapping should raise a NullPointerException
        try {
            ConfigMappingNames.get(null, "someName");
            fail("Expected NullPointerException when mapping is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Passing a null name should raise a NullPointerException
        try {
            ConfigMappingNames.get("someMapping", null);
            fail("Expected NullPointerException when name is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Empty strings should still return a (possibly empty) set but must not throw
        Set<PropertyName> emptyResult = ConfigMappingNames.get("", "");
        assertNotNull("Result for empty strings must not be null", emptyResult);
        // In this edge case the expected property name is just a dot – verify that the set is empty
        assertTrue("Result for empty strings should be empty", emptyResult.isEmpty());
    }
}
