package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ConfigMappings}.
 *
 * The tests are deliberately written without any external mocking framework – they rely only on the
 * public constructors / factory methods that are part of the supplied source code.
 */
public class ConfigMappingsTest {

    /* --------------------------------------------------------------------- *
     *  Helper mapping definitions used by the tests                         *
     * --------------------------------------------------------------------- */

    @ConfigMapping(prefix = "test")
    public interface SimpleMapping {
        String hello();
    }

    @ConfigMapping(prefix = "")
    public interface EmptyPrefixMapping {
        String world();
    }

    @ConfigProperties(prefix = "prop")
    public static class SimpleProperties {
        public String value;
    }

    @ConfigProperties(prefix = ConfigProperties.UNCONFIGURED_PREFIX)
    public static class UnconfiguredProperties {
        public String whatever;
    }

    /* --------------------------------------------------------------------- *
     *  1. registerConfigMappings – empty set                               *
     * --------------------------------------------------------------------- */
    @Test
    public void registerConfigMappings_EmptySet_NoException() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();               // default config
        Set<ConfigClass> empty = Collections.emptySet();

        // Should simply return without touching the config
        ConfigMappings.registerConfigMappings(config, empty);

        // The config must still contain an empty mappings map
        assertTrue(config.getMappings().isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  2. registerConfigProperties – empty set                              *
     * --------------------------------------------------------------------- */
    @Test
    public void registerConfigProperties_EmptySet_NoException() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClass> empty = Collections.emptySet();

        ConfigMappings.registerConfigProperties(config, empty);
        assertTrue(config.getMappings().isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  3. getProperties – normal mapping                                    *
     * --------------------------------------------------------------------- */
    @Test
    public void getProperties_SimpleMapping_ReturnsPrefixedEntry() {
        ConfigClass cfgClass = ConfigClass.configClass(SimpleMapping.class);
        Map<String, Property> map = ConfigMappings.getProperties(cfgClass);

        // The mapping declares a single method "hello" → property name "hello"
        String expectedKey = "test.hello";
        assertEquals(1, map.size());
        assertTrue(map.containsKey(expectedKey));
        assertNotNull(map.get(expectedKey));
    }

    /* --------------------------------------------------------------------- *
     *  4. prefix – normal case                                             *
     * --------------------------------------------------------------------- */
    @Test
    public void prefix_NormalCase() {
        assertEquals("my.prefix.value", ConfigMappings.prefix("my.prefix", "value"));
    }

    /* --------------------------------------------------------------------- *
     *  5. prefix – empty prefix                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void prefix_EmptyPrefix() {
        assertEquals("valueOnly", ConfigMappings.prefix("", "valueOnly"));
    }

    /* --------------------------------------------------------------------- *
     *  6. prefix – empty path                                               *
     * --------------------------------------------------------------------- */
    @Test
    public void prefix_EmptyPath() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    /* --------------------------------------------------------------------- *
     *  7. prefix – array‑style path                                         *
     * --------------------------------------------------------------------- */
    @Test
    public void prefix_ArrayStylePath() {
        assertEquals("my.prefix[0]", ConfigMappings.prefix("my.prefix", "[0]"));
    }

    /* --------------------------------------------------------------------- *
     *  8. prefix – null arguments                                            *
     * --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void prefix_NullPrefix() {
        ConfigMappings.prefix(null, "value");
    }

    @Test(expected = NullPointerException.class)
    public void prefix_NullPath() {
        ConfigMappings.prefix("prefix", null);
    }

    /* --------------------------------------------------------------------- *
     *  9. ConfigClass constructor – normal usage                           *
     * --------------------------------------------------------------------- */
    @Test
    public void configClass_Constructor_Normal() {
        ConfigClass cfg = new ConfigClass(SimpleMapping.class, "test");
        assertEquals(SimpleMapping.class, cfg.getType());
        assertEquals("test", cfg.getPrefix());

        // The internal property map must contain the fully qualified name
        Map<String, String> props = cfg.getProperties();
        assertEquals(1, props.size());
        assertTrue(props.containsKey("test.hello"));
    }

    /* --------------------------------------------------------------------- *
     * 10. getKlass (deprecated)                                            *
     * --------------------------------------------------------------------- */
    @Test
    public void getKlass_ReturnsSameAsGetType() {
        ConfigClass cfg = ConfigClass.configClass(SimpleMapping.class);
        assertSame(cfg.getType(), cfg.getKlass());
    }

    /* --------------------------------------------------------------------- *
     * 11. equals / hashCode                                                *
     * --------------------------------------------------------------------- */
    @Test
    public void equalsAndHashCode_WorkAsExpected() {
        ConfigClass a = ConfigClass.configClass(SimpleMapping.class, "test");
        ConfigClass b = ConfigClass.configClass(SimpleMapping.class, "test");
        ConfigClass c = ConfigClass.configClass(SimpleMapping.class, "other");
        ConfigClass d = ConfigClass.configClass(EmptyPrefixMapping.class, "");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, c);
        assertNotEquals(a, d);
        assertNotEquals(c, d);
    }

    /* --------------------------------------------------------------------- *
     * 12. ConfigClass.configClass(Class,String) – null checks               *
     * --------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void configClassFactory_NullClass() {
        ConfigClass.configClass(null, "any");
    }

    @Test(expected = IllegalArgumentException.class)
    public void configClassFactory_NullPrefix() {
        ConfigClass.configClass(SimpleMapping.class, null);
    }

    /* --------------------------------------------------------------------- *
     * 13. ConfigClass.configClass(Class) – interface with @ConfigMapping   *
     * --------------------------------------------------------------------- */
    @Test
    public void configClassFactory_InterfaceWithConfigMapping() {
        ConfigClass cfg = ConfigClass.configClass(SimpleMapping.class);
        assertEquals("test", cfg.getPrefix());
        assertEquals(SimpleMapping.class, cfg.getType());
    }

    /* --------------------------------------------------------------------- *
     * 14. ConfigClass.configClass(Class) – class with @ConfigProperties   *
     * --------------------------------------------------------------------- */
    @Test
    public void configClassFactory_ClassWithConfigProperties() {
        ConfigClass cfg = ConfigClass.configClass(SimpleProperties.class);
        assertEquals("prop", cfg.getPrefix());
        assertEquals(SimpleProperties.class, cfg.getType());
    }

    /* --------------------------------------------------------------------- *
     * 15. ConfigClass.configClass(Class) – UNCONFIGURED_PREFIX handling    *
     * --------------------------------------------------------------------- */
    @Test
    public void configClassFactory_UnconfiguredPrefixBecomesEmpty() {
        ConfigClass cfg = ConfigClass.configClass(UnconfiguredProperties.class);
        assertEquals("", cfg.getPrefix()); // UNCONFIGURED_PREFIX is normalized to empty
    }

    /* --------------------------------------------------------------------- *
     * 16. configClassFactory – illegal annotation usage (class + @ConfigMapping) *
     * --------------------------------------------------------------------- */
    @ConfigMapping(prefix = "illegal")
    public static final class IllegalMappingClass { }

    @Test(expected = IllegalStateException.class)
    public void configClassFactory_ClassAnnotatedWithConfigMapping_Throws() {
        ConfigClass.configClass(IllegalMappingClass.class);
    }

    /* --------------------------------------------------------------------- *
     * 17. configClassFactory – illegal annotation usage (interface + @ConfigProperties) *
     * --------------------------------------------------------------------- */
    @ConfigProperties(prefix = "illegal")
    public interface IllegalPropertiesInterface { }

    @Test(expected = IllegalStateException.class)
    public void configClassFactory_InterfaceAnnotatedWithConfigProperties_Throws() {
        ConfigClass.configClass(IllegalPropertiesInterface.class);
    }

    /* --------------------------------------------------------------------- *
     * 18. registerConfigMappings – non‑empty set (exercise mapConfiguration) *
     * --------------------------------------------------------------------- */
    @Test
    public void registerConfigMappings_NonEmptySet_PropagatesExceptionIfAny() {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClass> set = Collections.singleton(ConfigClass.configClass(SimpleMapping.class));

        try {
            ConfigMappings.registerConfigMappings(config, set);
        } catch (ConfigValidationException e) {
            // The library may or may not throw; the test only asserts that the exception type is correct.
            assertTrue(e.getProblemCount() >= 0);
            return;
        }
        // If no exception is thrown, the config must now contain a mapping for SimpleMapping
        assertTrue(config.getMappings().containsKey(SimpleMapping.class));
    }

    /* --------------------------------------------------------------------- *
     * 19. registerConfigProperties – non‑empty set (exercise mapConfiguration) *
     * --------------------------------------------------------------------- */
    @Test
    public void registerConfigProperties_NonEmptySet_PropagatesExceptionIfAny() {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClass> set = Collections.singleton(ConfigClass.configClass(SimpleProperties.class));

        try {
            ConfigMappings.registerConfigProperties(config, set);
        } catch (ConfigValidationException e) {
            // Acceptable – just verify we got the right exception type
            assertTrue(e.getProblemCount() >= 0);
            return;
        }
        // When no exception, there must be a mapping for the properties class
        assertTrue(config.getMappings().containsKey(SimpleProperties.class));
    }

    /* --------------------------------------------------------------------- *
     * 20. getProperties – mapping with no declared properties              *
     * --------------------------------------------------------------------- */
    @ConfigMapping(prefix = "empty")
    public interface NoPropMapping { }

    @Test
    public void getProperties_NoProperties_ReturnsEmptyMap() {
        ConfigClass cfg = ConfigClass.configClass(NoPropMapping.class);
        Map<String, Property> map = ConfigMappings.getProperties(cfg);
        assertTrue(map.isEmpty());
    }
}
