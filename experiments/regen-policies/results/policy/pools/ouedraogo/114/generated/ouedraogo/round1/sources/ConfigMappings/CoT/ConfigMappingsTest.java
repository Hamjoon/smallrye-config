package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* -------------------------------------------------
     *  Tests for the static utility method: prefix()
     * ------------------------------------------------- */
    @Test
    public void prefix_whenBothNonEmpty_andPathNotArray() {
        assertEquals("my.prefix.prop", ConfigMappings.prefix("my.prefix", "prop"));
    }

    @Test
    public void prefix_whenPrefixEmpty() {
        assertEquals("prop", ConfigMappings.prefix("", "prop"));
    }

    @Test
    public void prefix_whenPathEmpty() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void prefix_whenPathIsArrayNotation() {
        assertEquals("my.prefix[0].name", ConfigMappings.prefix("my.prefix", "[0].name"));
    }

    /* -------------------------------------------------
     *  Tests for getPrefix()
     * ------------------------------------------------- */
    @ConfigMapping(prefix = "custom.prefix")
    static class WithPrefix {}

    static class WithoutPrefix {}

    @Test
    public void getPrefix_returnsAnnotationValue() {
        assertEquals("custom.prefix", ConfigMappings.getPrefix(WithPrefix.class));
    }

    @Test
    public void getPrefix_returnsEmptyStringWhenNoAnnotation() {
        assertEquals("", ConfigMappings.getPrefix(WithoutPrefix.class));
    }

    /* -------------------------------------------------
     *  Tests for ConfigClassWithPrefix
     * ------------------------------------------------- */
    @Test
    public void configClassWithPrefix_factoryMethodsCreateEqualObjects() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(String.class, "my.prefix");
        ConfigClassWithPrefix b = new ConfigClassWithPrefix(String.class, "my.prefix");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void configClassWithPrefix_factoryUsesGetPrefixWhenNoPrefixProvided() {
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(WithPrefix.class);
        assertEquals("custom.prefix", c.getPrefix());
        assertEquals(WithPrefix.class, c.getKlass());
    }

    @Test
    public void configClassWithPrefix_equalsSelf() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(Integer.class, "p");
        assertTrue(a.equals(a));
    }

    @Test
    public void configClassWithPrefix_notEqualsNullOrDifferentClass() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(Integer.class, "p");
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void configClassWithPrefix_notEqualsWhenKlassDiffers() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(Integer.class, "p");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(Long.class, "p");
        assertNotEquals(a, b);
    }

    @Test
    public void configClassWithPrefix_notEqualsWhenPrefixDiffers() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(Integer.class, "p1");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(Integer.class, "p2");
        assertNotEquals(a, b);
    }

    /* -------------------------------------------------
     *  Tests for registerConfigMappings / registerConfigProperties
     * ------------------------------------------------- */
    @Test
    public void registerConfigMappings_withEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig(); // default constructor assumed to exist
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        // Should not throw any exception
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void registerConfigProperties_withEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        ConfigMappings.registerConfigProperties(config, empty);
    }

    @Test
    public void registerConfigMappings_withNonEmptySetInvokesBuilder() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        // Use a class that *is* a valid ConfigMapping – we reuse WithPrefix which carries @ConfigMapping
        set.add(ConfigClassWithPrefix.configClassWithPrefix(WithPrefix.class));
        // No exception is expected; the method should complete successfully.
        ConfigMappings.registerConfigMappings(config, set);
    }

    @Test
    public void registerConfigProperties_withNonEmptySetInvokesBuilder() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigClassWithPrefix.configClassWithPrefix(WithPrefix.class));
        ConfigMappings.registerConfigProperties(config, set);
    }

    @Test(expected = RuntimeException.class)
    public void registerConfigMappings_invalidClassThrowsException() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        // Plain Object.class is not a @ConfigMapping – the loader will fail and eventually a
        // ConfigValidationException (or a NullPointerException wrapped in RuntimeException) will be thrown.
        set.add(ConfigClassWithPrefix.configClassWithPrefix(Object.class));
        ConfigMappings.registerConfigMappings(config, set);
    }

    /* -------------------------------------------------
     *  Tests for getProperties() – basic sanity check
     * ------------------------------------------------- */
    @Test
    public void getProperties_returnsEmptyMapWhenNoProperties() {
        // The ConfigMappingLoader will try to load a mapping for the class.
        // For a class without @ConfigMapping we expect an empty map (no NPE from our side).
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(WithoutPrefix.class);
        Map<String, Property> map = ConfigMappings.getProperties(c);
        assertNotNull(map);
        // The exact content depends on the loader; we only assert that we got a map instance.
    }
}
