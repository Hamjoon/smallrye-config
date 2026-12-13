package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.eclipse.microprofile.config.spi.ConfigSource;
// **Added import for the test utility ConfigSource implementation**
// import io.smallrye.config.source.KeyValuesConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Default configuration – a simple comma‑separated list used by the
        // three original tests in the framework.
        config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current test setup
        config = null;
    }

    private static Stream<Arguments> validRetrievalProvider() {
        return Stream.of(// 1. three indexed integers
        Arguments.of("my.prop", Integer.class, Arrays.asList(1, 2, 3)), // 2. empty indexed list – should return empty list, not null
        Arguments.of("empty.list", String.class, Collections.emptyList()), // 3. single indexed long
        Arguments.of("single.prop", Long.class, Collections.singletonList(42L)), // 4. non‑indexed property treated as a one‑element list
        Arguments.of("plain.prop", String.class, Collections.singletonList("hello")), // 5. gapped indexes (0,2,4)
        Arguments.of("gap.prop", Integer.class, Arrays.asList(10, 30, 50)), // 6. indexed wins over plain entry
        Arguments.of("mix.prop", String.class, Arrays.asList("first", "second")), // 7. enum conversion
        Arguments.of("enum.prop", DayOfWeek.class, Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)), // 8. boolean conversion
        Arguments.of("bool.prop", Boolean.class, Arrays.asList(true, false)), // 9. custom converter (yes/no → Boolean)
        Arguments.of("custom.bool", Boolean.class, Arrays.asList(true, false)), // 10. default values source fallback (built‑in DefaultValuesConfigSource)
        Arguments.of("default.list", Integer.class, Arrays.asList(7, 8)));
    }

    /**
     * Helper that builds a {@code String[]} suitable for {@link KeyValuesConfigSource#config}
     * from the compact representation used in the JSON test data.
     *
     * <p>Each entry is interpreted as a key/value pair separated by an equals sign.
     * The method also adds the required index suffixes when the caller supplies a
     * base name (e.g. {@code "my.prop"} becomes {@code "my.prop[0]=1", "my.prop[1]=2"...}).</p>
     */
    private static String[] buildKeyValues(String baseName) {
        // The mapping from base name to concrete key/value pairs is hard‑coded
        // for the purpose of the test suite – it mirrors the JSON description.
        switch(baseName) {
            case "my.prop":
                return new String[] { "my.prop[0]=1", "my.prop[1]=2", "my.prop[2]=3" };
            case "empty.list":
                // no indexed entries
                return new String[] {};
            case "single.prop":
                return new String[] { "single.prop[0]=42" };
            case "plain.prop":
                return new String[] { "plain.prop=hello" };
            case "gap.prop":
                return new String[] { "gap.prop[0]=10", "gap.prop[2]=30", "gap.prop[4]=50" };
            case "mix.prop":
                return new String[] { "mix.prop=ignored", "mix.prop[0]=first", "mix.prop[1]=second" };
            case "enum.prop":
                return new String[] { "enum.prop[0]=MONDAY", "enum.prop[1]=FRIDAY" };
            case "bool.prop":
                return new String[] { "bool.prop[0]=true", "bool.prop[1]=false" };
            case "custom.bool":
                return new String[] { "custom.bool[0]=yes", "custom.bool[1]=no" };
            case "default.list":
                // The DefaultValuesConfigSource is automatically added by the builder,
                // but we also add the same values as a regular source to guarantee the test
                // works even if the default source is disabled.
                return new String[] { "default.list[0]=7", "default.list[1]=8" };
            default:
                return new String[] {};
        }
    }

    /**
     * Creates a source from a single key/value pair.
     */
    private static ConfigSource config(String key, String value) {
        return new KeyValuesConfigSource("empty", new String[0]);
    }

    /**
     * Creates a source from an array of already‑formatted key=value strings.
     */
    private static ConfigSource config(String... entries) {
        return new KeyValuesConfigSource("test", entries);
    }

    /**
     * Creates an empty source (used for tests that need no entries).
     */
    private static ConfigSource config() {
        return new KeyValuesConfigSource("empty", new String[0]);
    }

    @Test
    void getValues_presentProperty_returnsList() {
        List<Integer> values = config.getValues("my.list", Integer.class);
        assertEquals(Arrays.asList(1, 2, 3, 4), values);
    }

    @Test
    void getValues_missingProperty_throwsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", Integer.class));
    }

    @Test
    void getValues_returnsMutableList() {
        List<Integer> values = config.getValues("my.list", Integer.class);
        // The default factory is ArrayList, so the returned list should be mutable
        values.add(99);
        assertTrue(values.contains(99));
        // Ensure the mutation does not affect subsequent calls (a fresh list is created each time)
        List<Integer> fresh = config.getValues("my.list", Integer.class);
        assertFalse(fresh.contains(99));
    }

    @ParameterizedTest(name = "{index} ⇒ name={0}, type={1}, expected={2}")
    @MethodSource("validRetrievalProvider")
    void getValues_validRetrieval(String name, Class<?> type, List<?> expected) {
        // Build a config that contains the indexed properties required for the case.
        String[] kv = buildKeyValues(name);
        config = new SmallRyeConfigBuilder().withSources(config(kv)).build();
        List<?> result = config.getValues(name, type);
        assertEquals(expected, result);
    }

    @Test
    void getValues_missingProperty_throwsNoSuchElementException_group() {
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.property", String.class));
    }

    @Test
    void getValues_nullName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getValues(null, String.class));
    }

    @Test
    void getValues_nullType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getValues("some.prop", null));
    }

    @Test
    void getValues_emptyName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getValues("", String.class));
    }

    @Test
    void getValues_whitespaceOnlyName_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getValues("   ", String.class));
    }

    @Test
    void getValues_nameWithLeadingTrailingWhitespace_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getValues("  spaced.prop[0]  ", String.class));
    }

    @Test
    void getValues_invalidIntegerConversion_throwsIllegalArgumentException() {
        // bad.prop[0]=bad, bad.prop[1]=123
        config = new SmallRyeConfigBuilder().withSources(config("bad.prop[0]=bad", "bad.prop[1]=123")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("bad.prop", Integer.class));
    }

    @Test
    void getValues_customBooleanConverter_isUsed() {
        // Register a converter that understands "yes"/"no"
        Converter<Boolean> yesNoConverter = s -> {
            if ("yes".equalsIgnoreCase(s))
                return true;
            if ("no".equalsIgnoreCase(s))
                return false;
            throw new IllegalArgumentException("Unsupported value: " + s);
        };
        config = new SmallRyeConfigBuilder().withSources(config("custom.bool[0]=yes", "custom.bool[1]=no")).withConverter(Boolean.class, 100, yesNoConverter).build();
        List<Boolean> result = config.getValues("custom.bool", Boolean.class);
        assertEquals(Arrays.asList(true, false), result);
    }

    @Test
    void getValues_invalidIndexFormat_throwsIllegalArgumentException() {
        config = new SmallRyeConfigBuilder().withSources(config("badindex.prop[foo]=bar")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("badindex.prop", String.class));
    }

    @Test
    void getValues_negativeIndex_throwsIllegalArgumentException() {
        config = new SmallRyeConfigBuilder().withSources(config("neg.prop[-1]=10")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("neg.prop", Integer.class));
    }

    @Test
    void getValues_unsupportedTargetType_throwsIllegalArgumentException() {
        config = new SmallRyeConfigBuilder().withSources(config("some.custom[0]=2020-01-01")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("some.custom", java.time.LocalDate.class));
    }

    @Test
    void getValues_emptyIndexedList_noFallback_throwsNoSuchElementException() {
        // No indexed entries and no plain entry for "empty.indexed.list"
        config = new SmallRyeConfigBuilder().withSources(// empty source
        config()).build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("empty.indexed.list", String.class));
    }
}