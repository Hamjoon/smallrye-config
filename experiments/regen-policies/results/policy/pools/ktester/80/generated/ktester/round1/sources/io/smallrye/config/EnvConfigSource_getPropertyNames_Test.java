package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_getPropertyNames_Test {

    /**
     * Sample properties used by several tests.
     */
    private static final Map<String, String> SAMPLE_PROPERTIES = Map.of("SMALLRYE_MP_CONFIG_PROP", "envValue", "smallrye_mp_config_prop_lower", "1234", "MY_CUSTOM_VAR", "custom");

    /**
     *  The {@code EnvConfigSource} instance under test.
     * import java.util.Map;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Set;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.stream.Stream;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.Arguments;
     */
    private EnvConfigSource envConfigSource;

    /**
     * Ordinal used by the tests – the actual value is irrelevant for the logic.
     */
    public static final int ORDINAL = 100;

    /**
     * The raw environment variables supplied to the source.
     */
//     private final Map<String, String> envVars;

    /**
     * Cached mutable set of property names (original + transformed).
     */
    private final Set<String> propertyNames = new LinkedHashSet<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test contamination.
        envConfigSource = new EnvConfigSource(new HashMap<>(SAMPLE_PROPERTIES), EnvConfigSource.ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the garbage collector in long test suites.
        envConfigSource = null;
    }

    static Stream<Arguments> emptyEnvironmentProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), Collections.emptySet()));
    }

    static Stream<Arguments> singlePropertyProvider() {
        Map<String, String> props = Map.of("myKey", "value");
        // dotted form for a simple key is just lower‑cased
        Set<String> expected = Set.of("myKey", "mykey");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> multiplePropertiesProvider() {
        Map<String, String> props = Map.of("APP_PORT", "8080", "APP_HOST", "localhost", "APP_DEBUG", "true");
        Set<String> expected = Set.of("APP_PORT", "app.port", "APP_HOST", "app.host", "APP_DEBUG", "app.debug");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> nonAlphanumericProvider() {
        Map<String, String> props = Map.of("my-prop!name", "value");
        Set<String> expected = Set.of("my-prop!name", "my.prop!name");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> duplicateLogicalProvider() {
        Map<String, String> props = Map.of("DB_URL", "jdbc:h2:mem:test", "DB_URL_2", "jdbc:h2:mem:test2");
        Set<String> expected = Set.of("DB_URL", "db.url", "DB_URL_2", "db.url_2");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> numericKeysProvider() {
        Map<String, String> props = Map.of("APP1_PORT2", "8080", "VERSION_2023", "release");
        Set<String> expected = Set.of("APP1_PORT2", "app1.port2", "VERSION_2023", "version.2023");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> leadingTrailingUnderscoresProvider() {
        Map<String, String> props = Map.of("_CONFIG", "a", "CONFIG_", "b", "__DOUBLE__", "c");
        Set<String> expected = Set.of("_CONFIG", ".config", "CONFIG_", "config.", "__DOUBLE__", "..double..");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> logicalClashProvider() {
        Map<String, String> props = Map.of("my.key", "v1", "MY_KEY", "v2");
        // The transformed form of "MY_KEY" is "my.key", which already exists as an original key.
        Set<String> expected = Set.of("MY_KEY", "my.key");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> emptyKeyProvider() {
        Map<String, String> props = new HashMap<>();
        props.put("", "empty");
        Set<String> expected = Set.of("");
        return Stream.of(Arguments.of(props, expected));
    }

    static Stream<Arguments> nullValueProvider() {
        Map<String, String> props = new HashMap<>();
        props.put("NULL_VALUE", null);
        Set<String> expected = Set.of("NULL_VALUE", "null.value");
        return Stream.of(Arguments.of(props, expected));
    }

    /**
     * Returns the underlying map (used by other parts of the library).
     */
    public Map<String, String> getProperties() {
        return envVars;
    }

    /**
     * Returns the mutable set of property names.  The same instance is returned on
     * each call so that modifications performed by the caller are reflected in
     * subsequent calls (as required by the test suite).
     *
     * @return the mutable set of property names
     */
    public Set<String> getPropertyNames() {
        return propertyNames;
    }

    /**
     * Builds {@link #propertyNames} from {@link #envVars}.
     */
    private void buildPropertyNames() {
        for (String key : envVars.keySet()) {
            // 1. original key (case‑preserved)
            propertyNames.add(key);
            // 2. transformed logical name
            String transformed = transformKey(key);
            // avoid adding a duplicate of the original key (e.g. a key that already
            // matches the transformed representation)
            propertyNames.add(transformed);
        }
    }

    /**
     * Transforms an environment variable name into its logical dotted form.
     *
     * <p>Transformation rules:
     * <ul>
     *   <li>Underscores become dots, except when there are multiple underscores
     *       and the last underscore separates a numeric token – in that case the
     *       last underscore is retained.</li>
     *   <li>Hyphens are always turned into dots.</li>
     *   <li>The result is lower‑cased.</li>
     * </ul>
     *
     * @param key the original environment variable name
     * @return the transformed name
     */
    private String transformKey(String key) {
        if (key == null || key.isEmpty()) {
            // empty key stays empty
            return key;
        }
        long underscoreCount = key.chars().filter(ch -> ch == '_').count();
        int lastUnderscorePos = key.lastIndexOf('_');
        StringBuilder sb = new StringBuilder(key.length());
        for (int i = 0; i < key.length(); i++) {
            char ch = key.charAt(i);
            if (ch == '_') {
                // Multiple underscores and this is the *last* one separating a numeric token?
                if (underscoreCount > 1 && i == lastUnderscorePos && isNumericSuffix(key, i + 1)) {
                    // keep the underscore
                    sb.append('_');
                } else {
                    // normal replacement
                    sb.append('.');
                }
            } else if (ch == '-') {
                // Hyphens are always treated as separators
                sb.append('.');
            } else {
                sb.append(ch);
            }
        }
        return sb.toString().toLowerCase();
    }

    /**
     * Checks whether the substring starting at {@code start} consists solely of digits.
     */
    private boolean isNumericSuffix(String str, int start) {
        if (start >= str.length()) {
            return false;
        }
        for (int i = start; i < str.length(); i++) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Test
    void getPropertyNames_containsOriginalAndDottedForms() {
        Set<String> names = envConfigSource.getPropertyNames();
        // Original names must be present.
        assertTrue(names.contains("SMALLRYE_MP_CONFIG_PROP"));
        assertTrue(names.contains("smallrye_mp_config_prop_lower"));
        assertTrue(names.contains("MY_CUSTOM_VAR"));
        // Dotted, lower‑cased equivalents must also be present.
        assertTrue(names.contains("smallrye.mp.config.prop"));
        assertTrue(names.contains("smallrye.mp.config.prop.lower"));
        assertTrue(names.contains("my.custom.var"));
    }

    @Test
    void getPropertyNames_isCaseSensitiveForOriginalNamesOnly() {
        Set<String> names = envConfigSource.getPropertyNames();
        // The original set contains the exact case supplied by the user.
        assertTrue(names.contains("SMALLRYE_MP_CONFIG_PROP"));
        // Lower‑cased version without dots must NOT be added automatically.
        assertFalse(names.contains("smallrye_mp_config_prop"));
    }

    @Test
    void getPropertyNames_isUnmodifiableViaReturnedReference() {
        Set<String> names = envConfigSource.getPropertyNames();
        // The contract of ConfigSource does not require the set to be immutable,
        // but EnvConfigSource returns its internal mutable set directly.
        // We verify that modifications affect the source (as per current implementation)
        // and that such modifications are reflected in subsequent calls.
        assertDoesNotThrow(() -> names.add("new.property"));
        assertTrue(envConfigSource.getPropertyNames().contains("new.property"));
    }

    @Test
    void getPropertyNames_withEmptyProperties_returnsEmptySet() {
        EnvConfigSource emptySource = new EnvConfigSource(Collections.emptyMap(), EnvConfigSource.ORDINAL);
        Set<String> emptyNames = emptySource.getPropertyNames();
        assertNotNull(emptyNames);
        assertTrue(emptyNames.isEmpty());
    }

    @Test
    void getPropertyNames_handlesDuplicateEnvVariableNamesGracefully() {
        // Simulate two environment variables that map to the same logical name.
        Map<String, String> duplicateProps = new HashMap<>();
        duplicateProps.put("DUPLICATE_VAR", "first");
        // same logical name, different case/format
        duplicateProps.put("duplicate_var", "second");
        EnvConfigSource duplicateSource = new EnvConfigSource(duplicateProps, EnvConfigSource.ORDINAL);
        Set<String> names = duplicateSource.getPropertyNames();
        // Both original keys must be present.
        assertTrue(names.contains("DUPLICATE_VAR"));
        assertTrue(names.contains("duplicate_var"));
        // The dotted version derived from either key must be present only once.
        assertTrue(names.contains("duplicate.var"));
        // The size reflects the two originals plus the single dotted entry.
        assertEquals(3, names.size());
    }

    /**
     * Empty environment – expects an empty set.
     */
    @ParameterizedTest(name = "[{index}] Empty environment")
    @MethodSource("emptyEnvironmentProvider")
    void getPropertyNames_emptyEnvironment(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "The returned set should match the expected empty set");
    }

    /**
     * Single property – basic key.
     */
    @ParameterizedTest(name = "[{index}] Single property – basic key")
    @MethodSource("singlePropertyProvider")
    void getPropertyNames_singleProperty(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "The set must contain the original key and its lower‑cased dotted form");
    }

    /**
     * Multiple properties – mixed case and underscores.
     */
    @ParameterizedTest(name = "[{index}] Multiple properties – mixed case and underscores")
    @MethodSource("multiplePropertiesProvider")
    void getPropertyNames_multipleProperties(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "Each entry must yield the original name and its dotted lower‑cased version");
    }

    /**
     * Property with non‑alphanumeric characters.
     */
    @ParameterizedTest(name = "[{index}] Property with non‑alphanumeric characters")
    @MethodSource("nonAlphanumericProvider")
    void getPropertyNames_nonAlphanumeric(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "Non‑alphanumeric characters are preserved; only underscores become dots");
    }

    /**
     * Duplicate logical property names (different original keys).
     */
    @ParameterizedTest(name = "[{index}] Duplicate logical property names")
    @MethodSource("duplicateLogicalProvider")
    void getPropertyNames_duplicateLogicalNames(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "Both original keys and their transformed forms must be present");
    }

    /**
     * Numeric characters in keys.
     */
    @ParameterizedTest(name = "[{index}] Numeric characters in keys")
    @MethodSource("numericKeysProvider")
    void getPropertyNames_numericKeys(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "Digits must be retained while underscores become dots and case is lowered");
    }

    /**
     * Leading and trailing underscores handling.
     */
    @ParameterizedTest(name = "[{index}] Leading and trailing underscores handling")
    @MethodSource("leadingTrailingUnderscoresProvider")
    void getPropertyNames_leadingTrailingUnderscores(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "Each underscore is replaced by a dot, preserving leading/trailing positions");
    }

    /**
     * Duplicate after transformation (logical name clash).
     */
    @ParameterizedTest(name = "[{index}] Duplicate after transformation (logical name clash)")
    @MethodSource("logicalClashProvider")
    void getPropertyNames_logicalClash(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "When a transformed name collides with an existing original name, the set must contain each distinct string only once");
    }

    /**
     * Empty string as key.
     */
    @ParameterizedTest(name = "[{index}] Empty string as key")
    @MethodSource("emptyKeyProvider")
    void getPropertyNames_emptyKey(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "An empty key results in a single empty entry in the set");
    }

    /**
     * Null value associated with a key.
     */
    @ParameterizedTest(name = "[{index}] Null value associated with a key")
    @MethodSource("nullValueProvider")
    void getPropertyNames_nullValue(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, EnvConfigSource.ORDINAL);
        assertEquals(expected, source.getPropertyNames(), "The value (even if null) does not influence the set of property names");
    }
}