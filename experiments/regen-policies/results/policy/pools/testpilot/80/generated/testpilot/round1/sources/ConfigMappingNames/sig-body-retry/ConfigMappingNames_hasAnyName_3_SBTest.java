package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConfigMappingNames_hasAnyName_3_SBTest {

    @Test
    public void testHasAnyName() {
        // Prepare a map of mappings: key is the path, value is the list of property names under that path
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();

        // The path we will query
        String path = "my.prefix";

        // Create PropertyName instances for the key and the values
        PropertyName key = PropertyName.name(path);
        List<PropertyName> values = Arrays.asList(
                PropertyName.name("my.prefix.foo"),
                PropertyName.name("my.prefix.bar")
        );

        mappings.put(key, values);

        // Instance of the class containing the method under test
        ConfigMappingNames configMappingNames = new ConfigMappingNames();

        // Case 1: iterable contains a name that matches the path and is present in the mapping list → true
        Iterable<String> namesContainingMatch = Arrays.asList(
                "my.prefix.foo",          // exact match
                "other.prefix.baz"
        );
        assertTrue("Expected true when a matching name is present",
                configMappingNames.hasAnyName(mappings, path, namesContainingMatch));

        // Case 2: iterable contains names that start with the path but are NOT in the mapping list → false
        Iterable<String> namesNoMatch = Arrays.asList(
                "my.prefix.baz",          // starts with path but not in list
                "my.prefix.qux"
        );
        assertFalse("Expected false when no matching name is present",
                configMappingNames.hasAnyName(mappings, path, namesNoMatch));

        // Case 3: iterable contains names that do NOT start with the path → false
        Iterable<String> namesWrongPrefix = Arrays.asList(
                "other.prefix.foo",
                "another.prefix.bar"
        );
        assertFalse("Expected false when names do not start with the given path",
                configMappingNames.hasAnyName(mappings, path, namesWrongPrefix));

        // Case 4: mappings does not contain the path key → false
        Iterable<String> anyNames = Collections.singletonList("my.prefix.foo");
        assertFalse("Expected false when the mappings map does not contain the path key",
                configMappingNames.hasAnyName(Collections.emptyMap(), path, anyNames));
    }
}
