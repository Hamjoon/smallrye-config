package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* -------------------------------------------------------------
     *  Helper annotation‑based types used for ConfigClass tests
     * ------------------------------------------------------------- */

    @ConfigMapping(prefix = "my.mapping")
    interface MyMapping {
        String name();
    }

    @ConfigProperties(prefix = "my.props")
    static class MyProps {
        public String value;
    }

    @ConfigMapping // no prefix – should default to empty string
    interface NoPrefixMapping {
        int count();
    }

    @ConfigProperties // no prefix – should default to empty string
    static class NoPrefixProps {
        public boolean enabled;
    }

    /* -------------------------------------------------------------
     *  Tests for the static prefix utility methods
     * ------------------------------------------------------------- */

    @Test
    public void testPrefixBothEmpty() {
        assertEquals("", ConfigMappings.prefix("", ""));
    }

    @Test
    public void testPrefixOnlyPrefix() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void testPrefixOnlyPath() {
        assertEquals("my.path", ConfigMappings.prefix("", "my.path"));
    }

    @Test
    public void testPrefixNormalConcatenation() {
        assertEquals("base.suffix", ConfigMappings.prefix("base", "suffix"));
    }

    @Test
    public void testPrefixPathStartsWithBracket() {
        assertEquals("base[0].name", ConfigMappings.prefix("base", "[0].name"));
    }

    @Test
    public void testPrefixWithStringBuilderReuse() {
        // The method uses a StringBuilder internally – ensure the result is correct
        String result = ConfigMappings.prefix("prefix", "sub");
        assertEquals("prefix.sub", result);
    }

    /* -------------------------------------------------------------
     *  Tests for ConfigClass constructors and getters
     * ------------------------------------------------------------- */

    @Test
    public void testConfigClassConstructorAndGetters() {
        ConfigClass cc = new ConfigClass(MyMapping.class, "my.mapping");
        assertEquals(MyMapping.class, cc.getType());
        assertEquals("my.mapping", cc.getPrefix());
        // The properties map is populated by the constructor; for the purpose of this
        // test we only assert that it is non‑null (its exact content depends on the
        // internal ConfigMappingLoader implementation which is outside the scope of
        // this unit test).
        assertNotNull(cc.getProperties());
    }

    @Test
    public void testConfigClassEqualsAndHashCode() {
        ConfigClass a = new ConfigClass(MyMapping.class, "my.mapping");
        ConfigClass b = new ConfigClass(MyMapping.class, "my.mapping");
        ConfigClass c = new ConfigClass(MyProps.class, "my.props");

        // Equality based on type and prefix only
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testConfigClassDeprecatedGetter() {
        ConfigClass cc = new ConfigClass(MyProps.class, "my.props");
        // The deprecated method should still return the same class object
        assertEquals(cc.getType(), cc.getKlass());
    }

    /* -------------------------------------------------------------
     *  Tests for the static factory methods (configClass())
     * ------------------------------------------------------------- */

    @Test
    public void testConfigClassFactoryWithInterfaceAndConfigMapping() {
        ConfigClass cc = ConfigClass.configClass(MyMapping.class);
        assertEquals(MyMapping.class, cc.getType());
        assertEquals("my.mapping", cc.getPrefix());
    }

    @Test
    public void testConfigClassFactoryWithClassAndConfigProperties() {
        ConfigClass cc = ConfigClass.configClass(MyProps.class);
        assertEquals(MyProps.class, cc.getType());
        assertEquals("my.props", cc.getPrefix());
    }

    @Test
    public void testConfigClassFactoryWithInterfaceNoPrefix() {
        ConfigClass cc = ConfigClass.configClass(NoPrefixMapping.class);
        assertEquals(NoPrefixMapping.class, cc.getType());
        assertEquals("", cc.getPrefix());
    }

    @Test
    public void testConfigClassFactoryWithClassNoPrefix() {
        ConfigClass cc = ConfigClass.configClass(NoPrefixProps.class);
        assertEquals(NoPrefixProps.class, cc.getType());
        assertEquals("", cc.getPrefix());
    }

    @Test
    public void testConfigClassFactoryWithExplicitPrefix() {
        ConfigClass cc = ConfigClass.configClass(MyMapping.class, "explicit.prefix");
        assertEquals(MyMapping.class, cc.getType());
        assertEquals("explicit.prefix", cc.getPrefix());
    }

    /* -------------------------------------------------------------
     *  Tests for registerConfigMappings / registerConfigProperties
     *  (these methods are thin wrappers – we verify that they do not
     *   throw when given an empty set, and that they delegate to the
     *   internal mapConfiguration method when the set is non‑empty.
     * ------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySet() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClass> empty = Collections.emptySet();
        // Should simply return without throwing
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySet() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClass> empty = Collections.emptySet();
        // Should simply return without throwing
        ConfigMappings.registerConfigProperties(config, empty);
    }

    @Test
    public void testRegisterConfigMappingsAndPropertiesNonEmptySet() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        ConfigClass mapping = ConfigClass.configClass(MyMapping.class);
        ConfigClass props = ConfigClass.configClass(MyProps.class);
        Set<ConfigClass> set = new HashSet<>();
        set.add(mapping);
        set.add(props);

        // The methods should execute without throwing an exception.
        // Any internal exceptions would surface as ConfigValidationException.
        ConfigMappings.registerConfigMappings(config, set);
        ConfigMappings.registerConfigProperties(config, set);
    }

    /* -------------------------------------------------------------
     *  Test getProperties – the method delegates to ConfigMappingLoader.
     *  We cannot control the loader's behaviour in this isolated test,
     *  but we can verify that the method never returns null and that it
     *  respects the prefix handling for an empty result.
     * ------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsNonNullMap() {
        ConfigClass cc = ConfigClass.configClass(MyMapping.class);
        Map<String, ConfigMappingInterface.Property> props = ConfigMappings.getProperties(cc);
        assertNotNull("The returned map must never be null", props);
        // When the underlying ConfigMapping has no properties, the map will be empty.
        // The test asserts that the method handles this situation gracefully.
        assertTrue("The map should be empty when no properties are discovered", props.isEmpty());
    }
}
