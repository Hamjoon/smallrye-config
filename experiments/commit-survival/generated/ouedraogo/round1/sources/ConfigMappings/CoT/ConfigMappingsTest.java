package io.smallrye.config;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;


import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.Map;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * JUnit‑4 test suite for {@link ConfigMappings}.
 *
 * The suite follows the steps requested:
 * <ul>
 *   <li>list of public methods (see comments in the test class)</li>
 *   <li>basic functionality tests for each method</li>
 *   <li>edge‑case / exception tests</li>
 *   <li>combined test file</li>
 * </ul>
 *
 * Because {@code ConfigMappings} heavily depends on static factory methods
 * (e.g. {@code ConfigMappingLoader.getConfigMapping}) and on internal
 * configuration classes, the tests use {@code Mockito.mockStatic} to provide
 * lightweight stubs that keep the execution path simple while still exercising
 * the public API.
 *
 * The tests do **not** attempt to verify the full recursive property‑mapping
 * algorithm – that would require the whole SmallRye configuration implementation.
 * Instead they verify that the public methods behave correctly when the
 * underlying mapping information is empty, and that they correctly handle
 * edge‑cases such as empty input sets or missing annotations.
 */
public class ConfigMappingsTest {

    /* --------------------------------------------------------------------- *
     *  Public methods of ConfigMappings (extracted for reference)
     * --------------------------------------------------------------------- *
     *
     * public static void registerConfigMappings(SmallRyeConfig config,
     *                                            Set<ConfigClassWithPrefix> configClasses)
     *                                            throws ConfigValidationException
     *
     * public static void registerConfigProperties(SmallRyeConfig config,
     *                                              Set<ConfigClassWithPrefix> configClasses)
     *                                              throws ConfigValidationException
     *
     * public static Map<Class<?>, Map<String, Map<String, Property>>> getProperties(
     *                                            ConfigClassWithPrefix configClass)
     *
     * public static Map<String, Map<String, Set<String>>> getNames(
     *                                            ConfigClassWithPrefix configClass)
     *
     * public static Set<String> getKeys(ConfigClassWithPrefix configClass)
     *
     * public static Map<String, String> getDefaults(ConfigClassWithPrefix configClass)
     *
     * public static Set<String> mappedProperties(ConfigClassWithPrefix configClass,
     *                                            Set<String> properties)
     *
     * static String getPrefix(Class<?> type)
     *
     * public static final class ConfigClassWithPrefix { … }
     *
     * --------------------------------------------------------------------- */

    private SmallRyeConfig mockConfig;
    private MockedStatic<ConfigMappingLoader> mockedLoader;

    @Before
    public void setUp() {
        mockConfig = Mockito.mock(SmallRyeConfig.class);
        mockedLoader = Mockito.mockStatic(ConfigMappingLoader.class);
    }

    @After
    public void tearDown() {
        mockedLoader.close();
    }

    /* --------------------------------------------------------------------- *
     *  1. BASIC FUNCTIONALITY TESTS
     * --------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappings_WithEmptySet_DoesNothing() throws Exception {
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        // No interaction with the config should happen
        ConfigMappings.registerConfigMappings(mockConfig, empty);

        Mockito.verifyNoInteractions(mockConfig);
    }

    @Test
    public void testRegisterConfigMappings_WithNonEmptySet_UsesValidateUnknown() throws Exception {
        // Prepare a dummy ConfigClassWithPrefix
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "dummy");

        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(dummy);

        // Mock the optional value lookup – return FALSE to exercise the branch
        Mockito.when(mockConfig.getOptionalValue(
                SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN,
                Boolean.class)).thenReturn(Optional.of(Boolean.FALSE));

        // Mock the static loader – it is not used by registerConfigMappings directly,
        // but mapConfiguration (private) will call it.  We return a minimal mock that
        // yields an empty property list so the whole call chain finishes without NPE.
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        Mockito.when(mockMapping.getProperties(Mockito.anyBoolean()))
               .thenReturn(Collections.emptyList());
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn(DummyConfig.class);
        mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                    .thenReturn(mockMapping);

        // Execute – we only assert that no exception propagates
        ConfigMappings.registerConfigMappings(mockConfig, set);

        // Verify that the config was asked for the validation flag exactly once
        Mockito.verify(mockConfig).getOptionalValue(
                SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN,
                Boolean.class);
    }

    @Test
    public void testRegisterConfigProperties_WithEmptySet_DoesNothing() throws Exception {
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        ConfigMappings.registerConfigProperties(mockConfig, empty);
        Mockito.verifyNoInteractions(mockConfig);
    }

    @Test
    public void testRegisterConfigProperties_WithNonEmptySet() throws Exception {
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "dummy");
        Set<ConfigClassWithPrefix> set = Collections.singleton(dummy);

        // Mock the static loader as in the previous test
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        Mockito.when(mockMapping.getProperties(Mockito.anyBoolean()))
               .thenReturn(Collections.emptyList());
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn(DummyConfig.class);
        mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                    .thenReturn(mockMapping);

        // No validation flag is read for registerConfigProperties, we just ensure no exception
        ConfigMappings.registerConfigProperties(mockConfig, set);
    }

    @Test
    public void testGetPrefix_WithAnnotation() {
        String prefix = ConfigMappings.getPrefix(AnnotatedConfig.class);
        assertEquals("my.prefix", prefix);
    }

    @Test
    public void testGetPrefix_WithoutAnnotation() {
        String prefix = ConfigMappings.getPrefix(UnannotatedConfig.class);
        assertEquals("", prefix);
    }

    @Test
    public void testConfigClassWithPrefix_EqualsAndHashCode() {
        ConfigClassWithPrefix a = configClassWithPrefix(DummyConfig.class, "pref");
        ConfigClassWithPrefix b = configClassWithPrefix(DummyConfig.class, "pref");
        ConfigClassWithPrefix c = configClassWithPrefix(DummyConfig.class, "other");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
    }

    @Test
    public void testGetProperties_EmptyMapping_ReturnsEmptyMap() {
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "");

        // Mock the loader to return a mapping with no properties
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        Mockito.when(mockMapping.getProperties(Mockito.anyBoolean()))
               .thenReturn(Collections.emptyList());
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn(DummyConfig.class);
        mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                    .thenReturn(mockMapping);

        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(dummy);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetNames_EmptyProperties_ReturnsEmptyMap() {
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "");

        // Same stub as testGetProperties
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        Mockito.when(mockMapping.getProperties(Mockito.anyBoolean()))
               .thenReturn(Collections.emptyList());
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn(DummyConfig.class);
        mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                    .thenReturn(mockMapping);

        Map<String, Map<String, Set<String>>> names = ConfigMappings.getNames(dummy);
        assertNotNull(names);
        assertTrue(names.isEmpty());
    }

    @Test
    public void testGetKeys_EmptyProperties_ReturnsEmptySet() {
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "");

        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        Mockito.when(mockMapping.getProperties(Mockito.anyBoolean()))
               .thenReturn(Collections.emptyList());
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn(DummyConfig.class);
        mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                    .thenReturn(mockMapping);

        Set<String> keys = ConfigMappings.getKeys(dummy);
        assertNotNull(keys);
        assertTrue(keys.isEmpty());
    }

    @Test
    public void testGetDefaults_EmptyProperties_ReturnsEmptyMap() {
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "");

        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        Mockito.when(mockMapping.getProperties(Mockito.anyBoolean()))
               .thenReturn(Collections.emptyList());
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn(DummyConfig.class);
        mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                    .thenReturn(mockMapping);

        Map<String, String> defaults = ConfigMappings.getDefaults(dummy);
        assertNotNull(defaults);
        assertTrue(defaults.isEmpty());
    }

    @Test
    public void testMappedProperties_WithNoMatchingNames_ReturnsEmptySet() {
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "");

        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getNamingStrategy())
               .thenReturn(ConfigMapping.NamingStrategy.VERBATIM);
        Mockito.when(mockMapping.getProperties(Mockito.anyBoolean()))
               .thenReturn(Collections.emptyList());
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn(DummyConfig.class);
        mockedLoader.when(() -> ConfigMappingLoader.getConfigMapping(DummyConfig.class))
                    .thenReturn(mockMapping);

        Set<String> input = new HashSet<>();
        input.add("some.property");
        input.add("another.one");

        Set<String> mapped = ConfigMappings.mappedProperties(dummy, input);
        assertNotNull(mapped);
        assertTrue(mapped.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  2. EDGE CASE / EXCEPTION TESTS
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigMappings_NullConfig_ThrowsNPE() throws Exception {
        Set<ConfigClassWithPrefix> set = Collections.singleton(
                configClassWithPrefix(DummyConfig.class, "p"));
        ConfigMappings.registerConfigMappings(null, set);
    }

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigMappings_NullSet_ThrowsNPE() throws Exception {
        ConfigMappings.registerConfigMappings(mockConfig, null);
    }

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigProperties_NullConfig_ThrowsNPE() throws Exception {
        Set<ConfigClassWithPrefix> set = Collections.singleton(
                configClassWithPrefix(DummyConfig.class, "p"));
        ConfigMappings.registerConfigProperties(null, set);
    }

    @Test(expected = NullPointerException.class)
    public void testRegisterConfigProperties_NullSet_ThrowsNPE() throws Exception {
        ConfigMappings.registerConfigProperties(mockConfig, null);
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
    public void testMappedProperties_NullPropertySet_ThrowsNPE() {
        ConfigClassWithPrefix dummy = configClassWithPrefix(DummyConfig.class, "");
        ConfigMappings.mappedProperties(dummy, null);
    }

    /* --------------------------------------------------------------------- *
     *  3. SUPPORTING DUMMY CLASSES / ANNOTATIONS
     * --------------------------------------------------------------------- */

    // Simple interface annotated with @ConfigMapping – used to test getPrefix()
    @ConfigMapping(prefix = "my.prefix")
    interface AnnotatedConfig {
        String someValue();
    }

    // No annotation – getPrefix() should return empty string
    interface UnannotatedConfig {
        String otherValue();
    }

    // A dummy configuration interface used for the mapping‑related tests.
    // It does not need any methods – the static stubs provide the behaviour.
    interface DummyConfig {
    }
}
