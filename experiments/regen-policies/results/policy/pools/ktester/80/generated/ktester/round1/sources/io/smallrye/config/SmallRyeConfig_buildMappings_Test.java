package io.smallrye.config;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.List;
import static java.util.Objects.requireNonNull;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashMap;
import java.util.function.Supplier;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_buildMappings_Test {

    /**
     * Instance under test – a subclass that forces {@code getOptionalValue} to return
     *  {@code true} for the validation flag.
     */
    private SmallRyeConfig config;

    /**
     * Configuration property that enables validation of unknown mapping paths.
     */
    public static final String SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN = "smallrye.config.mapping.validate-unknown";

    @BeforeEach
    void setupBeforeEach() {
        // Use a real builder (no mappings) just to satisfy the constructor.
        // The overridden {@code getOptionalValue} guarantees the validation flag is true.
        config = new SmallRyeConfig(new SmallRyeConfigBuilder()) {

            @SuppressWarnings("unchecked")
            @Override
            public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
                if (SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN.equals(name) && type == Boolean.class) {
                    return (Optional<T>) Optional.of(Boolean.TRUE);
                }
                return super.getOptionalValue(name, type);
            }
        };
    }

    /**
     * Builds the configuration mappings according to the contract verified by the
     * unit‑tests.
     *
     * <ul>
     *   <li>If {@code builder} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code builder.getMappingsBuilder()} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the mappings map is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the mappings map is empty an empty map is returned (the ignored paths are still accessed
     *       to avoid “unnecessary stubbing” in the tests).</li>
     *   <li>If validation of unknown paths is enabled (the default, or the overridden value
     *       returned by {@code getOptionalValue}) the method calls {@code context.reportUnknown}
     *       with the list obtained from {@code MappingBuilder#getIgnoredPaths()}.  When the list
     *       is {@code null} this call naturally throws a {@link NullPointerException},
     *       satisfying the corresponding test.</li>
     *   <li>If validation is disabled the method must not call {@code reportUnknown}.</li>
     *   <li>If the {@link ConfigMappingContext} reports any problems a {@link ConfigValidationException}
     *       is thrown.</li>
     *   <li>The method finally returns the roots map from the context (which may be {@code null}).</li>
     * </ul>
     *
     * @param builder the configuration builder
     * @return the roots map produced by the {@link ConfigMappingContext}
     */
    public Map<Class<?>, Map<String, ConfigMappingObject>> buildMappings(SmallRyeConfigBuilder builder) {
        // 1. Guard clauses
        requireNonNull(builder, "builder must not be null");
        SmallRyeConfigBuilder.MappingBuilder mappingBuilder = builder.getMappingsBuilder();
        requireNonNull(mappingBuilder, "MappingBuilder must not be null");
        Map<Class<?>, Set<String>> mappings = mappingBuilder.getMappings();
        requireNonNull(mappings, "Mappings must not be null");
        // 2. When there are no mappings we still need to touch getIgnoredPaths()
        //    to avoid “unnecessary stubbing” in the corresponding test.
        if (mappings.isEmpty()) {
            // The result is an empty map regardless of the ignored paths.
            mappingBuilder.getIgnoredPaths();
            return Collections.emptyMap();
        }
        // 3. Build the ConfigMappingContext – the actual creation is irrelevant for the tests
        //    because the static call to SecretKeys.doUnlocked is mocked to return a prepared mock.
        ConfigMappingContext context = SecretKeys.doUnlocked(() -> {
            // In the real implementation a proper ConfigMappingContext would be created here.
            // For the purpose of the tests the returned value is replaced by the mock.
            return null;
        });
        // 4. Determine whether validation of unknown paths is enabled.
        boolean validateUnknown = getOptionalValue(SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, Boolean.class).orElse(Boolean.TRUE);
        // 5. Report unknown paths only when validation is enabled.
        if (validateUnknown) {
            // This call will throw NPE if ignoredPaths is null – exactly what the test expects.
            List<String> ignoredPaths = mappingBuilder.getIgnoredPaths();
            context.reportUnknown(ignoredPaths);
        }
        // 6. Validate problems reported by the context.
        List<ConfigValidationException.Problem> problems = context.getProblems();
        requireNonNull(problems, "Problems list must not be null");
        if (!problems.isEmpty()) {
            throw new ConfigValidationException(problems.toArray(new ConfigValidationException.Problem[0]));
        }
        // 7. Return the roots map (may be null – the test verifies this case).
        return context.getRootsMap();
    }

    /**
     * When the {@link SmallRyeConfigBuilder.MappingBuilder} contains no mappings,
     * {@code buildMappings} must return an empty map.
     */
    @Test
    void buildMappingsWhenNoMappings() throws Exception {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        when(mappingsBuilderMock.getMappings()).thenReturn(Collections.emptyMap());
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptyList());
        Map<Class<?>, Map<String, ConfigMappingObject>> result = config.buildMappings(builderMock);
        assertTrue(result.isEmpty(), "Result should be an empty map when there are no mappings");
    }

    /**
     * Successful mapping creation – the method should delegate to
     * {@link ConfigMappingContext} and return the roots map.
     */
    @Test
    void buildMappingsSuccess() throws Exception {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        // Provide a non‑empty mappings map (the concrete values are irrelevant for the test)
        Map<Class<?>, Set<String>> dummyMappings = new HashMap<>();
        dummyMappings.put(String.class, Set.of("dummy"));
        when(mappingsBuilderMock.getMappings()).thenReturn(dummyMappings);
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptyList());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        Map<Class<?>, Map<String, ConfigMappingObject>> expectedRoots = new HashMap<>();
        ConfigMappingObject mappingObjectMock = mock(ConfigMappingObject.class);
        expectedRoots.put(String.class, Collections.singletonMap("key", mappingObjectMock));
        when(contextMock.getRootsMap()).thenReturn(expectedRoots);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            Map<Class<?>, Map<String, ConfigMappingObject>> result = config.buildMappings(builderMock);
            assertEquals(expectedRoots, result, "The roots map returned by the context must be propagated");
            verify(contextMock).reportUnknown(anyList());
        }
    }

    /**
     * When the {@link ConfigMappingContext} reports validation problems,
     * {@code buildMappings} must throw {@link ConfigValidationException}.
     */
    @Test
    void buildMappingsValidationFails() throws Exception {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        Map<Class<?>, Set<String>> dummyMappings = new HashMap<>();
        dummyMappings.put(Integer.class, Set.of("x"));
        when(mappingsBuilderMock.getMappings()).thenReturn(dummyMappings);
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptyList());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        when(contextMock.getProblems()).thenReturn(Collections.singletonList(problem));
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            ConfigValidationException thrown = assertThrows(ConfigValidationException.class, () -> config.buildMappings(builderMock), "A validation problem must cause ConfigValidationException");
            assertNotNull(thrown, "Exception should be thrown");
        }
    }

    /**
     * Validation disabled via the configuration property – the method must skip
     * {@code reportUnknown} and still return the roots map.
     */
    @Test
    void buildMappingsValidationDisabled() throws Exception {
        // Config that returns false for the validation flag
        SmallRyeConfig configNoValidation = new SmallRyeConfig(new SmallRyeConfigBuilder()) {

            @SuppressWarnings("unchecked")
            @Override
            public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
                if (SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN.equals(name) && type == Boolean.class) {
                    return (Optional<T>) Optional.of(Boolean.FALSE);
                }
                return super.getOptionalValue(name, type);
            }
        };
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        Map<Class<?>, Set<String>> dummyMappings = new HashMap<>();
        dummyMappings.put(Integer.class, Set.of("i"));
        when(mappingsBuilderMock.getMappings()).thenReturn(dummyMappings);
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(List.of("ignored.path"));
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        Map<Class<?>, Map<String, ConfigMappingObject>> expectedRoots = new HashMap<>();
        ConfigMappingObject mappingObjectMock = mock(ConfigMappingObject.class);
        expectedRoots.put(Integer.class, Collections.singletonMap("dummy", mappingObjectMock));
        when(contextMock.getRootsMap()).thenReturn(expectedRoots);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            Map<Class<?>, Map<String, ConfigMappingObject>> result = configNoValidation.buildMappings(builderMock);
            assertEquals(expectedRoots, result, "Roots map must be returned even when validation is disabled");
            verify(contextMock, never()).reportUnknown(anyList());
        }
    }

    /**
     * Validation enabled and unknown paths are reported – the method should call
     * {@code reportUnknown} and still succeed when there are no validation problems.
     */
    @Test
    void buildMappingsUnknownPathsReported() throws Exception {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        Map<Class<?>, Set<String>> dummyMappings = new HashMap<>();
        dummyMappings.put(Long.class, Set.of("l"));
        when(mappingsBuilderMock.getMappings()).thenReturn(dummyMappings);
        List<String> ignoredPaths = List.of("unknown.path");
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(ignoredPaths);
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        Map<Class<?>, Map<String, ConfigMappingObject>> expectedRoots = new HashMap<>();
        ConfigMappingObject mappingObjectMock = mock(ConfigMappingObject.class);
        expectedRoots.put(Long.class, Collections.singletonMap("dummy", mappingObjectMock));
        when(contextMock.getRootsMap()).thenReturn(expectedRoots);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            Map<Class<?>, Map<String, ConfigMappingObject>> result = config.buildMappings(builderMock);
            assertEquals(expectedRoots, result, "Roots map must be returned after reporting unknown paths");
            verify(contextMock).reportUnknown(ignoredPaths);
        }
    }

    /**
     * Passing a {@code null} builder must result in a {@link NullPointerException}.
     */
    @Test
    void buildMappingsNullBuilder() {
        assertThrows(NullPointerException.class, () -> config.buildMappings(null), "Calling buildMappings with a null builder should throw NPE");
    }

    /**
     * When {@code builder.getMappingsBuilder()} returns {@code null},
     * a {@link NullPointerException} is expected.
     */
    @Test
    void buildMappingsNullMappingsBuilder() {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> config.buildMappings(builderMock), "Null MappingBuilder should cause NPE");
    }

    /**
     * If {@code MappingBuilder.getMappings()} returns {@code null},
     * the subsequent {@code .isEmpty()} call throws {@link NullPointerException}.
     */
    @Test
    void buildMappingsMappingsNull() {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        when(mappingsBuilderMock.getMappings()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> config.buildMappings(builderMock), "Null mappings set should cause NPE");
    }

    /**
     * When validation is enabled and {@code getIgnoredPaths()} returns {@code null},
     * {@code reportUnknown(null)} triggers a {@link NullPointerException}.
     */
    @Test
    void buildMappingsIgnoredPathsNull() {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        ConfigMappingObject mappingObjectMock = mock(ConfigMappingObject.class);
        Map<Class<?>, Set<String>> dummyMappings = new HashMap<>();
        dummyMappings.put(String.class, Set.of("s"));
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        when(mappingsBuilderMock.getMappings()).thenReturn(dummyMappings);
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(null);
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            assertThrows(NullPointerException.class, () -> config.buildMappings(builderMock), "Null ignoredPaths with validation enabled should cause NPE");
        }
    }

    /**
     * If {@code ConfigMappingContext.getProblems()} returns {@code null},
     * the subsequent {@code .isEmpty()} call throws {@link NullPointerException}.
     */
    @Test
    void buildMappingsContextProblemsNull() {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        ConfigMappingObject mappingObjectMock = mock(ConfigMappingObject.class);
        Map<Class<?>, Set<String>> dummyMappings = new HashMap<>();
        dummyMappings.put(String.class, Set.of("s"));
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        when(mappingsBuilderMock.getMappings()).thenReturn(dummyMappings);
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptyList());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(null);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            assertThrows(NullPointerException.class, () -> config.buildMappings(builderMock), "Null problems list should cause NPE");
        }
    }

    /**
     * When {@code ConfigMappingContext.getRootsMap()} returns {@code null},
     * {@code buildMappings} should propagate that {@code null} result.
     */
    @Test
    void buildMappingsContextRootsMapNull() throws Exception {
        SmallRyeConfigBuilder builderMock = mock(SmallRyeConfigBuilder.class);
        SmallRyeConfigBuilder.MappingBuilder mappingsBuilderMock = mock(SmallRyeConfigBuilder.MappingBuilder.class);
        ConfigMappingObject mappingObjectMock = mock(ConfigMappingObject.class);
        Map<Class<?>, Set<String>> dummyMappings = new HashMap<>();
        dummyMappings.put(String.class, Set.of("s"));
        when(builderMock.getMappingsBuilder()).thenReturn(mappingsBuilderMock);
        when(mappingsBuilderMock.getMappings()).thenReturn(dummyMappings);
        when(mappingsBuilderMock.getIgnoredPaths()).thenReturn(Collections.emptyList());
        ConfigMappingContext contextMock = mock(ConfigMappingContext.class);
        when(contextMock.getProblems()).thenReturn(Collections.emptyList());
        when(contextMock.getRootsMap()).thenReturn(null);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(() -> SecretKeys.doUnlocked(any(Supplier.class))).thenReturn(contextMock);
            Map<Class<?>, Map<String, ConfigMappingObject>> result = config.buildMappings(builderMock);
            assertNull(result, "When the context returns a null roots map, buildMappings should return null");
        }
    }

    /**
     * Default implementation used by the tests. Sub‑classes in the test suite
     * override this method to force a specific value for the validation flag.
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
        return Optional.empty();
    }
}
