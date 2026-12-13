import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingProvider_mapConfiguration_Test {

    /**
     * The provider under test.
     */
//     private ConfigMappingProvider provider;

    /**
     * Mocked configuration used in the tests.
     */
    @Mock
//     private SmallRyeConfig mockConfig;

    // dummy classes used only as mapping types
    class DummyConfig {
    }

    class AppConfig {
    }

    class ServiceConfig {
    }

    class BadConfig {
    }

    class XConfig {
    }

    class YConfig {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a provider with *no* roots – this is the default state of a fresh builder.
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        provider = new ConfigMappingProvider(builder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockConfig);
    }

    /**
     * Uses reflection to set a private field on the given object.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            // remove final modifier if present
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(f, f.getModifiers() & (~Modifier.FINAL));
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(("Failed to set field '" + name) + "' via reflection", e);
        }
    }

    /**
     * Creates a {@link ConfigMappingProvider} with the supplied internal state.
     */
//     private ConfigMappingProvider createProvider(Map<String, List<Class<?>>> roots, Map<String, Map<String, Set<String>>> names, List<String> ignoredPaths, boolean validateUnknown) {
//         ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
//         setField(builder, "roots", roots);
//         setField(builder, "names", names);
//         setField(builder, "ignoredPaths", ignoredPaths);
//         setField(builder, "validateUnknown", validateUnknown);
//         // The constructor used in the original test suite is package‑private.
//         return new ConfigMappingProvider(builder);
//     }

    @Test
    void mapConfiguration_whenNoRoots_thenReturnsEmptyMapAndDoesNotTouchConfig() throws Exception {
        // Provider with empty roots (default builder state)
        ConfigMappingProvider emptyProvider = createProvider(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyList(), false);
        // Act
        Map<Class<?>, Map<String, ConfigMappingObject>> result = emptyProvider.mapConfiguration(mockConfig);
        // Assert
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty when the provider has no roots");
        verifyNoInteractions(mockConfig);
    }

    @Test
    void mapConfiguration_whenRootsPresentButValidationFails_throwsConfigValidationException() {
        // Arrange – add a dummy root to the builder.
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        try {
            Field rootsField = ConfigMappingProvider.Builder.class.getDeclaredField("roots");
            rootsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, List<Class<?>>> roots = (Map<String, List<Class<?>>>) rootsField.get(builder);
            roots.put("dummy", Collections.singletonList(Object.class));
        } catch (Exception e) {
            fail("Failed to inject dummy root into builder via reflection", e);
        }
        ConfigMappingProvider providerWithRoot = new ConfigMappingProvider(builder);
        // Act & Assert
        assertThrows(ConfigValidationException.class, () -> providerWithRoot.mapConfiguration(mockConfig), "Expected a ConfigValidationException when validation detects unknown configuration");
    }

    @Test
    void mapConfiguration_whenRootsPresentAndNoValidation_thenReturnsRootsMap() {
        // ----------------------------------------------------------------------
        // Arrange – provider with a single dummy root
        // ----------------------------------------------------------------------
        Map<String, List<Class<?>>> roots = new HashMap<>();
        roots.put("my.prefix", Collections.singletonList(DummyConfig.class));
        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("prop", Collections.singleton("my.prefix.prop"));
        names.put("my.prefix", inner);
        ConfigMappingProvider testProvider = createProvider(roots, names, Collections.emptyList(), false);
        // config does NOT define the validation‑unknown flag
        when(mockConfig.getOptionalValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, boolean.class)).thenReturn(Optional.empty());
        // ----------------------------------------------------------------------
        // Mock static SecretKeys.doUnlocked to return a prepared context
        // ----------------------------------------------------------------------
        ConfigMappingContext mockContext = mock(ConfigMappingContext.class);
        Map<Class<?>, Map<String, ConfigMappingObject>> expectedRootsMap = new HashMap<>();
        expectedRootsMap.put(DummyConfig.class, Collections.emptyMap());
        when(mockContext.getProblems()).thenReturn(Collections.emptyList());
        when(mockContext.getRootsMap()).thenReturn(expectedRootsMap);
        // reportUnknown should never be called in this scenario
        doNothing().when(mockContext).reportUnknown(anyList());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any())).thenAnswer(invocation -> {
                Supplier<?> supplier = invocation.getArgument(0);
                // creates the ConfigMappingContext
                return supplier.get();
            });
            // ------------------------------------------------------------------
            // Act
            // ------------------------------------------------------------------
            Map<Class<?>, Map<String, ConfigMappingObject>> result = testProvider.mapConfiguration(mockConfig);
            // ------------------------------------------------------------------
            // Assert
            // ------------------------------------------------------------------
            assertEquals(expectedRootsMap, result, "The provider should return the map produced by the context");
            // verify that the wrapper was used exactly once
            secretKeysMock.verify(() -> SecretKeys.doUnlocked(any()), times(1));
            // reportUnknown must not be invoked because validation is disabled
            verify(mockContext, never()).reportUnknown(anyList());
        }
    }

    @Test
    void mapConfiguration_whenValidateUnknownEnabledViaConfig_thenReportUnknownIsInvoked() {
        // ----------------------------------------------------------------------
        // Arrange – provider with ignored paths
        // ----------------------------------------------------------------------
        Map<String, List<Class<?>>> roots = Map.of("app", List.of(AppConfig.class));
        Map<String, Map<String, Set<String>>> names = Map.of("app", Map.of("host", Set.of("app.host")));
        List<String> ignored = List.of("app.secret");
        ConfigMappingProvider testProvider = createProvider(roots, names, ignored, false);
        // config forces validation‑unknown to true
        when(mockConfig.getOptionalValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, boolean.class)).thenReturn(Optional.of(Boolean.TRUE));
        ConfigMappingContext mockContext = mock(ConfigMappingContext.class);
        when(mockContext.getProblems()).thenReturn(Collections.emptyList());
        when(mockContext.getRootsMap()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any())).thenAnswer(invocation -> {
                Supplier<?> sup = invocation.getArgument(0);
                // returns the mock context
                return sup.get();
            });
            // ------------------------------------------------------------------
            // Act
            // ------------------------------------------------------------------
            testProvider.mapConfiguration(mockConfig);
            // ------------------------------------------------------------------
            // Assert – reportUnknown must be called with the ignored paths
            // ------------------------------------------------------------------
            verify(mockContext, times(1)).reportUnknown(ignored);
        }
    }

    @Test
    void mapConfiguration_whenValidateUnknownDisabledViaConfig_overridesProviderFlag() {
        // ----------------------------------------------------------------------
        // Arrange – provider flag true but config overrides to false
        // ----------------------------------------------------------------------
        Map<String, List<Class<?>>> roots = Map.of("svc", List.of(ServiceConfig.class));
        Map<String, Map<String, Set<String>>> names = Map.of("svc", Map.of("url", Set.of("svc.url")));
        ConfigMappingProvider testProvider = createProvider(roots, names, Collections.emptyList(), true);
        // config disables validation‑unknown
        when(mockConfig.getOptionalValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, boolean.class)).thenReturn(Optional.of(Boolean.FALSE));
        ConfigMappingContext mockContext = mock(ConfigMappingContext.class);
        when(mockContext.getProblems()).thenReturn(Collections.emptyList());
        when(mockContext.getRootsMap()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any())).thenAnswer(invocation -> {
                Supplier<?> sup = invocation.getArgument(0);
                return sup.get();
            });
            // ------------------------------------------------------------------
            // Act
            // ------------------------------------------------------------------
            testProvider.mapConfiguration(mockConfig);
            // ------------------------------------------------------------------
            // Assert – reportUnknown must NOT be called
            // ------------------------------------------------------------------
            verify(mockContext, never()).reportUnknown(anyList());
        }
    }

    @Test
    void mapConfiguration_whenContextReportsProblems_throwsConfigValidationException() {
        // ----------------------------------------------------------------------
        // Arrange – provider with a root that will produce a problem
        // ----------------------------------------------------------------------
        Map<String, List<Class<?>>> roots = Map.of("bad", List.of(BadConfig.class));
        Map<String, Map<String, Set<String>>> names = Map.of("bad", Map.of("missing", Set.of("bad.missing")));
        ConfigMappingProvider testProvider = createProvider(roots, names, Collections.emptyList(), false);
        when(mockConfig.getOptionalValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, boolean.class)).thenReturn(Optional.empty());
        ConfigMappingContext mockContext = mock(ConfigMappingContext.class);
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        when(mockContext.getProblems()).thenReturn(List.of(problem));
        // getRootsMap will never be consulted because an exception is thrown first
        when(mockContext.getRootsMap()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any())).thenAnswer(invocation -> {
                Supplier<?> sup = invocation.getArgument(0);
                return sup.get();
            });
            // ------------------------------------------------------------------
            // Act & Assert
            // ------------------------------------------------------------------
            ConfigValidationException ex = assertThrows(ConfigValidationException.class, () -> testProvider.mapConfiguration(mockConfig), "Mapping problems must be wrapped in ConfigValidationException");
            assertTrue(Arrays.asList(ex.getProblems()).contains(problem), "The thrown exception should contain the problem reported by the context");
        }
    }

    @Test
    void mapConfiguration_whenNullConfigArgument_thenThrowsNullPointerException() {
        // Provider with a dummy root – the exact state does not matter
        ConfigMappingProvider testProvider = createProvider(Map.of("any", List.of(Object.class)), Collections.emptyMap(), Collections.emptyList(), false);
        assertThrows(NullPointerException.class, () -> testProvider.mapConfiguration(null), "Passing a null SmallRyeConfig must result in NPE");
    }

    @Test
    void mapConfiguration_whenSecretKeysWrapperThrows_thenExceptionPropagates() {
        // ----------------------------------------------------------------------
        // Arrange – provider with a root (so the wrapper is exercised)
        // ----------------------------------------------------------------------
        ConfigMappingProvider testProvider = createProvider(Map.of("x", List.of(XConfig.class)), Collections.emptyMap(), Collections.emptyList(), false);
        when(mockConfig.getOptionalValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, boolean.class)).thenReturn(Optional.empty());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any())).thenThrow(new IllegalStateException("unlock failed"));
            // ------------------------------------------------------------------
            // Act & Assert
            // ------------------------------------------------------------------
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> testProvider.mapConfiguration(mockConfig), "Exception from SecretKeys.doUnlocked must propagate");
            assertEquals("unlock failed", ex.getMessage());
        }
    }

    @Test
    void mapConfiguration_whenContextProblemsIsNull_thenNullPointerExceptionPropagates() {
        // ----------------------------------------------------------------------
        // Arrange – provider with a root
        // ----------------------------------------------------------------------
        ConfigMappingProvider testProvider = createProvider(Map.of("x", List.of(XConfig.class)), Collections.emptyMap(), Collections.emptyList(), false);
        when(mockConfig.getOptionalValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, boolean.class)).thenReturn(Optional.empty());
        ConfigMappingContext mockContext = mock(ConfigMappingContext.class);
        // Simulate a buggy context returning null for problems
        when(mockContext.getProblems()).thenReturn(null);
        when(mockContext.getRootsMap()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any())).thenAnswer(invocation -> {
                Supplier<?> sup = invocation.getArgument(0);
                return sup.get();
            });
            // ------------------------------------------------------------------
            // Act & Assert
            // ------------------------------------------------------------------
            assertThrows(NullPointerException.class, () -> testProvider.mapConfiguration(mockConfig), "A null problems list should cause NPE");
        }
    }

    @Test
    void mapConfiguration_whenConfigGetOptionalValueThrowsConfigException_thenPropagates() {
        // ----------------------------------------------------------------------
        // Arrange – provider with a root
        // ----------------------------------------------------------------------
        ConfigMappingProvider testProvider = createProvider(Map.of("y", List.of(YConfig.class)), Collections.emptyMap(), Collections.emptyList(), false);
        // Simulate ConfigException from getOptionalValue
        when(mockConfig.getOptionalValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, boolean.class)).thenThrow(new ConfigException("invalid type"));
        ConfigMappingContext mockContext = mock(ConfigMappingContext.class);
        when(mockContext.getProblems()).thenReturn(Collections.emptyList());
        when(mockContext.getRootsMap()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any())).thenAnswer(invocation -> {
                Supplier<?> sup = invocation.getArgument(0);
                return sup.get();
            });
            // ------------------------------------------------------------------
            // Act & Assert
            // ------------------------------------------------------------------
            ConfigException ex = assertThrows(ConfigException.class, () -> testProvider.mapConfiguration(mockConfig), "ConfigException from getOptionalValue must propagate");
            assertEquals("invalid type", ex.getMessage());
        }
    }
}