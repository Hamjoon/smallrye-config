package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingNames_hasAnyName_3_STest {

    @Test
    public void testHasAnyName() {
        // Prepare a mapping: "my.path" can be addressed by "my.path" and "my.alt"
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        PropertyName key = new PropertyName("my.path");
        List<PropertyName> alternatives = Arrays.asList(
                new PropertyName("my.path"),
                new PropertyName("my.alt"));
        mappings.put(key, alternatives);

        ConfigMappingNames configMappingNames = new ConfigMappingNames();

        // 1. Positive match – one of the supplied names is present in the alternatives list
        boolean resultTrue = configMappingNames.hasAnyName(
                mappings,
                "my.path",
                Arrays.asList("my.alt", "does.not.exist"));
        assertTrue("Expected true when at least one name matches the mapping", resultTrue);

        // 2. Negative match – none of the supplied names match the alternatives list
        boolean resultFalse = configMappingNames.hasAnyName(
                mappings,
                "my.path",
                Collections.singletonList("unknown"));
        assertFalse("Expected false when no supplied name matches the mapping", resultFalse);

        // 3. Path not present in the map – should also return false regardless of names
        boolean resultPathMissing = configMappingNames.hasAnyName(
                mappings,
                "non.existent.path",
                Arrays.asList("my.path", "my.alt"));
        assertFalse("Expected false when the path is not present in the mappings", resultPathMissing);
    }
}
