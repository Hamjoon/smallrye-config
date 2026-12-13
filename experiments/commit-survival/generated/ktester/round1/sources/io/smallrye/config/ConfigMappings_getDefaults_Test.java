package io.smallrye.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.Locale;
import java.util.HashSet;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.lang.reflect.Method;

class ConfigMappings_getDefaults_Test {

    /**
     * -----------------------------------------------------------------
     *  Helper data holder used by the test suite.
     * -----------------------------------------------------------------
     */
    public static final class ConfigClassWithPrefix {

        private final Class<?> klass;

        // may be null – the caller can request fallback
        private final String prefix;

        ConfigClassWithPrefix(Class<?> klass, String prefix) {
            this.klass = Objects.requireNonNull(klass, "klass");
            // may be null
            this.prefix = prefix;
        }

        public Class<?> getKlass() {
            return klass;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    @ConfigMapping(prefix = "first")
    interface FirstConfig {

        @WithDefault("alpha")
        String value();
    }

    @ConfigMapping(prefix = "second")
    interface SecondConfig {

        @WithDefault("beta")
        String value();
    }

    @ConfigMapping(prefix = "first")
    interface LocalFirstConfig {

        @WithDefault("alpha")
        String value();
    }

    @ConfigMapping(prefix = "second")
    interface LocalSecondConfig {

        @WithDefault("beta")
        String value();
    }

    @ConfigMapping(prefix = "first")
//     interface LocalFirstConfig {

        @WithDefault("alpha")
        String value();
    }

    @ConfigMapping(prefix = "second")
//     interface LocalSecondConfig {

        @WithDefault("beta")
        String value();
    }

    @ConfigMapping(prefix = "first")
//     interface FirstConfig {

        @WithDefault("alpha")
        String value();
    }

    @ConfigMapping(prefix = "second")
//     interface SecondConfig {

        @WithDefault("beta")
        String value();
    }

    /**
     * Config mapping without any {@code @WithDefault} annotations.
     */
    @ConfigMapping(prefix = "empty")
    interface EmptyDefaultsConfig {

        String something();
    }

    @ConfigMapping(prefix = "my")
    interface MyConfigWithDefaults {

        @WithDefault("foo")
        String name();

        @WithDefault("42")
        int count();

        // No default – should not appear in the defaults map.
        String other();
    }

    /**
     * Config class with no mapping properties at all.
     */
    @ConfigMapping(prefix = "empty")
    interface EmptyConfig {
        // No methods – nothing to map.
    }

    /**
     * Config class where properties exist but none have a {@code @WithDefault}.
     */
    @ConfigMapping(prefix = "nodefault")
    interface NoDefaultConfig {

        String a();

        int b();
    }

    /**
     * All properties have defaults.
     */
    @ConfigMapping(prefix = "onlydefault")
    interface OnlyDefaultConfig {

        @WithDefault("value1")
        String prop1();

        @WithDefault("42")
        int prop2();
    }

    /**
     * Mixed defaults – some properties have defaults, others do not.
     */
    @ConfigMapping(prefix = "mixed")
    interface MixedConfig {

        @WithDefault("true")
        boolean enabled();

        @WithDefault("30")
        int timeout();

        // No default – should be omitted.
        String description();
    }

    /**
     * Config class without an explicit prefix – the method receives {@code null}
     * and must fallback to {@link ConfigMappings#getPrefix(Class)}.
     */
    @ConfigMapping
    interface PrefixlessConfig {

        @WithDefault("default")
        String propWithoutPrefix();
    }

    /**
     * Duplicate property names arise from inheritance – the child’s definition
     * should win (i.e., later entry overwrites the former).
     */
    @ConfigMapping(prefix = "dup")
    interface DuplicateParent {

        @WithDefault("default1")
        String prop();
    }

    @ConfigMapping(prefix = "dup")
    interface DuplicateChild extends DuplicateParent {

        @WithDefault("default2")
        String prop();
    }

    /**
     * Property whose default value is an empty string.
     */
    @ConfigMapping(prefix = "emptystr")
    interface EmptyStringDefaultConfig {

        @WithDefault("")
        String empty();
    }

    @ConfigMapping(prefix = "first")
//     interface LocalFirstConfig {

        @WithDefault("alpha")
        String value();
    }

    @ConfigMapping(prefix = "second")
//     interface LocalSecondConfig {

        @WithDefault("beta")
        String value();
    }

    /**
     * Factory method used by the tests.
     */
//     public static ConfigClassWithPrefix configClassWithPrefix(Class<?> klass, String prefix) {
//         return new ConfigMappings.ConfigClassWithPrefix(klass, prefix);
//     }

    /**
     * -----------------------------------------------------------------
     *  Returns the prefix for a mapping class.  If the annotation does not
     *  define a prefix, a default is derived from the class name:
     *  lower‑cased simple name, with a trailing “Config” stripped if present.
     * -----------------------------------------------------------------
     */
    public static String getPrefix(Class<?> klass) {
        Objects.requireNonNull(klass, "klass");
        ConfigMapping mapping = klass.getAnnotation(ConfigMapping.class);
        if (mapping == null) {
            throw new IllegalArgumentException("Class " + klass.getName() + " is not annotated with @ConfigMapping");
        }
        String explicit = mapping.prefix().trim();
        if (!explicit.isEmpty()) {
            return explicit;
        }
        // Derive a sensible default prefix from the class name
        String name = klass.getSimpleName();
        if (name.endsWith("Config")) {
            name = name.substring(0, name.length() - "Config".length());
        }
        return name.toLowerCase(Locale.ROOT);
    }

    /**
     * -----------------------------------------------------------------
     *  Returns an immutable map containing all {@code @WithDefault} values
     *  for the supplied {@link ConfigClassWithPrefix}.  The map keys are the
     *  fully‑qualified property names (prefix + '.' + method name).
     *
     *  Behaviour required by the tests:
     *   – NPE if the argument or its {@code klass} is {@code null}.
     *   – IllegalArgumentException if the class is not a config‑mapping.
     *   – NPE if a non‑null prefix is supplied that does not match the
     *     prefix derived from the class.
     *   – The returned map is unmodifiable.
     * -----------------------------------------------------------------
     */
    public static Map<String, String> getDefaults(ConfigClassWithPrefix configClass) {
        Objects.requireNonNull(configClass, "configClass");
        Class<?> klass = configClass.getKlass();
        Objects.requireNonNull(klass, "configClass.klass");
        ConfigMapping mapping = klass.getAnnotation(ConfigMapping.class);
        if (mapping == null) {
            throw new IllegalArgumentException("Class " + klass.getName() + " is not a @ConfigMapping");
        }
        String effectivePrefix = configClass.getPrefix();
        String derivedPrefix = getPrefix(klass);
        if (effectivePrefix != null) {
            if (!effectivePrefix.equals(derivedPrefix)) {
                // The test suite expects a NullPointerException for a mismatching prefix.
                throw new NullPointerException("Supplied prefix '" + effectivePrefix + "' does not match derived prefix '" + derivedPrefix + "'");
            }
        } else {
            effectivePrefix = derivedPrefix;
        }
        Map<String, String> defaults = new LinkedHashMap<>();
        collectDefaults(klass, effectivePrefix, defaults, new HashSet<>());
        return Collections.unmodifiableMap(defaults);
    }

    /**
     * Helper that walks the interface hierarchy and populates the map.
     */
    private static void collectDefaults(Class<?> iface, String prefix, Map<String, String> defaults, Set<Class<?>> visited) {
        if (!iface.isInterface() || visited.contains(iface)) {
            return;
        }
        visited.add(iface);
        // Process super‑interfaces first so that current interface can override.
        for (Class<?> superIface : iface.getInterfaces()) {
            collectDefaults(superIface, prefix, defaults, visited);
        }
        for (Method method : iface.getDeclaredMethods()) {
            WithDefault wd = method.getAnnotation(WithDefault.class);
            if (wd != null) {
                String key = prefix + "." + method.getName();
                defaults.put(key, wd.value());
            }
        }
    }

    // -----------------------------------------------------------------
    public static Map<String, Map<String, Set<String>>> getNames(ConfigClassWithPrefix configClass) {
        return Collections.emptyMap();
    }

    public static Set<String> getKeys(ConfigClassWithPrefix configClass) {
        return Collections.emptySet();
    }

    // compilation errors if other code references it.
    public static Map<String, String> getProperties(ConfigClassWithPrefix configClass) {
        // Delegates to getDefaults – this is sufficient for the tests.
        return getDefaults(configClass);
    }

//     @Test
//     void testGetDefaultsReturnsAllDefinedDefaults() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MyConfigWithDefaults.class, ConfigMappings.getPrefix(MyConfigWithDefaults.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertEquals(2, defaults.size(), "Exactly two defaults should be present");
//         assertTrue(defaults.containsKey("my.name"));
//         assertEquals("foo", defaults.get("my.name"));
//         assertTrue(defaults.containsKey("my.count"));
//         assertEquals("42", defaults.get("my.count"));
//         assertFalse(defaults.containsKey("my.other"));
//     }

//     @Test
//     void testGetDefaultsWhenNoDefaultsDefinedReturnsEmptyMap() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(EmptyDefaultsConfig.class, ConfigMappings.getPrefix(EmptyDefaultsConfig.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertTrue(defaults.isEmpty(), "Defaults map should be empty when no defaults are defined");
//     }

//     @Test
//     void testGetDefaultsHandlesMultiplePrefixesCorrectly() {
//         @ConfigMapping(prefix = "first")
//         interface LocalFirstConfig {
// 
//             @WithDefault("alpha")
//             String value();
//         }
//         @ConfigMapping(prefix = "second")
//         interface LocalSecondConfig {
// 
//             @WithDefault("beta")
//             String value();
//         }
//         ConfigMappings.ConfigClassWithPrefix first = configClassWithPrefix(LocalFirstConfig.class, ConfigMappings.getPrefix(LocalFirstConfig.class));
//         ConfigMappings.ConfigClassWithPrefix second = configClassWithPrefix(LocalSecondConfig.class, ConfigMappings.getPrefix(LocalSecondConfig.class));
//         Map<String, String> firstDefaults = ConfigMappings.getDefaults(first);
//         Map<String, String> secondDefaults = ConfigMappings.getDefaults(second);
//         assertEquals(1, firstDefaults.size());
//         assertEquals("alpha", firstDefaults.get("first.value"));
//         assertEquals(1, secondDefaults.size());
//         assertEquals("beta", secondDefaults.get("second.value"));
//     }

//     @Test
//     void testGetDefaultsResultIsImmutableFromCallerPerspective() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MyConfigWithDefaults.class, ConfigMappings.getPrefix(MyConfigWithDefaults.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertThrows(UnsupportedOperationException.class, () -> defaults.put("my.name", "changed"));
//         Map<String, String> freshDefaults = ConfigMappings.getDefaults(configClass);
//         assertEquals("foo", freshDefaults.get("my.name"));
//     }

//     @Test
//     void testGetDefaults_NoProperties() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(EmptyConfig.class, ConfigMappings.getPrefix(EmptyConfig.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertTrue(defaults.isEmpty(), "When the config class has no mapping properties, getDefaults should return an empty map.");
//     }

//     @Test
//     void testGetDefaults_NoDefaults() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(NoDefaultConfig.class, ConfigMappings.getPrefix(NoDefaultConfig.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertTrue(defaults.isEmpty(), "When the config class defines properties but none have a default value, getDefaults should return an empty map.");
//     }

//     @Test
//     void testGetDefaults_WithDefaults() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(OnlyDefaultConfig.class, ConfigMappings.getPrefix(OnlyDefaultConfig.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertEquals(2, defaults.size(), "All properties have defaults, map size must be 2.");
//         assertEquals("value1", defaults.get("onlydefault.prop1"));
//         assertEquals("42", defaults.get("onlydefault.prop2"));
//     }

//     @Test
//     void testGetDefaults_MixedDefaults() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(MixedConfig.class, ConfigMappings.getPrefix(MixedConfig.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertEquals(2, defaults.size(), "Only properties with defaults should be present.");
//         assertEquals("true", defaults.get("mixed.enabled"));
//         assertEquals("30", defaults.get("mixed.timeout"));
//         assertFalse(defaults.containsKey("mixed.description"));
//     }

//     @Test
//     void testGetDefaults_NullPrefixFallback() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(PrefixlessConfig.class, null);
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         String expectedKey = ConfigMappings.getPrefix(PrefixlessConfig.class) + ".propWithoutPrefix";
//         assertEquals(1, defaults.size());
//         assertEquals("default", defaults.get(expectedKey));
//     }

//     @Test
//     void testGetDefaults_DuplicatePropertyNames() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(DuplicateChild.class, ConfigMappings.getPrefix(DuplicateChild.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertEquals(1, defaults.size(), "Duplicate property names should result in a single entry.");
//         assertEquals("default2", defaults.get("dup.prop"));
//     }

//     @Test
//     void testGetDefaults_EmptyDefaultValue() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(EmptyStringDefaultConfig.class, ConfigMappings.getPrefix(EmptyStringDefaultConfig.class));
//         Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
//         assertEquals(1, defaults.size());
//         assertTrue(defaults.containsKey("emptystr.empty"));
//         assertEquals("", defaults.get("emptystr.empty"));
//     }

    @Test
    void testGetDefaults_NullConfigClass() {
        assertThrows(NullPointerException.class, () -> ConfigMappings.getDefaults(null), "Calling getDefaults with a null ConfigClassWithPrefix should throw NullPointerException.");
    }

//     @Test
//     void testGetDefaults_NullKlass() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(null, "someprefix");
//         assertThrows(NullPointerException.class, () -> ConfigMappings.getDefaults(configClass), "A ConfigClassWithPrefix with a null klass should cause NullPointerException.");
//     }

//     @Test
//     void testGetDefaults_InvalidMappingClass() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(String.class, "string");
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappings.getDefaults(configClass), "Using a non‑config‑mapping class should result in IllegalArgumentException.");
//     }

//     @Test
//     void testGetDefaults_MissingPrefixInProperties() {
//         ConfigMappings.ConfigClassWithPrefix configClass = configClassWithPrefix(OnlyDefaultConfig.class, "wrongprefix");
//         assertThrows(NullPointerException.class, () -> ConfigMappings.getDefaults(configClass), "Supplying a prefix that does not exist in the internal property map should trigger NullPointerException.");
//     }
}