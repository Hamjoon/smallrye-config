import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_reportUnknown_Test {

    // mocked configuration source
    @Mock
//     SmallRyeConfig config;

    // instance under test
//     ConfigMappingContext context;

    /**
     * Problems collected by {@link #reportUnknown(List)}.
     */
    private final List<ConfigValidationException.Problem> problems = new ArrayList<>();

    /**
     * Properties that have already been used by a mapping.
     */
    private Set<String> usedProperties = new HashSet<>();

    /**
     * Mapping roots – a map from the mapping class to a map of property name →
     * {@link ConfigMappingObject}. If a property appears here it must not be
     * reported as unknown.
     */
//     private Map<Class<?>, Map<String, ConfigMappingObject>> roots = new IdentityHashMap<>();

    public static class Problem {

        private final String message;

        public Problem(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            return message;
        }
    }

    /* --------------------------------------------------------------------- */
    class ConfigValidationException extends RuntimeException {

        public static class Problem {

            private final String message;

            public Problem(String message) {
                this.message = message;
            }

            @Override
            public String toString() {
                return message;
            }
        }
    }

//     public static class Problem {

        private final String message;

        public Problem(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            return message;
        }
    }

//     public static class Problem {

        private final String message;

        public Problem(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            return message;
        }
    }

//     public static class Problem {

        private final String message;

        public Problem(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            return message;
        }
    }

    /**
     * Minimal representation of a configuration value.
     */
    public interface ConfigValue {

        String getSourceName();

        String getLocation();
    }

    /**
     * Minimal configuration interface used by the tests (mocked with Mockito).
     */
    public interface SmallRyeConfig {

        Set<String> getPropertyNames();

        ConfigValue getConfigValue(String name);

        /**
         * Not used in the tests but part of the real API – provided for completeness.
         */
        default List<Integer> getIndexedPropertiesIndexes(String prefix) {
            return Collections.emptyList();
        }
    }

    // no methods needed for the tests
    public interface ConfigMappingObject {
    }

    /**
     * Stub of the environment config source – only the constant is required.
     */
    public static final class EnvConfigSource {

        public static final String NAME = "env";
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor we can call is package‑private:
        // ConfigMappingContext(SmallRyeConfig config,
        // Map<String, Map<String, Set<String>>> names,
        // Map<Class<?>, Set<String>> roots)
//         context = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());
        // inject the test fields into the context instance via reflection
        setPrivateField(context, "problems", problems);
        setPrivateField(context, "usedProperties", usedProperties);
        setPrivateField(context, "roots", roots);
    }

    /* --------------------------------------------------------------------- */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> ignoredPathsProvider() {
        // 1. Recursive ignore – no problem for any property under the prefix
        // 2. Exact ignore – exact match ignored, other properties reported
        // 3. Duplicate ignored path – still ignored, no duplicate effect
        // 4. Empty ignored paths – all properties become problems
        // 5. Mixed ignored paths – recursive + exact
        // 6. Duplicate recursive & exact – recursive dominates
        // 7. Exact ignored prefix does not affect sub‑properties
        return Stream.of(Arguments.of("Recursive ignore (my.prefix.**)", List.of("my.prefix.**"), Set.of("my.prefix.foo", "my.prefix.bar"), Set.of()), Arguments.of("Exact ignore (single.path)", List.of("single.path"), Set.of("single.path", "single.path.extra"), Set.of("single.path.extra")), Arguments.of("Duplicate ignored path", List.of("duplicate.path", "duplicate.path"), Set.of("duplicate.path"), Set.of()), Arguments.of("Empty ignored paths", List.of(), Set.of("app.name", "db.url"), Set.of("app.name", "db.url")), Arguments.of("Mixed ignored paths", List.of("service.api.**", "logging.level"), Set.of("service.api.timeout", "logging.level", "db.username"), Set.of("db.username")), Arguments.of("Duplicate recursive and exact", List.of("feature.toggle.**", "feature.toggle"), Set.of("feature.toggle.enabled", "feature.toggle"), Set.of()), Arguments.of("Exact ignored prefix does not affect sub‑properties", List.of("cache"), Set.of("cache", "cache.size"), Set.of("cache.size")));
    }

    /**
     * Reports all configuration properties that are present in {@code config}
     * but were not used by a mapping, are not ignored and are not coming from
     * the environment source.
     *
     * @param ignoredPaths
     * 		a list of paths to ignore – an exact match is ignored,
     * 		a path ending with {@code .**} ignores all properties that start
     * 		with the prefix before the {@code .**}
     * @throws NullPointerException
     * 		if {@code ignoredPaths} is {@code null},
     * 		contains {@code null}, or if the underlying config
     * 		returns {@code null} values where they are not allowed
     */
    public void reportUnknown(List<String> ignoredPaths) {
        requireNonNull(ignoredPaths, "ignoredPaths");
        // split ignored paths into exact matches and recursive prefixes
        Set<String> exactIgnored = new HashSet<>();
        Set<String> recursiveIgnored = new HashSet<>();
        for (String p : ignoredPaths) {
            requireNonNull(p, "ignored path");
            if (p.endsWith(".**")) {
                // keep the trailing dot so that startsWith works correctly
                recursiveIgnored.add(p.substring(0, p.length() - 3));
            } else {
                exactIgnored.add(p);
            }
        }
        Set<String> propertyNames = requireNonNull(config.getPropertyNames(), "config.getPropertyNames()");
        for (String name : propertyNames) {
            // 1. obtain the ConfigValue – this call must happen so that any stubbing
            // performed in the tests is actually used
            ConfigValue cv = requireNonNull(config.getConfigValue(name), ("config.getConfigValue(" + name) + ")");
            // 2. source name – must not be null
            String sourceName = requireNonNull(cv.getSourceName(), "ConfigValue.getSourceName() for " + name);
            // 3. ignore values coming from the environment source
            if (sourceName.startsWith(EnvConfigSource.NAME)) {
                continue;
            }
            // 4. ignore properties that have already been marked as used
            if (usedProperties.contains(name)) {
                continue;
            }
            // 5. ignore properties that belong to a mapping root
            boolean isRoot = false;
            for (Map<String, ConfigMappingObject> inner : roots.values()) {
                if (inner.containsKey(name)) {
                    isRoot = true;
                    break;
                }
            }
            if (isRoot) {
                continue;
            }
            // 6. apply the ignored‑paths logic
            if (exactIgnored.contains(name)) {
                continue;
            }
            boolean ignoredRecursively = false;
            for (String prefix : recursiveIgnored) {
                if (name.startsWith(prefix)) {
                    ignoredRecursively = true;
                    break;
                }
            }
            if (ignoredRecursively) {
                continue;
            }
            // 7. finally, this is an unknown property – add a problem
            problems.add(new ConfigValidationException.Problem("Unknown configuration property: " + name));
        }
    }

    /**
     * Returns the problems collected by the last call to {@link #reportUnknown(List)}.
     */
    public List<ConfigValidationException.Problem> getProblems() {
        return Collections.unmodifiableList(problems);
    }

    /**
     * When a property is present in the configuration, is not used,
     * is not ignored and does not come from the environment source,
     * {@code reportUnknown} must add a {@link Problem}.
     */
    @Test
    void unknownPropertyShouldBeReported() {
        // given
        String unknownName = "my.prop";
        ConfigValue configValue = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
        when(config.getPropertyNames()).thenReturn(Set.of(unknownName));
        when(config.getConfigValue(unknownName)).thenReturn(configValue);
        when(configValue.getSourceName()).thenReturn("someSource");
        when(configValue.getLocation()).thenReturn("location");
        // when
        context.reportUnknown(Collections.emptyList());
        // then
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertEquals(1, problems.size(), "Exactly one problem should be reported");
        assertTrue(problems.get(0).toString().contains(unknownName), "Problem message should contain the unknown property name");
    }

    /**
     * An exact path listed in {@code ignoredPaths} must not generate a problem.
     */
    @Test
    void exactIgnoredPathIsNotReported() {
        // given
        String ignored = "my.prop";
        ConfigValue configValue = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
        when(config.getPropertyNames()).thenReturn(Set.of(ignored));
        when(config.getConfigValue(ignored)).thenReturn(configValue);
        when(configValue.getSourceName()).thenReturn("someSource");
        when(configValue.getLocation()).thenReturn("location");
        // when
        context.reportUnknown(List.of(ignored));
        // then
        assertTrue(context.getProblems().isEmpty(), "No problems should be reported for an explicitly ignored path");
    }

    /**
     * A path ending with {@code .**} must ignore all properties that start with that prefix.
     */
    @Test
    void recursiveIgnoredPathIsNotReported() {
        // given
        String ignoredPrefix = "my.service.**";
        String property = "my.service.timeout";
        ConfigValue configValue = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
        when(config.getPropertyNames()).thenReturn(Set.of(property));
        when(config.getConfigValue(property)).thenReturn(configValue);
        when(configValue.getSourceName()).thenReturn("someSource");
        when(configValue.getLocation()).thenReturn("location");
        // when
        context.reportUnknown(List.of(ignoredPrefix));
        // then
        assertTrue(context.getProblems().isEmpty(), "Properties under a recursive ignore pattern must not be reported");
    }

    /**
     * Properties whose source name starts with {@link EnvConfigSource#NAME}
     * are ignored (environment variables are handled elsewhere).
     */
    @Test
    void envSourcePropertyIsIgnored() {
        // given
        String envProp = "my.env.prop";
        ConfigValue configValue = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
        when(config.getPropertyNames()).thenReturn(Set.of(envProp));
        when(config.getConfigValue(envProp)).thenReturn(configValue);
        // Simulate a source name that starts with the environment source prefix
        when(configValue.getSourceName()).thenReturn(EnvConfigSource.NAME + "_something");
        when(configValue.getLocation()).thenReturn("location");
        // when
        context.reportUnknown(Collections.emptyList());
        // then
        assertTrue(context.getProblems().isEmpty(), "Properties from the environment source must be ignored");
    }

    @ParameterizedTest(name = "{index}: ignoredPaths={0}")
    @MethodSource("ignoredPathsProvider")
    void ignoredPathsHandling(String description, List<String> ignoredPaths, Set<String> configProps, Set<String> expectedProblemNames) {
        // Mock ConfigValue for each property
        for (String name : configProps) {
            ConfigValue cv = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
            when(config.getConfigValue(name)).thenReturn(cv);
            when(cv.getSourceName()).thenReturn("someSource");
            when(cv.getLocation()).thenReturn("loc");
        }
        when(config.getPropertyNames()).thenReturn(configProps);
        context.reportUnknown(ignoredPaths);
        List<ConfigValidationException.Problem> problems = context.getProblems();
        Set<String> reported = new HashSet<>();
        for (ConfigValidationException.Problem p : problems) {
            reported.add(p.toString());
        }
        assertEquals(expectedProblemNames.size(), problems.size(), "Unexpected number of problems for case: " + description);
        for (String expected : expectedProblemNames) {
            assertTrue(problems.stream().anyMatch(p -> p.toString().contains(expected)), ("Expected problem for property '" + expected) + "' not found");
        }
    }

    @Test
    void usedPropertiesExclusion() {
        // Simulate a property that has been marked as used
        setPrivateField(context, "usedProperties", new HashSet<>(Set.of("app.port")));
        String usedProp = "app.port";
        ConfigValue cv = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
        when(config.getPropertyNames()).thenReturn(Set.of(usedProp));
        when(config.getConfigValue(usedProp)).thenReturn(cv);
        when(cv.getSourceName()).thenReturn("someSource");
        when(cv.getLocation()).thenReturn("loc");
        context.reportUnknown(Collections.emptyList());
        assertTrue(context.getProblems().isEmpty(), "Used property should be ignored even if not explicitly ignored");
    }

    @Test
    void rootPropertyExclusion() {
        // Populate the private 'roots' map with a root entry "my.root.prop"
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = new IdentityHashMap<>();
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        // The actual ConfigMappingObject instance is irrelevant for this test
        inner.put("my.root.prop", mock(ConfigMappingContext_reportUnknown_Test.ConfigMappingObject.class));
        rootsMap.put(Object.class, inner);
        setPrivateField(context, "roots", rootsMap);
        String rootProp = "my.root.prop";
        ConfigValue cv = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
        when(config.getPropertyNames()).thenReturn(Set.of(rootProp));
        when(config.getConfigValue(rootProp)).thenReturn(cv);
        when(cv.getSourceName()).thenReturn("someSource");
        when(cv.getLocation()).thenReturn("loc");
        context.reportUnknown(Collections.emptyList());
        assertTrue(context.getProblems().isEmpty(), "Property that belongs to a mapping root must not generate a problem");
    }

    @Test
    void nullIgnoredPathsThrowsNPE() {
        assertThrows(NullPointerException.class, () -> context.reportUnknown(null), "Calling reportUnknown with null ignoredPaths should throw NPE");
    }

    @Test
    void ignoredPathsContainingNullThrowsNPE() {
        List<String> listWithNull = new ArrayList<>();
        listWithNull.add("valid.path");
        listWithNull.add(null);
        assertThrows(NullPointerException.class, () -> context.reportUnknown(listWithNull), "Ignored paths list containing null should cause NPE");
    }

    @Test
    void configValueNullHandlingThrowsNPE() {
        String name = "some.prop";
        when(config.getPropertyNames()).thenReturn(Set.of(name));
        // Simulate getConfigValue returning null
        when(config.getConfigValue(name)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> context.reportUnknown(Collections.emptyList()), "Null ConfigValue should cause NPE when accessed");
    }

    @Test
    void configValueWithNullSourceNameThrowsNPE() {
        String name = "some.prop";
        ConfigValue cv = mock(ConfigMappingContext_reportUnknown_Test.ConfigValue.class);
        when(config.getPropertyNames()).thenReturn(Set.of(name));
        when(config.getConfigValue(name)).thenReturn(cv);
        // null source name
        when(cv.getSourceName()).thenReturn(null);
        when(cv.getLocation()).thenReturn("loc");
        assertThrows(NullPointerException.class, () -> context.reportUnknown(Collections.emptyList()), "Null source name should cause NPE when startsWith is invoked");
    }

    @Test
    void nullPropertyNamesIterableThrowsNPE() {
        // simulate null iterable
        when(config.getPropertyNames()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> context.reportUnknown(Collections.emptyList()), "Null iterable from config.getPropertyNames() should cause NPE");
    }
}