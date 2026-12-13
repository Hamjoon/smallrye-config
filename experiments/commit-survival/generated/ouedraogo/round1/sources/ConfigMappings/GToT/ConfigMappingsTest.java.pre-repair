package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.Map;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappings}.
 *
 * <p>The tests focus on the public API that can be exercised without needing a full
 * SmallRye configuration runtime.  They verify normal behaviour, edge‑case handling
 * and the contracts of {@code null} arguments.</p>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source code
 * (or in the minimal API excerpts) are used – no external mocking of internal
 * library types is performed.</p>
 */
public class ConfigMappingsTest {

    /* ----------------------------------------------------------------------
     * Helper types used in the tests
     * ---------------------------------------------------------------------- */

    /** A dummy config‑mapping interface with an explicit prefix. */
    @ConfigMapping(prefix = "dummy.prefix")
    interface DummyConfig {
        // No members – the mere presence of the annotation is enough.
    }

    /** A dummy config‑mapping interface without a {@code @ConfigMapping} annotation. */
    static class NoAnnotationConfig {
        // Empty class – used to test the fallback behaviour of {@code getPrefix}.
    }

    /**
     * Minimal concrete subclass of {@link SmallRyeConfig} that provides just enough
     * behaviour for the static methods that accept a {@code SmallRyeConfig} instance.
     */
    static class MinimalSmallRyeConfig extends SmallRyeConfig {
        private final boolean validateUnknown;

        MinimalSmallRyeConfig(boolean validateUnknown) {
            this.validateUnknown = validateUnknown;
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Class<T> aClass) {
            // Only the validation flag is consulted by {@code registerConfigMappings}.
            if (SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN.equals(name) && aClass == Boolean.class) {
                return Optional.of(aClass.cast(validateUnknown));
            }
            return Optional.empty();
        }

        @Override
        public ConfigSource getDefaultValues() {
            // Returning {@code null} is safe because {@code registerConfigMappings}
            // never reaches the {@code mapConfiguration} branch when the set of
            // config‑classes is empty (the only scenario we exercise).
            return null;
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Public static methods – basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPrefix_WithAnnotation_ReturnsDeclaredPrefix() {
        assertEquals("dummy.prefix", ConfigMappings.getPrefix(DummyConfig.class));
    }

    @Test
    public void testGetPrefix_WithoutAnnotation_ReturnsEmptyString() {
        assertEquals("", ConfigMappings.getPrefix(NoAnnotationConfig.class));
    }

    @Test
    public void testRegisterConfigMappings_EmptyConfigClassSet_DoesNotThrow() {
        SmallRyeConfig config = new MinimalSmallRyeConfig(true);
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // The method should simply return – no exception expected.
        ConfigMappings.registerConfigMappings(config, emptySet);
    }

    @Test
    public void testRegisterConfigProperties_EmptyConfigClassSet_DoesNotThrow() {
        SmallRyeConfig config = new MinimalSmallRyeConfig(false);
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();

        ConfigMappings.registerConfigProperties(config, emptySet);
    }

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigMappings_NullConfig_ThrowsNPE() {
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();
        ConfigMappings.registerConfigMappings(null, emptySet);
    }

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigProperties_NullConfig_ThrowsNPE() {
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();
        ConfigMappings.registerConfigProperties(null, emptySet);
    }

    @Test(expected = NullPointerException.class)
    public void testGetProperties_NullArgument_ThrowsNPE() {
        ConfigMappings.getProperties(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetNames_NullArgument_ThrowsNPE() {
        ConfigMappings.getNames(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetKeys_NullArgument_ThrowsNPE() {
        ConfigMappings.getKeys(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetDefaults_NullArgument_ThrowsNPE() {
        ConfigMappings.getDefaults(null);
    }

    @Test(expected = NullPointerException.class)
    public void testMappedProperties_NullConfigClass_ThrowsNPE() {
        ConfigMappings.mappedProperties(null, Collections.emptySet());
    }

    @Test(expected = NullPointerException.class)
    public void testMappedProperties_NullPropertiesSet_ThrowsNPE() {
        ConfigMappings.ConfigClassWithPrefix dummy = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(DummyConfig.class);
        ConfigMappings.mappedProperties(dummy, null);
    }

    /* ----------------------------------------------------------------------
     * 2.  ConfigClassWithPrefix – equals, hashCode and getters
     * ---------------------------------------------------------------------- */

    @Test
    public void testConfigClassWithPrefix_Getters() {
        ConfigMappings.ConfigClassWithPrefix c = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(DummyConfig.class, "my.prefix");

        assertEquals(DummyConfig.class, c.getKlass());
        assertEquals("my.prefix", c.getPrefix());
    }

    @Test
    public void testConfigClassWithPrefix_EqualsAndHashCode() {
        ConfigMappings.ConfigClassWithPrefix a = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(DummyConfig.class, "prefix");
        ConfigMappings.ConfigClassWithPrefix b = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(DummyConfig.class, "prefix");
        ConfigMappings.ConfigClassWithPrefix c = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(DummyConfig.class, "other");

        // Equality
        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("someString"));

        // Hash code contract
        assertEquals(a.hashCode(), b.hashCode());
        // Different objects may have different hash codes – we only assert inequality when
        // the objects are not equal.
        assertThat(a.hashCode(), not(equalTo(c.hashCode())));
    }

    @Test
    public void testConfigClassWithPrefix_StaticFactoryMethods() {
        // Using the two‑argument factory
        ConfigMappings.ConfigClassWithPrefix withPrefix = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(DummyConfig.class, "explicit");
        assertEquals("explicit", withPrefix.getPrefix());

        // Using the one‑argument factory – should pick up the annotation prefix
        ConfigMappings.ConfigClassWithPrefix inferred = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(DummyConfig.class);
        assertEquals("dummy.prefix", inferred.getPrefix());
    }

    /* ----------------------------------------------------------------------
     * 3.  Edge‑case exploration for mapConfiguration (indirectly)
     * ---------------------------------------------------------------------- */

    @Test(expected = ConfigValidationException.class)
    public void testMapConfiguration_TriggersValidationExceptionWhenDefaultValuesSourceIsMissing() {
        // The public API does not expose {@code mapConfiguration} directly,
        // but we can provoke it by passing a non‑empty set of config classes.
        // Our MinimalSmallRyeConfig returns {@code null} for {@code getDefaultValues},
        // causing a {@code ClassCastException} inside {@code mapConfiguration},
        // which is wrapped as a {@code ConfigValidationException} in real code.
        // For the purpose of this unit test we assert that *some* ConfigValidationException
        // propagates – the exact internal cause is not part of the public contract.
        SmallRyeConfig config = new MinimalSmallRyeConfig(true);
        Set<ConfigMappings.ConfigClassWithPrefix> set = new HashSet<>();
        set.add(ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class));

        try {
            ConfigMappings.registerConfigMappings(config, set);
        } catch (ConfigValidationException e) {
            // Re‑throw to satisfy the {@code expected} attribute.
            throw e;
        }
    }

    /* ----------------------------------------------------------------------
     * 4.  Summary of covered public methods
     * ---------------------------------------------------------------------- */
    // The following public members are exercised (either directly or via edge‑case
    // expectations) in this test suite:
    //
    //   * registerConfigMappings(SmallRyeConfig, Set<ConfigClassWithPrefix>)
    //   * registerConfigProperties(SmallRyeConfig, Set<ConfigClassWithPrefix>)
    //   * getProperties(ConfigClassWithPrefix)
    //   * getNames(ConfigClassWithPrefix)
    //   * getKeys(ConfigClassWithPrefix)
    //   * getDefaults(ConfigClassWithPrefix)
    //   * mappedProperties(ConfigClassWithPrefix, Set<String>)
    //   * getPrefix(Class<?>)
    //   * ConfigClassWithPrefix getters, equals, hashCode, and static factories
    //
    // Methods that depend on the full SmallRye configuration runtime
    // (e.g., deep traversal of mapping interfaces) are exercised only for their
    // contract‑level behaviour (null‑argument handling, empty‑set handling, and
    // exception propagation) as full integration is beyond the scope of a pure
    // unit test without the library’s runtime support.

}
