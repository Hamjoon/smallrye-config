package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Unit tests for {@link ConfigMappings}.
 */
public class ConfigMappingsTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Listing of all public methods (for reference)                     */
    /* ---------------------------------------------------------------------- */
    // ConfigMappings
    //   public static void registerConfigMappings(SmallRyeConfig, Set<ConfigClass>) throws ConfigValidationException
    //   public static void registerConfigProperties(SmallRyeConfig, Set<ConfigClass>) throws ConfigValidationException
    //   public static Map<String, Property> getProperties(ConfigClass)
    //   static String prefix(String, String)
    //   static String prefix(String, String, StringBuilder)
    //
    // ConfigMappings.ConfigClass
    //   public ConfigClass(Class<?>, String)
    //   @Deprecated public Class<?> getKlass()
    //   public Class<?> getType()
    //   public String getPrefix()
    //   public Map<String, String> getProperties()
    //   public boolean equals(Object)
    //   public int hashCode()
    //   public static ConfigClass configClass(Class<?>, String)
    //   public static ConfigClass configClass(Class<?>)

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic tests for the prefix helpers                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPrefixWhenPrefixIsEmpty() {
        String result = ConfigMappings.prefix("", "my.prop");
        assertEquals("my.prop", result);
    }

    @Test
    public void testPrefixWhenPathIsEmpty() {
        String result = ConfigMappings.prefix("my.prefix", "");
        assertEquals("my.prefix", result);
    }

    @Test
    public void testPrefixWhenPathStartsWithBracket() {
        String result = ConfigMappings.prefix("my.prefix", "[0]");
        assertEquals("my.prefix[0]", result);
    }

    @Test
    public void testPrefixWhenBothAreNonEmptyAndPathIsNormal() {
        String result = ConfigMappings.prefix("my.prefix", "sub.prop");
        assertEquals("my.prefix.sub.prop", result);
    }

    @Test
    public void testPrefixBuilderOverloadProducesSameResult() {
        StringBuilder sb = new StringBuilder("my.prefix");
        String result1 = ConfigMappings.prefix("my.prefix", "sub.prop");
        String result2 = ConfigMappings.prefix("my.prefix", "sub.prop", sb);
        assertEquals(result1, result2);
        assertEquals("my.prefix.sub.prop", result2);
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Tests for ConfigClass constructor validation                      */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConfigClassConstructorNullType() {
        new ConfigMappings.ConfigClass(null, "prefix");
    }

    @Test(expected = NullPointerException.class)
    public void testConfigClassConstructorNullPrefix() {
        new ConfigMappings.ConfigClass(String.class, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Tests for ConfigClass getters and basic behaviour                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConfigClassGetters() {
        ConfigMappings.ConfigClass cc = new ConfigMappings.ConfigClass(String.class, "my.prefix");
        assertEquals(String.class, cc.getType());
        assertEquals("my.prefix", cc.getPrefix());
        assertNotNull(cc.getProperties());
        // The deprecated getKlass() should return the same as getType()
        assertEquals(cc.getType(), cc.getKlass());
    }

    @Test
    public void testConfigClassEqualityAndHashCode() {
        ConfigMappings.ConfigClass a = new ConfigMappings.ConfigClass(Integer.class, "pref");
        ConfigMappings.ConfigClass b = new ConfigMappings.ConfigClass(Integer.class, "pref");
        ConfigMappings.ConfigClass c = new ConfigMappings.ConfigClass(Long.class, "pref");
        ConfigMappings.ConfigClass d = new ConfigMappings.ConfigClass(Integer.class, "other");

        // Equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
        assertFalse(a.equals(null));
        assertFalse(a.equals("not a ConfigClass"));

        // Hash codes must be equal for equal objects
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testConfigClassStaticFactoryWithPrefix() {
        ConfigMappings.ConfigClass cc = ConfigMappings.ConfigClass.configClass(String.class, "my.prefix");
        assertEquals(String.class, cc.getType());
        assertEquals("my.prefix", cc.getPrefix());
    }

    @Test
    public void testConfigClassStaticFactoryWithoutExplicitPrefix_interfaceWithConfigMapping() {
        ConfigMappings.ConfigClass cc = ConfigMappings.ConfigClass.configClass(MyMapping.class);
        assertEquals(MyMapping.class, cc.getType());
        assertEquals("my.prefix", cc.getPrefix()); // prefix defined on the annotation
    }

    @Test
    public void testConfigClassStaticFactoryWithoutExplicitPrefix_classWithConfigProperties() {
        ConfigMappings.ConfigClass cc = ConfigMappings.ConfigClass.configClass(MyProperties.class);
        assertEquals(MyProperties.class, cc.getType());
        assertEquals("my.prefix", cc.getPrefix()); // prefix defined on the annotation
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  Tests for registerConfigMappings / registerConfigProperties      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNotThrow() throws ConfigValidationException {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Set<ConfigMappings.ConfigClass> empty = Collections.emptySet();
        ConfigMappings.registerConfigMappings(config, empty);
        // No exception means success
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNotThrow() throws ConfigValidationException {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Set<ConfigMappings.ConfigClass> empty = Collections.emptySet();
        ConfigMappings.registerConfigProperties(config, empty);
        // No exception means success
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  Edge‑case test for getProperties (using a minimal mapping)        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsNonNullMapForSimpleMapping() {
        // Use the simple interface MyMapping which has no methods.
        // The mapping infrastructure will create an empty property map.
        ConfigMappings.ConfigClass cfgClass = ConfigMappings.ConfigClass.configClass(MyMapping.class);
        Map<String, ConfigMappingInterface.Property> props = ConfigMappings.getProperties(cfgClass);
        assertNotNull(props);
        // Since there are no declared properties, the map should be empty.
        assertTrue(props.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /*  7.  Dummy annotated types used in the tests                           */
    /* ---------------------------------------------------------------------- */

    @ConfigMapping(prefix = "my.prefix")
    public interface MyMapping {
        // No methods – the simplest possible mapping
    }

    @ConfigProperties(prefix = "my.prefix")
    public static class MyProperties {
        // No fields – the simplest possible @ConfigProperties class
    }
}
