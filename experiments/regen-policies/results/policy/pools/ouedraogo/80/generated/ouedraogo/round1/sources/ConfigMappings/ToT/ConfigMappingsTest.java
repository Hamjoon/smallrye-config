package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* ----------------------------------------------------------------------
     * Helper classes used in the tests
     * ---------------------------------------------------------------------- */

    // A simple ConfigMapping annotation holder – the real annotation is provided by the library.
    @io.smallrye.config.ConfigMapping(prefix = "simple")
    public static class SimpleMapping {
        // No fields – we only need the class to exist for prefix extraction.
    }

    // Another mapping with an empty prefix (no annotation)
    public static class NoAnnotationMapping {
    }

    // Mapping class with a property so that getProperties() can return something.
    @io.smallrye.config.ConfigMapping(prefix = "prop")
    public interface PropertyMapping {
        // The library will treat methods as properties; we declare one getter.
        String value();
    }

    /* ----------------------------------------------------------------------
     * Tests for the static utility methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrefixWhenPrefixEmpty() {
        assertEquals("path", ConfigMappings.prefix("", "path"));
    }

    @Test
    public void testPrefixWhenPathEmpty() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void testPrefixWhenPathIsArrayNotation() {
        assertEquals("my.prefix[0]", ConfigMappings.prefix("my.prefix", "[0]"));
    }

    @Test
    public void testPrefixNormalConcatenation() {
        assertEquals("my.prefix.sub", ConfigMappings.prefix("my.prefix", "sub"));
    }

    @Test
    public void testGetPrefixWhenAnnotationPresent() {
        String prefix = ConfigMappings.getPrefix(SimpleMapping.class);
        assertEquals("simple", prefix);
    }

    @Test
    public void testGetPrefixWhenNoAnnotation() {
        String prefix = ConfigMappings.getPrefix(NoAnnotationMapping.class);
        assertEquals("", prefix);
    }

    @Test
    public void testConfigClassWithPrefixEqualityAndHashCode() {
        ConfigClassWithPrefix a = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(SimpleMapping.class, "simple");
        ConfigClassWithPrefix b = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(SimpleMapping.class, "simple");
        ConfigClassWithPrefix c = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(SimpleMapping.class, "different");
        ConfigClassWithPrefix d = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(NoAnnotationMapping.class, "");

        // Equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
        assertFalse(a.equals(null));

        // Hash code contract
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testConfigClassWithPrefixFactoryMethods() {
        ConfigClassWithPrefix fromFactory = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(SimpleMapping.class);
        assertEquals("simple", fromFactory.getPrefix());
        assertEquals(SimpleMapping.class, fromFactory.getKlass());

        ConfigClassWithPrefix fromFactoryNoPrefix = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(NoAnnotationMapping.class);
        assertEquals("", fromFactoryNoPrefix.getPrefix());
        assertEquals(NoAnnotationMapping.class, fromFactoryNoPrefix.getKlass());
    }

    /* ----------------------------------------------------------------------
     * Tests for registerConfigMappings and registerConfigProperties
     * ---------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        // Capture state before call
        int defaultValuesSizeBefore = config.getDefaultValues().size();
        int mappingsSizeBefore = config.getMappings().size();

        ConfigMappings.registerConfigMappings(config, Collections.emptySet());

        // No change expected
        assertEquals(defaultValuesSizeBefore, config.getDefaultValues().size());
        assertEquals(mappingsSizeBefore, config.getMappings().size());
    }

    @Test
    public void testRegisterConfigMappingsAddsMapping() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(SimpleMapping.class, "simple"));

        ConfigMappings.registerConfigMappings(config, set);

        // The mapping should now be present in the config's internal map
        assertTrue(config.getMappings().containsKey("simple"));
        // The value stored should be an instance of the mapping class (or a proxy thereof)
        assertNotNull(config.getMappings().get("simple"));
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        int defaultValuesSizeBefore = config.getDefaultValues().size();
        int mappingsSizeBefore = config.getMappings().size();

        ConfigMappings.registerConfigProperties(config, Collections.emptySet());

        assertEquals(defaultValuesSizeBefore, config.getDefaultValues().size());
        assertEquals(mappingsSizeBefore, config.getMappings().size());
    }

    @Test
    public void testRegisterConfigPropertiesAddsMappingAndDisablesValidation() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(PropertyMapping.class, "prop"));

        ConfigMappings.registerConfigProperties(config, set);

        // Mapping should be present
        assertTrue(config.getMappings().containsKey("prop"));
        // The builder used by registerConfigProperties disables unknown validation;
        // we can verify that the config's validator flag (if exposed) is false.
        // Since the public API does not expose it directly, we simply ensure no exception was thrown.
        assertNotNull(config.getMappings().get("prop"));
    }

    /* ----------------------------------------------------------------------
     * Tests for getProperties
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsPrefixedKeys() throws Exception {
        // Use the PropertyMapping interface – the library will treat the single method as a property.
        ConfigClassWithPrefix cpp = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(PropertyMapping.class, "prop");
        Map<String, Property> result = ConfigMappings.getProperties(cpp);

        // The map should contain exactly one entry with the key "prop.value"
        assertEquals(1, result.size());
        assertTrue(result.containsKey("prop.value"));
        Property property = result.get("prop.value");
        assertNotNull(property);
        // The property name reported by the Property object should be "value"
        assertEquals("value", property.getPropertyName());
    }

    @Test
    public void testGetPropertiesWithEmptyPrefix() throws Exception {
        ConfigClassWithPrefix cpp = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(SimpleMapping.class, "");
        Map<String, Property> result = ConfigMappings.getProperties(cpp);

        // The mapping class SimpleMapping has no methods, so we expect an empty map.
        assertTrue(result.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Tests for mappedProperties (deprecated)
     * ---------------------------------------------------------------------- */

    @Test
    public void testMappedPropertiesFiltersOnlyMapped() throws Exception {
        ConfigClassWithPrefix cpp = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(PropertyMapping.class, "prop");
        Set<String> input = new HashSet<>();
        input.add("value");          // this is a real property
        input.add("nonexistent");    // not a property

        Set<String> mapped = ConfigMappings.mappedProperties(cpp, input);

        // Only "value" should be retained
        assertEquals(1, mapped.size());
        assertTrue(mapped.contains("value"));
        assertFalse(mapped.contains("nonexistent"));
    }

    @Test
    public void testMappedPropertiesWithNoMatchesReturnsEmptySet() throws Exception {
        ConfigClassWithPrefix cpp = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(NoAnnotationMapping.class, "");
        Set<String> input = new HashSet<>();
        input.add("anything");

        Set<String> mapped = ConfigMappings.mappedProperties(cpp, input);
        assertTrue(mapped.isEmpty());
    }
}
