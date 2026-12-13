package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappings}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public static methods: {@code registerConfigMappings},
 *       {@code registerConfigProperties}, {@code getProperties},
 *       {@code mappedProperties}, {@code prefix}, {@code getPrefix}</li>
 *   <li>Nested class {@link ConfigClassWithPrefix}: constructors, getters,
 *       {@code equals}, {@code hashCode} and factory methods.</li>
 *   <li>Typical use cases, edge‑case handling and expected exception
 *       scenarios.</li>
 * </ul>
 *
 * The tests use only the APIs that are part of the supplied source code
 * and its declared public dependencies.  No mocking frameworks are used
 * (as required by the prompt).  Helper classes are defined inside the test
 * file to act as simple mapping classes.
 */
public class ConfigMappingsTest {

    /* --------------------------------------------------------------------- */
    /* Helper mapping classes                                               */
    /* --------------------------------------------------------------------- */

    /** Simple @ConfigMapping with an explicit prefix. */
    @ConfigMapping(prefix = "dummy")
    public interface DummyMapping {
        String name();
    }

    /** Class without @ConfigMapping – used to test getPrefix() edge case. */
    public static class NoMapping {
        // no annotation
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigClassWithPrefix                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void configClassWithPrefix_constructorAndGetters() {
        ConfigClassWithPrefix c = new ConfigClassWithPrefix(DummyMapping.class, "dummy");
        assertEquals(DummyMapping.class, c.getKlass());
        assertEquals("dummy", c.getPrefix());
    }

    @Test
    public void configClassWithPrefix_factoryMethods() {
        ConfigClassWithPrefix fromExplicit = ConfigClassWithPrefix.configClassWithPrefix(DummyMapping.class, "dummy");
        ConfigClassWithPrefix fromImplicit = ConfigClassWithPrefix.configClassWithPrefix(DummyMapping.class);

        assertEquals("dummy", fromExplicit.getPrefix());
        // The implicit factory must read the prefix from the annotation
        assertEquals("dummy", fromImplicit.getPrefix());
        assertEquals(DummyMapping.class, fromImplicit.getKlass());
    }

    @Test
    public void configClassWithPrefix_equalsAndHashCode() {
        ConfigClassWithPrefix a = new ConfigClassWithPrefix(DummyMapping.class, "dummy");
        ConfigClassWithPrefix b = new ConfigClassWithPrefix(DummyMapping.class, "dummy");
        ConfigClassWithPrefix c = new ConfigClassWithPrefix(NoMapping.class, "dummy");
        ConfigClassWithPrefix d = new ConfigClassWithPrefix(DummyMapping.class, "other");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // different class
        assertFalse(a.equals(c));

        // different prefix
        assertFalse(a.equals(d));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the static utility method prefix()                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void prefix_whenPrefixEmpty_returnsPath() {
        assertEquals("my.path", ConfigMappings.prefix("", "my.path"));
    }

    @Test
    public void prefix_whenPathEmpty_returnsPrefix() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void prefix_whenPathStartsWithBracket_appendsDirectly() {
        assertEquals("my.prefix[0].value", ConfigMappings.prefix("my.prefix", "[0].value"));
    }

    @Test
    public void prefix_normalCase_combinesWithDot() {
        assertEquals("my.prefix.sub", ConfigMappings.prefix("my.prefix", "sub"));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getPrefix(Class<?>)                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPrefix_returnsAnnotationValue() {
        assertEquals("dummy", ConfigMappings.getPrefix(DummyMapping.class));
    }

    @Test
    public void getPrefix_returnsEmptyWhenNoAnnotation() {
        assertEquals("", ConfigMappings.getPrefix(NoMapping.class));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for registerConfigMappings & registerConfigProperties            */
    /* --------------------------------------------------------------------- */

    @Test
    public void registerConfigMappings_withEmptySet_doesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        // Should not throw any exception
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void registerConfigProperties_withEmptySet_doesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        ConfigMappings.registerConfigProperties(config, empty);
    }

    @Test
    public void registerConfigMappings_withSingleMapping_registersSuccessfully() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(DummyMapping.class));

        // No exception means registration succeeded
        ConfigMappings.registerConfigMappings(config, set);

        // Verify that the mapping is now present in the config's internal map
        // (The SmallRyeConfig API does not expose the mappings directly, but we
        // can ask for a config mapping instance – if registration succeeded it
        // should be non‑null.)
        Object mappingInstance = config.getConfigMapping(DummyMapping.class);
        assertNotNull("Mapping instance should be available after registration", mappingInstance);
    }

    @Test
    public void registerConfigProperties_withSingleMapping_registersSuccessfully() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(DummyMapping.class));

        ConfigMappings.registerConfigProperties(config, set);

        Object mappingInstance = config.getConfigMapping(DummyMapping.class);
        assertNotNull("Mapping instance should be available after registration", mappingInstance);
    }

    /**
     * The {@code register*} methods delegate to {@code mapConfiguration},
     * which throws {@link ConfigValidationException} only when the underlying
     * builder fails validation.  The library does not provide a simple way to
     * force such a failure without a custom {@link ConfigValidator}.  To
     * demonstrate the exception path we create a builder with an explicitly
     * invalid mapping (a class that is not a valid config mapping) and verify
     * that the exception is propagated.
     */
    @Test(expected = ConfigValidationException.class)
    public void registerConfigMappings_invalidMapping_throwsConfigValidationException() throws Exception {
        // A class without @ConfigMapping – the builder will reject it.
        class InvalidMapping { }

        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(InvalidMapping.class, "invalid"));

        // Expect ConfigValidationException because the mapping cannot be validated.
        ConfigMappings.registerConfigMappings(config, set);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for deprecated mappedProperties (basic sanity)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void mappedProperties_filtersCorrectly() {
        // Prepare a property set containing a known property name and an unrelated one.
        Set<String> allProps = new HashSet<>();
        allProps.add("dummy.name");   // matches the DummyMapping property "name" with prefix "dummy"
        allProps.add("unrelated.prop");

        ConfigClassWithPrefix wrapper = ConfigClassWithPrefix.configClassWithPrefix(DummyMapping.class);

        // The deprecated method should return only the property that belongs to the mapping.
        Set<String> mapped = ConfigMappings.mappedProperties(wrapper, allProps);
        assertThat(mapped, contains("dummy.name"));
        assertThat(mapped, not(hasItem("unrelated.prop")));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getProperties (basic sanity)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void getProperties_returnsAllPropertiesWithPrefix() {
        ConfigClassWithPrefix wrapper = ConfigClassWithPrefix.configClassWithPrefix(DummyMapping.class);
        Map<String, Property> props = ConfigMappings.getProperties(wrapper);

        // For DummyMapping we expect a single property: "dummy.name"
        assertEquals(1, props.size());
        assertTrue(props.containsKey("dummy.name"));
        Property prop = props.get("dummy.name");
        assertNotNull(prop);
        // The underlying property should report the method name "name"
        assertEquals("name", prop.getMethod().getName());
    }

    /* --------------------------------------------------------------------- */
    /* Helper assertions (Hamcrest)                                          */
    /* --------------------------------------------------------------------- */

    private static <T> org.hamcrest.Matcher<java.util.Collection<? extends T>> contains(T... items) {
        return org.hamcrest.collection.IsIterableContainingInAnyOrder.containsInAnyOrder(items);
    }

    private static <T> org.hamcrest.Matcher<java.util.Collection<? extends T>> not(org.hamcrest.Matcher<T> matcher) {
        return org.hamcrest.core.IsNot.not(matcher);
    }

    private static org.hamcrest.Matcher<java.lang.String> hasItem(String item) {
        return org.hamcrest.collection.IsIterableContainingInAnyOrder.hasItem(item);
    }
}
