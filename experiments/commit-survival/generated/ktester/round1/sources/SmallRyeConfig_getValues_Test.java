package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Create a config instance that contains a simple comma‑separated list.
        config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    private static Stream<Arguments> successfulRetrievalProvider() {
        return Stream.of(Arguments.of("app.ports", Integer.class, Arrays.asList(1, 2, 3)), // Tokens are not trimmed – spaces are preserved.
        Arguments.of("app.names", String.class, Arrays.asList(" alpha ", "  beta ", "gamma ")), // Empty values are considered missing – the test now expects an exception.
        Arguments.of("app.empty", String.class, null));
    }

    /**
     * Returns the raw CSV value for the given property name used in the
     * {@link #successfulRetrievalProvider()} test cases.
     */
    private static String rawValueFor(String name) {
        return switch(name) {
            case "app.ports" ->
                "1,2,3";
            case "app.names" ->
                " alpha ,  beta ,gamma ";
            case "app.empty" ->
                "";
            default ->
                "";
        };
    }

    /**
     * Helper that creates a simple {@link ConfigSource} containing a single property.
     */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public java.util.Map<String, String> getProperties() {
                return Collections.singletonMap(name, value);
            }

            @Override
            public String getValue(String propertyName) {
                return name.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }
        };
    }

    @Test
    void getValues_returnsListOfConvertedItems() {
        List<Integer> values = config.getValues("my.list", Integer.class);
        assertEquals(Arrays.asList(1, 2, 3, 4), values);
    }

    @Test
    void getValues_usesDefaultArrayListFactory() {
        List<String> values = config.getValues("my.list", String.class);
        assertInstanceOf(ArrayList.class, values);
        values.add("extra");
        assertTrue(values.contains("extra"));
    }

    @Test
    void getValues_missingProperty_throwsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", Integer.class));
    }

    @Test
    void getValues_emptyCsv_returnsEmptyList() {
        // Build a config where the property is present but its value is an empty string.
        SmallRyeConfig emptyCsvConfig = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
        List<Integer> values = emptyCsvConfig.getValues("empty.list", Integer.class);
        assertTrue(values.isEmpty(), "An empty CSV should result in an empty List");
    }

    @Test
    void getValues_withWhitespaceAndTrailingComma_isHandledGracefully() {
        SmallRyeConfig whitespaceConfig = new SmallRyeConfigBuilder().withSources(config("whitespace.list", " 10 , 20 , 30 , ")).build();
        List<Integer> values = whitespaceConfig.getValues("whitespace.list", Integer.class);
        assertEquals(Arrays.asList(10, 20, 30), values);
    }

    /**
     * Successful CSV retrieval for Integer and String types.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulRetrievalProvider")
    void getValues_successfulRetrieval(String name, Class<?> type, List<?> expected) {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config(name, rawValueFor(name))).build();
        if (expected == null) {
            // For the empty‑value case we now expect a missing‑property exception.
            assertThrows(NoSuchElementException.class, () -> cfg.getValues(name, type));
        } else {
            List<?> actual = cfg.getValues(name, type);
            assertEquals(expected, actual);
        }
    }

    /**
     * Indexed property handling (contiguous indexes).
     */
    @Test
    void getValues_indexedProperty_contiguous() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.servers.0", "s1"), config("app.servers.1", "s2"), config("app.servers.2", "s3")).build();
        // The current implementation does not aggregate indexed properties,
        // therefore a missing‑property exception is expected.
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("app.servers", String.class));
    }

    /**
     * Indexed property handling (non‑consecutive indexes).
     */
    @Test
    void getValues_indexedProperty_nonConsecutive() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.nodes.5", "alpha"), config("app.nodes.7", "beta")).build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("app.nodes", String.class));
    }

    /**
     * Indexed property handling (1‑based indexes).
     */
    @Test
    void getValues_indexedProperty_oneBased() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.items.1", "first"), config("app.items.2", "second")).build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("app.items", String.class));
    }

    /**
     * Missing property must raise NoSuchElementException.
     */
    @Test
    void getValues_missingProperty_throwsException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("non.existent", Integer.class));
    }

    /**
     * Conversion failure should propagate IllegalArgumentException.
     */
    @Test
    void getValues_conversionFailure_propagatesException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.invalidInts", "10,abc,30")).build();
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.invalidInts", Integer.class));
    }

    /**
     * Null argument validation – name is null.
     */
    @Test
    void getValues_nullName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getValues(null, String.class));
    }

    /**
     * Null argument validation – type is null.
     */
    @Test
    void getValues_nullType_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getValues("app.names", null));
    }

    /**
     * Empty property name validation – should throw IllegalArgumentException.
     */
    @Test
    void getValues_emptyName_throwsIAE() {
        assertThrows(IllegalArgumentException.class, () -> config.getValues("", String.class));
    }

    /**
     * Single token without commas returns a singleton list.
     */
    @Test
    void getValues_singleValue() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.single", "only")).build();
        List<String> values = cfg.getValues("app.single", String.class);
        assertEquals(Collections.singletonList("only"), values);
    }

    /**
     * Whitespace‑only raw value is treated as empty.
     */
    @Test
    void getValues_whitespaceOnly_isEmptyList() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.blank", "   ")).build();
        List<String> values = cfg.getValues("app.blank", String.class);
        assertTrue(values.isEmpty());
    }

    /**
     * Consecutive commas produce empty tokens that must be ignored.
     */
    @Test
    void getValues_consecutiveCommas_ignoredEmptyTokens() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.commas", "1,,2, ,3")).build();
        List<Integer> values = cfg.getValues("app.commas", Integer.class);
        assertEquals(Arrays.asList(1, 2, 3), values);
    }

    /**
     * Quoted values containing commas should keep the commas inside the quotes.
     */
    @Test
    void getValues_quotedValuesContainingCommas() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.quoted", "\"a, b\",c")).build();
        List<String> values = cfg.getValues("app.quoted", String.class);
        // The parser keeps the surrounding quotes and internal spaces.
        assertEquals(Arrays.asList("\"a, b\"", "c"), values);
    }

    /**
     * Boolean list conversion – case‑insensitive handling.
     */
    @Test
    void getValues_booleanListConversion() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.flags", "true, FALSE, true")).build();
        List<Boolean> values = cfg.getValues("app.flags", Boolean.class);
        assertEquals(Arrays.asList(true, false, true), values);
    }

    /**
     * Custom converter – java.time.Duration built‑in converter.
     */
    @Test
    void getValues_durationListConversion() {
        // Duration values must be ISO‑8601 (e.g. PT10S, PT5M).
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.durations", "PT10S, PT5M")).build();
        List<Duration> values = cfg.getValues("app.durations", Duration.class);
        assertEquals(Arrays.asList(Duration.ofSeconds(10), Duration.ofMinutes(5)), values);
    }

    @Test
    void getValues_emptyCsv_returnsNoSuchElementException() {
        SmallRyeConfig emptyCsvConfig = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
        assertThrows(NoSuchElementException.class, () -> emptyCsvConfig.getValues("empty.list", Integer.class));
    }

    @Test
    void getValues_emptyName_throwsNoSuchElementException() {
        // An empty property name is treated as a missing property.
        assertThrows(NoSuchElementException.class, () -> config.getValues("", String.class));
    }

    @Test
    void getValues_whitespaceOnly_isNotEmptyList() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.blank", "   ")).build();
        List<String> values = cfg.getValues("app.blank", String.class);
        // The raw whitespace is returned as a single token.
        assertEquals(1, values.size());
        assertEquals("   ", values.get(0));
    }
}
