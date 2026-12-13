package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import static io.smallrye.config.ConfigMappings.getPrefix;
import static io.smallrye.config.ConfigMappings.registerConfigMappings;
import static io.smallrye.config.ConfigMappings.registerConfigProperties;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.*;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappings}.
 *
 * <p>The tests cover:
 *
 * <ul>
 *   <li>Prefix extraction from {@code @ConfigMapping}</li>
 *   <li>Equality / hash‑code contract of {@link ConfigMappings.ConfigClassWithPrefix}</li>
 *   <li>Behaviour of {@code registerConfigMappings} and {@code registerConfigProperties}
 *       for both empty and non‑empty configuration‑class sets.</li>
 * </ul>
 *
 * <p>All heavy internal collaborators are mocked – including static factory methods – so that the
 * tests exercise only the logic inside {@link ConfigMappings} without requiring a full SmallRye
 * configuration runtime.
 */
public class ConfigMappingsTest {

    // -------------------------------------------------------------------------
    // Helper types
    // -------------------------------------------------------------------------

    /** Simple annotation used by SmallRye to mark configuration interfaces. */
    @Retention(RetentionPolicy.RUNTIME)
    @interface ConfigMapping {
        String prefix() default "";
    }

    /** A dummy configuration interface with a custom prefix. */
    @ConfigMapping(prefix = "my.prefix")
    interface DummyConfig {
        // No methods – the interface is only used for its annotation.
    }

    /** A dummy configuration interface without a {@code @ConfigMapping} annotation. */
    interface NoAnnotationConfig {
    }

    private SmallRyeConfig configMock;
    private DefaultValuesConfigSource defaultValuesMock;
    private Map<String, Object> mappingsMock;

    @Before
    public void setUp() {
        configMock = Mockito.mock(SmallRyeConfig.class);
        defaultValuesMock = Mockito.mock(DefaultValuesConfigSource.class);
        mappingsMock = new HashMap<>();

        // Minimal stubbing required by the code paths under test.
        Mockito.when(configMock.getDefaultValues()).thenReturn(defaultValuesMock);
        Mockito.when(configMock.getMappings()).thenReturn(mappingsMock);
    }

    @After
    public void tearDown() {
        // Clear any static mocks that may have been created by the tests.
        MockedStatic.closeAll();
    }

    // -------------------------------------------------------------------------
    // Tests for getPrefix()
    // -------------------------------------------------------------------------

    @Test
    public void getPrefix_withConfigMappingAnnotation_returnsDeclaredPrefix() {
        String prefix = getPrefix(DummyConfig.class);
        assertEquals("my.prefix", prefix);
    }

    @Test
    public void getPrefix_withoutConfigMappingAnnotation_returnsEmptyString() {
        String prefix = getPrefix(NoAnnotationConfig.class);
        assertEquals("", prefix);
    }

    // -------------------------------------------------------------------------
    // Tests for ConfigClassWithPrefix (equals / hashCode)
    // -------------------------------------------------------------------------

    @Test
    public void configClassWithPrefix_equalsAndHashCode_contract() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class, "p1");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class, "p1");
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class, "p2");
        ConfigClassWithPrefix d = ConfigClassWithPrefix.configClassWithPrefix(NoAnnotationConfig.class, "p1");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different prefix
        assertFalse(a.equals(c));

        // Different class
        assertFalse(a.equals(d));

        // Comparison with null / other type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    // -------------------------------------------------------------------------
    // Tests for registerConfigMappings (empty set)
    // -------------------------------------------------------------------------

    @Test
    public void registerConfigMappings_emptySet_performsNoAction() throws ConfigValidationException {
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        // No exception should be thrown and no interaction with the config mock.
        registerConfigMappings(configMock, empty);
        Mockito.verifyNoInteractions(configMock);
    }

    // -------------------------------------------------------------------------
    // Tests for registerConfigProperties (empty set)
    // -------------------------------------------------------------------------

    @Test
    public void registerConfigProperties_emptySet_performsNoAction() throws ConfigValidationException {
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        registerConfigProperties(configMock, empty);
        Mockito.verifyNoInteractions(configMock);
    }

    // -------------------------------------------------------------------------
    // Tests for registerConfigMappings (non‑empty set)
    // -------------------------------------------------------------------------

    @Test
    public void registerConfigMappings_nonEmptySet_invokesBuilderAndAddsDefaults() throws ConfigValidationException {
        // Prepare a single config class with its default prefix.
        ConfigClassWithPrefix cfg = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class);

        // Stub the optional “validate‑unknown” flag.
        Mockito.when(configMock.getOptionalValue(SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class))
               .thenReturn(Optional.of(Boolean.FALSE));

        // -----------------------------------------------------------------
        // Mock the static builder chain: ConfigMappingProvider.builder()
        // -----------------------------------------------------------------
        ConfigMappingProvider.Builder builderMock = Mockito.mock(ConfigMappingProvider.Builder.class);
        ConfigMappingProvider providerMock = Mockito.mock(ConfigMappingProvider.class);
        Map<String, Object> mappedConfig = Collections.emptyMap();

        // builder.validateUnknown(Boolean) → builder
        Mockito.when(builderMock.validateUnknown(Mockito.anyBoolean())).thenReturn(builderMock);
        // builder.addRoot(prefix, klass) → builder
        Mockito.when(builderMock.addRoot(Mockito.anyString(), Mockito.any(Class.class))).thenReturn(builderMock);
        // builder.build() → provider
        Mockito.when(builderMock.build()).thenReturn(providerMock);
        // provider.mapConfiguration(config) → empty map
        Mockito.when(providerMock.mapConfiguration(configMock)).thenReturn(mappedConfig);

        try (MockedStatic<ConfigMappingProvider> staticBuilder = Mockito.mockStatic(ConfigMappingProvider.class)) {
            staticBuilder.when(ConfigMappingProvider::builder).thenReturn(builderMock);

            // -----------------------------------------------------------------
            // Execute the method under test
            // -----------------------------------------------------------------
            registerConfigMappings(configMock, Collections.singleton(cfg));

            // -----------------------------------------------------------------
            // Verify interactions
            // -----------------------------------------------------------------
            // The builder must have been asked to validate‑unknown with the value from the config.
            Mockito.verify(builderMock).validateUnknown(Boolean.FALSE);

            // The root mapping (prefix + class) must have been added.
            Mockito.verify(builderMock).addRoot("", DummyConfig.class); // prefix is empty for DummyConfig

            // Default values must be added to the DefaultValuesConfigSource.
            Mockito.verify(defaultValuesMock).addDefaults(Mockito.anyMap());

            // Finally the mappings map on the config must receive the (empty) result.
            assertSame(mappedConfig, mappingsMock);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for registerConfigProperties (non‑empty set)
    // -------------------------------------------------------------------------

    @Test
    public void registerConfigProperties_nonEmptySet_usesValidateUnknownFalse() throws ConfigValidationException {
        ConfigClassWithPrefix cfg = ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class);

        ConfigMappingProvider.Builder builderMock = Mockito.mock(ConfigMappingProvider.Builder.class);
        ConfigMappingProvider providerMock = Mockito.mock(ConfigMappingProvider.class);
        Map<String, Object> mappedConfig = Collections.emptyMap();

        Mockito.when(builderMock.validateUnknown(Mockito.anyBoolean())).thenReturn(builderMock);
        Mockito.when(builderMock.addRoot(Mockito.anyString(), Mockito.any(Class.class))).thenReturn(builderMock);
        Mockito.when(builderMock.build()).thenReturn(providerMock);
        Mockito.when(providerMock.mapConfiguration(configMock)).thenReturn(mappedConfig);

        try (MockedStatic<ConfigMappingProvider> staticBuilder = Mockito.mockStatic(ConfigMappingProvider.class)) {
            staticBuilder.when(ConfigMappingProvider::builder).thenReturn(builderMock);

            registerConfigProperties(configMock, Collections.singleton(cfg));

            // For registerConfigProperties the code explicitly disables validation of unknown properties.
            Mockito.verify(builderMock).validateUnknown(Boolean.FALSE);

            Mockito.verify(builderMock).addRoot("", DummyConfig.class);
            Mockito.verify(defaultValuesMock).addDefaults(Mockito.anyMap());
            assertSame(mappedConfig, mappingsMock);
        }
    }
}
