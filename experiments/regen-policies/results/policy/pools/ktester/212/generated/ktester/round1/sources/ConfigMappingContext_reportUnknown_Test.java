package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_reportUnknown_Test {

    @Mock
    SmallRyeConfig // mocked configuration source
    config;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder // mocked builder used by the constructor
    mappingBuilder;

    // the instance under test
    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // MappingBuilder returns empty collections so the constructor does not populate any mappings
        when(mappingBuilder.getMappingsInstances()).thenReturn(Collections.emptyMap());
        when(mappingBuilder.getMappings()).thenReturn(Collections.emptySet());
        // Create the context – the constructor will invoke matchPropertiesWithEnv(..) which is
        // private; we rely on the mock to keep side‑effects to a minimum.
        context = new ConfigMappingContext(config, mappingBuilder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock interactions between tests
        reset(config, mappingBuilder);
    }

    /**
     * Helper that creates a {@link ConfigValue} mock with the supplied source name.
     */
    private ConfigValue mockConfigValue(String sourceName) {
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getSourceName()).thenReturn(sourceName);
        when(cv.getLocation()).thenReturn("location-of-" + (sourceName == null ? "null" : sourceName));
        return cv;
    }

    /**
     * Adds the supplied property names to the private {@code usedProperties}
     * set of the context via reflection.
     */
    private void addUsedProperties(String... props) {
        try {
            Field f = ConfigMappingContext.class.getDeclaredField("usedProperties");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<String> set = (Set<String>) f.get(context);
            Collections.addAll(set, props);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideIgnoredPathScenarios() {
        return Stream.of(// 1) ignored exact name only – property should be ignored
        Arguments.of("Exact ignored name suppresses problem", Set.of("ignore.me"), Set.of("ignore.me", "other.prop"), Map.of("ignore", new Object()), 0), // 2) ignored prefix only – both properties ignored
        Arguments.of("Ignored prefix suppresses problems", Set.of("ignore.prefix.**"), Set.of("ignore.prefix.one", "ignore.prefix.two"), Map.of("ignore.prefix", new Object()), 0), // 3) no ignored paths – property matches root -> problem
        Arguments.of("No ignored paths, root match creates problem", Collections.emptySet(), Set.of("root.prop"), Map.of("root", new Object()), 1));
    }

    @Test
    void unknownPropertyShouldBeReportedAsProblem() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        Set<String> propertyNames = Set.of("app.foo");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        // no source name → not an env source
        when(config.getConfigValue("app.foo")).thenReturn(mockConfigValue(null));
        // nothing ignored
        Set<String> ignoredPaths = Collections.emptySet();
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        context.reportUnknown(ignoredPaths);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertEquals(1, context.getProblems().size(), "A problem should be added for the unknown property");
        ConfigValidationException.Problem problem = context.getProblems().get(0);
        assertTrue(problem.getMessage().contains("app.foo"), "Problem message should contain the unknown property name");
    }

    @Test
    void exactIgnoredPropertyIsNotReported() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        Set<String> propertyNames = Set.of("app.bar");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("app.bar")).thenReturn(mockConfigValue(null));
        // The ignored path matches the property exactly
        Set<String> ignoredPaths = Set.of("app.bar");
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        context.reportUnknown(ignoredPaths);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertTrue(context.getProblems().isEmpty(), "No problem should be reported for a property that is explicitly ignored");
    }

    @Test
    void prefixIgnoredPropertyIsNotReported() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        Set<String> propertyNames = Set.of("app.qux.one", "app.qux.two");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Ignored prefix "app.qux.**" should ignore both properties
        Set<String> ignoredPaths = Set.of("app.qux.**");
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        context.reportUnknown(ignoredPaths);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertTrue(context.getProblems().isEmpty(), "Properties whose prefix is ignored should not generate problems");
    }

    @Test
    void propertyFromEnvSourceIsNotReported() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        Set<String> propertyNames = Set.of("app.env");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        // Simulate a source name that starts with EnvConfigSource.NAME
        String envSourceName = EnvConfigSource.NAME + "-myEnv";
        when(config.getConfigValue("app.env")).thenReturn(mockConfigValue(envSourceName));
        Set<String> ignoredPaths = Collections.emptySet();
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        context.reportUnknown(ignoredPaths);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertTrue(context.getProblems().isEmpty(), "Properties originating from an environment source must be ignored");
    }

    /**
     * Inserts the supplied {@code mappings} map into the private {@code mappings}
     * field of the context via reflection.
     */
    @SuppressWarnings("unchecked")
    private void setInternalMappings(Map<Class<?>, Map<String, Object>> mappings) {
        try {
            Field f = ConfigMappingContext.class.getDeclaredField("mappings");
            f.setAccessible(true);
            f.set(context, mappings);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 1. Ignored paths handling **
     */
    @Test
    void ignoredPathsAreSeparatedIntoPrefixesAndNames() {
        // ignoredPaths contains a prefix (my.prefix.**) and an exact name
        Set<String> ignoredPaths = Set.of("my.prefix.**", "exact.property");
        Set<String> propertyNames = Set.of("my.prefix.foo", "exact.property", "other.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        // All config values are non‑env sources
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Populate a mapping so that "my.prefix.foo" would normally be reported
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("my.prefix", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        // Both ignored entries must suppress problems
        assertTrue(context.getProblems().isEmpty(), "Properties matching ignored prefix or exact name must not generate problems");
    }

    @Test
    void simpleIgnoredPathIsTreatedAsExactName() {
        Set<String> ignoredPaths = Set.of("simple");
        Set<String> propertyNames = Set.of("simple", "simple.extra");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Mapping that would cause "simple.extra" to be reported if not ignored
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("simple", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        // "simple" is ignored, "simple.extra" does not match any root (prefix "simple" is a root, but exact name takes precedence)
        // Therefore no problems should be added.
        assertTrue(context.getProblems().isEmpty(), "A simple ignored path should be stored as an exact name and suppress reporting");
    }

    /**
     * 2. Prefix collection handling **
     */
    @Test
    void prefixesClearedWhenEmptyStringKeyPresent() {
        // Simulate a mapping that contains the empty string as a key
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("", new Object(), "my.prefix", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("my.prefix.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("my.prefix.prop")).thenReturn(mockConfigValue(null));
        context.reportUnknown(ignoredPaths);
        // Because the empty string key forces prefixes.clear(), no problem should be recorded
        assertTrue(context.getProblems().isEmpty(), "Presence of empty string key must clear prefixes, preventing problem creation");
    }

    @Test
    void prefixesCollectedFromMappingsWhenNoEmptyKey() {
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("my.prefix", new Object(), "another.prefix", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("my.prefix.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("my.prefix.prop")).thenReturn(mockConfigValue(null));
        context.reportUnknown(ignoredPaths);
        assertEquals(1, context.getProblems().size(), "Property belonging to a collected root must be reported as a problem");
    }

    /**
     * 3. Skipping already used properties **
     */
    @Test
    void usedPropertyIsSkippedBeforeIgnoredCheck() {
        // Mark property as already used
        addUsedProperties("used.prop");
        // also present in ignoredNames
        Set<String> ignoredPaths = Set.of("used.prop");
        Set<String> propertyNames = Set.of("used.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("used.prop")).thenReturn(mockConfigValue(null));
        // Add a mapping so that the property would otherwise match a root
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("used", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "Used properties must be skipped before any ignored‑name logic");
    }

    /**
     * 4. Skipping ignored names and prefixes **
     */
    @Test
    void ignoredNamesAndPrefixesSuppressProblems() {
        Set<String> ignoredPaths = Set.of("ignored.prop", "ignored.prefix.**");
        Set<String> propertyNames = Set.of("ignored.prop", "ignored.prefix.something", "other.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Mapping that would cause "other.prop" to be reported if not ignored
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("other", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertEquals(0, context.getProblems().size(), "Both exact ignored names and ignored prefixes must prevent problem creation");
    }

    /**
     * 5. Root mapping detection and Env source filtering **
     */
    @Test
    void problemAddedWhenPropertyBelongsToRootAndNotFromEnv() {
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("my.prefix", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("my.prefix.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("my.prefix.prop")).thenReturn(mockConfigValue(null));
        context.reportUnknown(ignoredPaths);
        assertEquals(1, context.getProblems().size(), "A problem must be added for a property that belongs to a known root and is not from an Env source");
    }

    @Test
    void envSourcePreventsProblemEvenWhenPropertyBelongsToRoot() {
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("my.prefix", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("my.prefix.envprop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        String envSource = EnvConfigSource.NAME + "-test";
        when(config.getConfigValue("my.prefix.envprop")).thenReturn(mockConfigValue(envSource));
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "Env source properties must be ignored even if they match a root prefix");
    }

    /**
     * 6. Property not belonging to any root **
     */
    @Test
    void propertyWithoutMatchingRootDoesNotCreateProblem() {
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("known.prefix", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("unrelated.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("unrelated.prop")).thenReturn(mockConfigValue(null));
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "Properties that do not match any collected prefix must not generate a problem");
    }

    /**
     * 7. Null ignoredPaths handling **
     */
    @Test
    void nullIgnoredPathsThrowsNPE() {
        Set<String> propertyNames = Set.of("any.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        assertThrows(NullPointerException.class, () -> context.reportUnknown(null), "Passing null for ignoredPaths should result in NullPointerException");
    }

    /**
     * 8. Ignored prefix that is empty (".**") **
     */
    @Test
    void emptyWildcardPrefixIgnoresAllProperties() {
        Set<String> ignoredPaths = Set.of(".**");
        Set<String> propertyNames = Set.of("any.prop", "another.one");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Add a mapping so that properties would normally be reported
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("any", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "An ignored prefix of \"\" (derived from \".**\") must skip every property");
    }

    /**
     * 9. Duplicate ignored entries **
     */
    @Test
    void duplicateIgnoredEntriesDoNotAffectBehaviour() {
        Set<String> ignoredPaths = Set.of("dup.prop", "dup.prop", "dup.prefix.**", "dup.prefix.**");
        Set<String> propertyNames = Set.of("dup.prop", "dup.prefix.something", "other.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Mapping that would cause "other.prop" to be reported
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("other", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        // Only "other.prop" should be reported
        assertEquals(1, context.getProblems().size(), "Duplicates must be collapsed by the Set collections, resulting in normal behaviour");
    }

    /**
     * 10. Overlapping ignored prefix and exact name **
     */
    @Test
    void overlappingIgnoredPrefixAndExactNameBothSuppressProblems() {
        Set<String> ignoredPaths = Set.of("a.b.**", "a.b.c");
        Set<String> propertyNames = Set.of("a.b.c", "a.b.c.d", "a.b.e");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Mapping that would otherwise cause problems for all three properties
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("a.b", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "Both exact ignored name and ignored prefix must suppress problem creation");
    }

    /**
     * 11. ConfigValue sourceName null handling **
     */
    @Test
    void nullSourceNameIsTreatedAsNonEnvAndProblemIsAdded() {
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("root", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("root.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        // sourceName == null
        when(config.getConfigValue("root.prop")).thenReturn(mockConfigValue(null));
        context.reportUnknown(ignoredPaths);
        assertEquals(1, context.getProblems().size(), "A null sourceName does not trigger the Env‑source filter, so a problem must be recorded");
    }

    /**
     * 12. ConfigValue sourceName empty string handling **
     */
    @Test
    void emptySourceNameIsTreatedAsNonEnvAndProblemIsAdded() {
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("root", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("root.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        // empty source name
        when(config.getConfigValue("root.prop")).thenReturn(mockConfigValue(""));
        context.reportUnknown(ignoredPaths);
        assertEquals(1, context.getProblems().size(), "An empty sourceName should not be considered an Env source, thus a problem is added");
    }

    /**
     * 13. Mappings empty – no prefixes collected **
     */
    @Test
    void emptyMappingsResultInNoRootProcessing() {
        // mappings already empty due to default constructor
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("any.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("any.prop")).thenReturn(mockConfigValue(null));
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "When no prefixes are collected, the method must never enter the root‑matching block");
    }

    /**
     * 14. Used property takes precedence over ignored name **
     */
    @Test
    void usedPropertyPrecedesIgnoredNameCheck() {
        addUsedProperties("used.and.ignored");
        Set<String> ignoredPaths = Set.of("used.and.ignored");
        Set<String> propertyNames = Set.of("used.and.ignored");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue("used.and.ignored")).thenReturn(mockConfigValue(null));
        // Mapping that would otherwise cause a problem
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("used.and", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "The used‑property check must win over ignored‑name logic");
    }

    /**
     * 15. Ignored prefix overrides root detection **
     */
    @Test
    void ignoredPrefixBlocksRootDetection() {
        Set<String> ignoredPaths = Set.of("root.prefix.**");
        Set<String> propertyNames = Set.of("root.prefix.something");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("root.prefix", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "Ignored prefix must be evaluated before root detection, preventing a problem");
    }

    /**
     * 16. Ignored exact name overrides root detection **
     */
    @Test
    void ignoredExactNameBlocksRootDetection() {
        Set<String> ignoredPaths = Set.of("root.prefix.exact");
        Set<String> propertyNames = Set.of("root.prefix.exact");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("root.prefix", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertTrue(context.getProblems().isEmpty(), "Exact ignored name must suppress problem even if the property belongs to a root");
    }

    /**
     * 17. ConfigValue location null still creates Problem **
     */
    @Test
    void nullLocationDoesNotPreventProblemCreation() {
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("root", new Object()));
        setInternalMappings(mappings);
        Set<String> ignoredPaths = Collections.emptySet();
        Set<String> propertyNames = Set.of("root.prop");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getSourceName()).thenReturn(null);
        when(cv.getLocation()).thenReturn(null);
        when(config.getConfigValue("root.prop")).thenReturn(cv);
        context.reportUnknown(ignoredPaths);
        assertEquals(1, context.getProblems().size(), "Problem must be created even if ConfigValue.getLocation() returns null");
    }

    /**
     * 18. Ignored prefix with trailing dot (no wildcard) **
     */
    @Test
    void trailingDotWithoutWildcardIsTreatedAsExactName() {
        Set<String> ignoredPaths = Set.of("trailing.dot.");
        Set<String> propertyNames = Set.of("trailing.dot.something", "trailing.dot.");
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // Mapping that would cause a problem for the first property
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, Map.of("trailing.dot.", new Object()));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        // "trailing.dot." is an exact ignored name, but "trailing.dot.something" does NOT match a prefix
        // Therefore only the exact name is ignored; the other property should be reported as a problem
        assertEquals(1, context.getProblems().size(), "Only the exact name should be ignored; the property with extra segment must generate a problem");
    }

    @ParameterizedTest(name = "[{index}] ignoredPath={0}")
    @MethodSource("provideIgnoredPathScenarios")
    void ignoredPathScenarios(String description, Set<String> ignoredPaths, Set<String> propertyNames, Map<String, String> rootMappings, int expectedProblemCount) {
        // configure mocks
        when(config.getPropertyNames()).thenReturn(propertyNames);
        when(config.getConfigValue(anyString())).thenReturn(mockConfigValue(null));
        // set mappings according to the test data
        Map<Class<?>, Map<String, Object>> mappings = new HashMap<>();
        mappings.put(Object.class, new HashMap<>(rootMappings));
        setInternalMappings(mappings);
        context.reportUnknown(ignoredPaths);
        assertEquals(expectedProblemCount, context.getProblems().size(), description);
    }
}
