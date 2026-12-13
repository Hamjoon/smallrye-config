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

public class ConfigMappingsTest {

    /* --------------------------------------------------------------------- */
    /*  Helper classes / interfaces                                          */
    /* --------------------------------------------------------------------- */

    @ConfigMapping(prefix = "dummy")
    public interface DummyConfig {
        // No methods – the mere presence of the annotation is enough for the tests
    }

    // A class without @ConfigMapping – used to verify getPrefix returns empty string
    public static class NoMappingClass {
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the static prefix(String,String) method                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPrefixWhenPrefixIsEmpty() {
        assertEquals("path", ConfigMappings.prefix("", "path"));
        assertEquals("", ConfigMappings.prefix("", ""));
    }

    @Test
    public void testPrefixWhenPathIsEmpty() {
        assertEquals("prefix", ConfigMappings.prefix("prefix", ""));
    }

    @Test
    public void testPrefixWhenPathStartsWithBracket() {
        assertEquals("prefix[0]", ConfigMappings.prefix("prefix", "[0]"));
        assertEquals("[root]", ConfigMappings.prefix("", "[root]"));
    }

    @Test
    public void testPrefixNormalConcatenation() {
        assertEquals("pre.prop", ConfigMappings.prefix("pre", "prop"));
        assertEquals("pre.sub.prop", ConfigMappings.prefix("pre.sub", "prop"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getPrefix(Class<?>)                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPrefixWithAnnotation() {
        String prefix = ConfigMappings.getPrefix(DummyConfig.class);
        assertEquals("dummy", prefix);
    }

    @Test
    public void testGetPrefixWithoutAnnotation() {
        String prefix = ConfigMappings.getPrefix(NoMappingClass.class);
        assertEquals("", prefix);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for ConfigClassWithPrefix (equals, hashCode, getters, factories)*/
    /* --------------------------------------------------------------------- */

    @Test
    public void testConfigClassWithPrefixGetters() {
        ConfigClassWithPrefix ccp = new ConfigClassWithPrefix(DummyConfig.class, "my.prefix");
        assertEquals(DummyConfig.class, ccp.getKlass());
        assertEquals("my.prefix", ccp.getPrefix());
    }

    @Test
    public void testConfigClassWithPrefixFactoryMethods() {
        ConfigClassWithPrefix fromFactory = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class, "factory.prefix");
        assertEquals(DummyConfig.class, fromFactory.getKlass());
        assertEquals("factory.prefix", fromFactory.getPrefix());

        ConfigClassWithPrefix fromAnnotationFactory = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class);
        assertEquals(DummyConfig.class, fromAnnotationFactory.getKlass());
        // The annotation‑based factory should use the prefix defined on the annotation
        assertEquals("dummy", fromAnnotationFactory.getPrefix());
    }

    @Test
    public void testConfigClassWithPrefixEqualityAndHashCode() {
        ConfigClassWithPrefix a = new ConfigClassWithPrefix(DummyConfig.class, "p1");
        ConfigClassWithPrefix b = new ConfigClassWithPrefix(DummyConfig.class, "p1");
        ConfigClassWithPrefix c = new ConfigClassWithPrefix(DummyConfig.class, "p2");
        ConfigClassWithPrefix d = new ConfigClassWithPrefix(NoMappingClass.class, "p1");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for registerConfigMappings (empty set – no‑op)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // Should complete without throwing any exception
        ConfigMappings.registerConfigMappings(config, emptySet);

        // No mappings should have been added
        assertTrue(config.getMappings().isEmpty());
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        ConfigMappings.registerConfigProperties(config, emptySet);

        // No mappings should have been added
        assertTrue(config.getMappings().isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for registerConfigMappings / registerConfigProperties with a   */
    /*  non‑empty set. The SmallRyeConfigBuilder will try to create a mapping  */
    /*  for DummyConfig. Depending on the internal validation logic, the    */
    /*  call may succeed (no validation problems) or fail with a          */
    /*  ConfigValidationException. Both outcomes are acceptable – the test  */
    /*  asserts that the method either succeeds without adding any         */
    /*  unexpected mapping, or throws a ConfigValidationException whose    */
    /*  problem count is greater than zero.                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithNonEmptySet() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class, "dummy"));

        try {
            ConfigMappings.registerConfigMappings(config, set);
            // If no exception is thrown, the mapping should be present in the config
            Map<String, ?> mappings = config.getMappings();
            assertTrue("Expected the mapping for DummyConfig to be registered", mappings.containsKey(DummyConfig.class));
        } catch (ConfigValidationException e) {
            // When validation fails, the exception must contain at least one problem
            assertTrue("ConfigValidationException should contain at least one problem", e.getProblemCount() > 0);
        }
    }

    @Test
    public void testRegisterConfigPropertiesWithNonEmptySet() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class, "dummy"));

        try {
            ConfigMappings.registerConfigProperties(config, set);
            Map<String, ?> mappings = config.getMappings();
            assertTrue("Expected the mapping for DummyConfig to be registered", mappings.containsKey(DummyConfig.class));
        } catch (ConfigValidationException e) {
            assertTrue("ConfigValidationException should contain at least one problem", e.getProblemCount() > 0);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getProperties – basic sanity check                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsNonNullMap() {
        // Using DummyConfig – it may have zero properties, but the method must never return null
        ConfigClassWithPrefix ccp = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class);
        Map<String, Property> props = ConfigMappings.getProperties(ccp);
        assertNotNull("getProperties must never return null", props);
        // The map may be empty for a mapping without methods; the test just ensures the call succeeds
    }
}
