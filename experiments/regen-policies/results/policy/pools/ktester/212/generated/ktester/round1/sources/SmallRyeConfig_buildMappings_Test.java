package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import java.util.function.Supplier;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_buildMappings_Test {

    /**
     * The method under test, obtained via reflection once for the whole suite.
     */
    private static Method buildMappingsMethod;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the package‑private method once; make it accessible for all tests.
        buildMappingsMethod = SmallRyeConfig.class.getDeclaredMethod("buildMappings", SmallRyeConfigBuilder.class);
        buildMappingsMethod.setAccessible(true);
    }

    /**
     * When the mapping builder is empty the method must return an empty map.
     */
    @Test
    void buildMappingsReturnsEmptyMapWhenNoMappings() throws Exception {
        // GIVEN
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(true);
        // WHEN
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Object>> result = (Map<Class<?>, Map<String, Object>>) buildMappingsMethod.invoke(realConfig, builderMock);
        // THEN
        assertNotNull(result, "Result map must not be null");
        assertTrue(result.isEmpty(), "Result map should be empty when there are no mappings");
    }

    /**
     * When mappings are present and validation is enabled but no problems are reported,
     * the method must return the mappings supplied by {@link ConfigMappingContext}.
     */
    @Test
    void buildMappingsReturnsContextMappingsWhenValid() throws Exception {
        // GIVEN
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(realConfig);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(false);
        when(mappingBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptySet());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        Map<Class<?>, Map<String, Object>> expectedMappings = Collections.singletonMap(String.class, Collections.singletonMap("key", "value"));
        when(contextMock.getMappings()).thenReturn(expectedMappings);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenAnswer(invocation -> contextMock);
            // WHEN
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, Object>> result = (Map<Class<?>, Map<String, Object>>) buildMappingsMethod.invoke(configSpy, builderMock);
            // THEN
            assertEquals(expectedMappings, result, "The mappings returned must be exactly those from the context");
        }
    }

    /**
     * When the {@link ConfigMappingContext} reports validation problems,
     * {@code buildMappings} must throw {@link ConfigValidationException}.
     */
    @Test
    void buildMappingsThrowsWhenValidationProblems() throws Exception {
        // GIVEN
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(realConfig);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(false);
        when(mappingBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptySet());
        ConfigValidationException.Problem dummyProblem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problems = Collections.singletonList(dummyProblem);
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(problems);
        when(contextMock.getMappings()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            // WHEN / THEN
            assertThrows(ConfigValidationException.class, () -> {
                buildMappingsMethod.invoke(configSpy, builderMock);
            }, "Expected ConfigValidationException when validation problems are present");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsValidatesUnknownTrueAndReturnsContextMappings() throws Exception {
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(realConfig);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(false);
        Set<String> ignored = Set.of("foo", "bar");
        when(mappingBuilderMock.getIgnoredPaths()).thenReturn(ignored);
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        Map<Class<?>, Map<String, Object>> expected = Collections.singletonMap(String.class, Collections.singletonMap("k", "v"));
        when(contextMock.getMappings()).thenReturn(expected);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenAnswer(invocation -> contextMock);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, Object>> result = (Map<Class<?>, Map<String, Object>>) buildMappingsMethod.invoke(configSpy, builderMock);
            verify(contextMock).reportUnknown(ignored);
            assertEquals(expected, result);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsValidateUnknownFalseSkipsReportUnknown() throws Exception {
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(realConfig);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(false));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(false);
        when(mappingBuilderMock.getIgnoredPaths()).thenReturn(Set.of("ignored"));
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        Map<Class<?>, Map<String, Object>> expected = Collections.singletonMap(Integer.class, Collections.singletonMap("i", 1));
        when(contextMock.getMappings()).thenReturn(expected);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, Object>> result = (Map<Class<?>, Map<String, Object>>) buildMappingsMethod.invoke(configSpy, builderMock);
            verify(contextMock, never()).reportUnknown(any());
            assertEquals(expected, result);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsValidateUnknownTrueEmptyIgnoredCallsReportUnknown() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(config);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(false);
        when(mappingBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptySet());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        Map<Class<?>, Map<String, Object>> expected = Collections.emptyMap();
        when(contextMock.getMappings()).thenReturn(expected);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, Object>> result = (Map<Class<?>, Map<String, Object>>) buildMappingsMethod.invoke(configSpy, builderMock);
            verify(contextMock).reportUnknown(Collections.emptySet());
            assertSame(expected, result);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsReturnsContextEmptyMapWhenNoMappingsFromContext() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(config);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(false);
        when(mappingBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptySet());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        Map<Class<?>, Map<String, Object>> emptyMap = Collections.emptyMap();
        when(contextMock.getMappings()).thenReturn(emptyMap);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, Object>> result = (Map<Class<?>, Map<String, Object>>) buildMappingsMethod.invoke(configSpy, builderMock);
            assertSame(emptyMap, result, "Should return the exact map instance from the context");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsThrowsWhenValidationProblemsDetected() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(config);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingBuilderMock);
        when(mappingBuilderMock.isEmpty()).thenReturn(false);
        when(mappingBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptySet());
        ConfigValidationException.Problem prob = mock(ConfigValidationException.Problem.class);
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(List.of(prob));
        when(contextMock.getMappings()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            ConfigValidationException thrown = assertThrows(ConfigValidationException.class, () -> buildMappingsMethod.invoke(configSpy, builderMock));
            assertNotNull(thrown.getProblems());
            assertTrue(Arrays.asList(thrown.getProblems()).contains(prob));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsNullBuilderThrowsNPE() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> buildMappingsMethod.invoke(config, (Object) null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsBuilderReturnsNullMappingBuilderThrowsNPE() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> buildMappingsMethod.invoke(config, builderMock));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsSecretKeysDoUnlockedPropagatesRuntimeException() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mbMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mbMock);
        when(mbMock.isEmpty()).thenReturn(false);
        RuntimeException runtime = new RuntimeException("unlock failed");
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenThrow(runtime);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> buildMappingsMethod.invoke(config, builderMock));
            assertSame(runtime, thrown);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsContextConstructionThrowsException() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mbMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mbMock);
        when(mbMock.isEmpty()).thenReturn(false);
        IllegalStateException ise = new IllegalStateException("context init error");
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            // Force the Supplier version to throw the desired exception
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenThrow(ise);
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> buildMappingsMethod.invoke(config, builderMock));
            assertSame(ise, thrown);
        }
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void buildMappingsReportUnknownThrowsConfigException() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig configSpy = spy(config);
//         when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
//         SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
//         SmallRyeConfigBuilder.MappingBuilder mbMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
//         when(builderMock.getMappingsBuilder()).thenReturn(mbMock);
//         when(mbMock.isEmpty()).thenReturn(false);
//         Set<String> ignored = Set.of("foo");
//         when(mbMock.getIgnoredPaths()).thenReturn(ignored);
//         ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
//         ConfigException ce = new ConfigException("report failed");
//         doThrow(ce).when(contextMock).reportUnknown(ignored);
//         when(contextMock.getProblems()).thenReturn(Collections.emptyList());
//         when(contextMock.getMappings()).thenReturn(Collections.emptyMap());
//         try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
//             secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
//             ConfigException thrown = assertThrows(ConfigException.class, () -> buildMappingsMethod.invoke(configSpy, builderMock));
//             assertSame(ce, thrown);
//         }
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsGetProblemsReturnsNullThrowsNPE() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(config);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mbMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mbMock);
        when(mbMock.isEmpty()).thenReturn(false);
        when(mbMock.getIgnoredPaths()).thenReturn(Collections.emptySet());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(null);
        when(contextMock.getMappings()).thenReturn(Collections.emptyMap());
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            NullPointerException npe = assertThrows(NullPointerException.class, () -> buildMappingsMethod.invoke(configSpy, builderMock));
            assertNotNull(npe.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void buildMappingsGetMappingsReturnsNullThrowsNPE() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = spy(config);
        when(configSpy.getOptionalValue(eq(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN), eq(boolean.class))).thenReturn(Optional.of(true));
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mbMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mbMock);
        when(mbMock.isEmpty()).thenReturn(false);
        when(mbMock.getIgnoredPaths()).thenReturn(Collections.emptySet());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        when(contextMock.getMappings()).thenReturn(null);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            NullPointerException npe = assertThrows(NullPointerException.class, () -> buildMappingsMethod.invoke(configSpy, builderMock));
            assertNotNull(npe.getMessage());
        }
    }
}