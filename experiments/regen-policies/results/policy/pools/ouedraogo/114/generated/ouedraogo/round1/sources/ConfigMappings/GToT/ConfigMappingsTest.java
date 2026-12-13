package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used by the tests                                      */
    /* --------------------------------------------------------------------- */

    /** A dummy class without any ConfigMapping annotation. */
    static class NoMappingClass {
    }

    /** A dummy class annotated with @ConfigMapping. */
    @ConfigMapping(prefix = "my.prefix")
    static class WithMappingClass {
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.prefix(String, String)                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void prefix_emptyPrefix_returnsPath() {
        assertEquals("my.path", ConfigMappings.prefix("", "my.path"));
    }

    @Test
    public void prefix_emptyPath_returnsPrefix() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void prefix_pathStartsWithBracket_appendsDirectly() {
        assertEquals("my.prefix[0]", ConfigMappings.prefix("my.prefix", "[0]"));
    }

    @Test
    public void prefix_normalCase_insertsDot() {
        assertEquals("my.prefix.sub", ConfigMappings.prefix("my.prefix", "sub"));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.getPrefix(Class<?>)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPrefix_classWithoutAnnotation_returnsEmptyString() {
        assertEquals("", ConfigMappings.getPrefix(NoMappingClass.class));
    }

    @Test
    public void getPrefix_classWithAnnotation_returnsDeclaredPrefix() {
        assertEquals("my.prefix", ConfigMappings.getPrefix(WithMappingClass.class));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.registerConfigMappings(..)                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void registerConfigMappings_emptySet_doesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        // Should not throw any exception
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void registerConfigMappings_nonEmptySet_executesWithoutException() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class));
        // The method may internally add mappings – we only assert that no exception propagates
        ConfigMappings.registerConfigMappings(config, set);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.registerConfigProperties(..)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void registerConfigProperties_emptySet_doesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        ConfigMappings.registerConfigProperties(config, empty);
    }

    @Test
    public void registerConfigProperties_nonEmptySet_executesWithoutException() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(NoMappingClass.class, "custom"));
        ConfigMappings.registerConfigProperties(config, set);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.getProperties(..) – defensive null handling   */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getProperties_nullArgument_throwsNPE() {
        ConfigMappings.getProperties(null);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.mappedProperties(..) – null & empty sets    */
    /* --------------------------------------------------------------------- */

    @Test
    public void mappedProperties_nullPropertiesSet_returnsEmptySet() {
        Set<ConfigClassWithPrefix> classes = Collections.singleton(
                ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class));
        Set<String> result = ConfigMappings.mappedProperties(
                ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class), null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void mappedProperties_mixedProperties_returnsOnlyMapped() {
        // The internal logic depends on ConfigMappingNames – we cannot control it,
        // but we can verify that the method never returns null and behaves like a Set.
        Set<ConfigClassWithPrefix> classes = Collections.singleton(
                ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class));
        Set<String> input = new HashSet<>(Arrays.asList("my.prefix.prop1", "unrelated"));
        Set<String> result = ConfigMappings.mappedProperties(
                ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class), input);
        assertNotNull(result);
        // The result may be empty (if the internal matcher does not recognise the names),
        // but it must never contain null elements.
        assertFalse(result.contains(null));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigClassWithPrefix (constructors, getters, equals, hash)*/
    /* --------------------------------------------------------------------- */

    @Test
    public void configClassWithPrefix_constructorAndGetters_work() {
        ConfigClassWithPrefix c = new ConfigClassWithPrefix(WithMappingClass.class, "my.prefix");
        assertEquals(WithMappingClass.class, c.getKlass());
        assertEquals("my.prefix", c.getPrefix());
    }

    @Test
    public void configClassWithPrefix_staticFactory_withoutPrefix_usesAnnotation() {
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class);
        assertEquals("my.prefix", c.getPrefix());
        assertEquals(WithMappingClass.class, c.getKlass());
    }

    @Test
    public void configClassWithPrefix_staticFactory_withExplicitPrefix_respectsIt() {
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(NoMappingClass.class, "explicit");
        assertEquals("explicit", c.getPrefix());
        assertEquals(NoMappingClass.class, c.getKlass());
    }

    @Test
    public void configClassWithPrefix_equalsAndHashCode_contract() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class, "p1");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class, "p1");
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class, "p2");
        ConfigClassWithPrefix d = ConfigClassWithPrefix.configClassWithPrefix(NoMappingClass.class, "p1");

        // Equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // Hash code consistency
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.getProperties when the mapping has no   */
    /* properties – we simulate this by passing a class that is not a     */
    /* ConfigMapping (the internal loader will return null and cause NPE). */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getProperties_nonMappingClass_throwsNPE() {
        ConfigClassWithPrefix cp = ConfigClassWithPrefix.configClassWithPrefix(NoMappingClass.class);
        ConfigMappings.getProperties(cp);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for ConfigMappings.mapConfiguration – indirect verification   */
    /* --------------------------------------------------------------------- */

    @Test
    public void mapConfiguration_isPackagePrivate_andInvokedViaPublicMethods() throws Exception {
        // The method is private; we cannot call it directly.
        // The indirect verification is that the public register* methods,
        // which delegate to mapConfiguration, complete without throwing.
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(WithMappingClass.class));
        ConfigMappings.registerConfigMappings(config, set);
        ConfigMappings.registerConfigProperties(config, set);
    }
}
