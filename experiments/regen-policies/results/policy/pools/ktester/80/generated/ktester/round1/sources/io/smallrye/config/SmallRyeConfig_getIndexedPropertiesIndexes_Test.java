package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedPropertiesIndexes_Test {

    /**
     * Builds a {@link SmallRyeConfig} containing the supplied property names.
     * All values are dummy strings ("v").
     */
    private SmallRyeConfig buildConfig(String... propertyNames) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        for (String name : propertyNames) {
            builder.withSources(config(name, "v"));
        }
        return builder.build();
    }

    private static Stream<Arguments> validIndexedExtractionProvider() {
        return Stream.of(// three indexed properties, out of order, should be deduped & sorted
        Arguments.of("my.prop", new String[] { "my.prop[0]", "my.prop[2]", "my.prop[1]" }, List.of(0, 1, 2), "numeric indexes 0,2,1 – expect sorted list"), // extra characters after the closing bracket are allowed
        Arguments.of("my.prop", new String[] { "my.prop[5]extra" }, List.of(5), "index 5 with extra characters after the bracket"), // two different numeric indexes, one is double‑digit
        Arguments.of("my.prop", new String[] { "my.prop[0]", "my.prop[10]" }, List.of(0, 10), "indexes 0 and 10"), // out‑of‑order indexes
        Arguments.of("my.prop", new String[] { "my.prop[3]", "my.prop[1]", "my.prop[2]" }, List.of(1, 2, 3), "indexes 3,1,2 – expect sorted"), // empty prefix matches any name that starts with '['
        Arguments.of("", new String[] { "[0]", "[2].", "[1]" }, List.of(0, 1), "empty prefix – ignore '[2].' because it ends with a dot"), // duplicate indexed property names – Set should deduplicate
        Arguments.of("my.prop", new String[] { "my.prop[0]", "my.prop[0]" }, List.of(0), "duplicate index 0"));
    }

    private static Stream<Arguments> invalidIndexedExtractionProvider() {
        return Stream.of(// property ends with a dot – should be ignored
        Arguments.of("my.prop", new String[] { "my.prop[10]." }, Collections.emptyList(), "dot suffix"), // non‑numeric content inside brackets
        Arguments.of("my.prop", new String[] { "my.prop[abc]" }, Collections.emptyList(), "non‑numeric content"), // missing closing bracket
        Arguments.of("my.prop", new String[] { "my.prop[5" }, Collections.emptyList(), "missing closing bracket"), // name does not start with the supplied prefix
        Arguments.of("my.prop", new String[] { "other.prop[0]" }, Collections.emptyList(), "different prefix"), // exact match without any characters after the prefix
        Arguments.of("my.prop", new String[] { "my.prop" }, Collections.emptyList(), "exact match without index"));
    }

    /**
     * Simple {@link ConfigSource} implementation that contains a single property.
     */
    private static ConfigSource config(String name, String value) {
        Map<String, String> map = Collections.singletonMap(name, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                // default ordinal for test sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void simpleConsecutiveIndexes() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "a"), config("my.prop[1]", "b"), config("my.prop[2]", "c")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals(Arrays.asList(0, 1, 2), indexes);
    }

    @Test
    void nonConsecutiveIndexesAreSorted() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[5]", "e"), config("my.prop[2]", "b"), config("my.prop[9]", "i")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals(Arrays.asList(2, 5, 9), indexes);
    }

    @Test
    void ignoreNonNumericOrMalformedIndexes() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// non‑numeric
        config("my.prop[abc]", "bad"), // missing closing ]
        config("my.prop[1]extra", "bad2"), // missing closing ]
        config("my.prop[3", "bad3"), // empty inside brackets
        config("my.prop[]", "bad4"), // ends with a dot, should be ignored
        config("my.prop[4].", "bad5")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        // No valid numeric indexes → empty list
        assertTrue(indexes.isEmpty());
    }

    @Test
    void ignorePropertiesWithSamePrefixButNoBracket() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.extra", "value"), config("my.prop", "value"), config("my.prop[0]", "zero")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        // Only the proper indexed property should be returned
        assertEquals(Arrays.asList(0), indexes);
    }

    @Test
    void ignorePropertiesThatEndWithDotAfterIndex() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0].", "shouldBeIgnored"), config("my.prop[1].sub", "valid")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        // Only index 1 is valid because the property ending with '.' is excluded by the implementation
        assertEquals(Arrays.asList(1), indexes);
    }

    @Test
    void emptyResultWhenNoMatchingProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("other.prop[0]", "x"), config("another", "y")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertTrue(indexes.isEmpty());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validIndexedExtractionProvider")
    void validIndexedExtraction(String prefix, String[] names, List<Integer> expected, String description) {
        SmallRyeConfig config = buildConfig(names);
        List<Integer> actual = config.getIndexedPropertiesIndexes(prefix);
        assertEquals(expected, actual, "Unexpected indexes for prefix '" + prefix + "'");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidIndexedExtractionProvider")
    void invalidIndexedExtraction(String prefix, String[] names, List<Integer> expected, String description) {
        SmallRyeConfig config = buildConfig(names);
        List<Integer> actual = config.getIndexedPropertiesIndexes(prefix);
        assertEquals(expected, actual, "Expected empty list for case: " + description);
    }

    @Test
    void nestedBracketStructureExtractsFirstIndexOnly() {
        SmallRyeConfig config = buildConfig("my.prop[0][1]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals(List.of(0), indexes, "Only the first bracketed index should be considered");
    }

    @Test
    void suffixAfterClosingBracketIsAcceptedWhenNotEndingWithDot() {
        SmallRyeConfig config = buildConfig("my.prop[0].sub");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals(List.of(0), indexes, "Index 0 should be captured despite suffix");
    }

    @Test
    void leadingZerosAreParsedCorrectly() {
        SmallRyeConfig config = buildConfig("my.prop[001]", "my.prop[010]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals(List.of(1, 10), indexes, "Leading zeros should be ignored by Integer.parseInt");
    }

    @Test
    void veryLargeIndexIsHandled() {
        SmallRyeConfig config = buildConfig("my.prop[999999999]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals(List.of(999_999_999), indexes);
    }

    @Test
    void negativeNumberIsNotConsideredNumeric() {
        SmallRyeConfig config = buildConfig("my.prop[-1]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertTrue(indexes.isEmpty(), "Negative numbers should be ignored");
    }

    @Test
    void whitespaceInsideBracketIsNotNumeric() {
        SmallRyeConfig config = buildConfig("my.prop[ 2]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertTrue(indexes.isEmpty(), "Whitespace makes the content non‑numeric");
    }

    @Test
    void alphanumericContentIsIgnored() {
        SmallRyeConfig config = buildConfig("my.prop[2a]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertTrue(indexes.isEmpty(), "Alphanumeric content should be ignored");
    }

    @Test
    void nullPropertyArgumentThrowsNPE() {
        SmallRyeConfig config = buildConfig("my.prop[0]");
        assertThrows(NullPointerException.class, () -> config.getIndexedPropertiesIndexes(null), "Passing null as property should throw NPE");
    }

    @Test
    void emptyConfigReturnsEmptyList() {
        // no sources
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertTrue(indexes.isEmpty(), "Empty configuration should yield empty result");
    }

    @Test
    void prefixLongerThanAnyPropertyNameReturnsEmpty() {
        SmallRyeConfig config = buildConfig("my.prop[0]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop.long");
        assertTrue(indexes.isEmpty(), "Longer prefix should match nothing");
    }

    @Test
    void emptyPrefixWithMixedNames() {
        SmallRyeConfig config = buildConfig("[0]", "foo", "bar[1]");
        List<Integer> indexes = config.getIndexedPropertiesIndexes("");
        // Only "[0]" and "bar[1]" contribute numeric indexes; "foo" is ignored
        assertEquals(List.of(0, 1), indexes);
    }

    @Test
    void getPropertyNamesReturnsNullThrowsNPE() {
        // Spy the config to stub getPropertyNames()
        SmallRyeConfig real = buildConfig("my.prop[0]");
        SmallRyeConfig spy = Mockito.spy(real);
        doReturn(null).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getIndexedPropertiesIndexes("my.prop"), "Null iterable from getPropertyNames() should cause NPE");
    }

    @Test
    void propertyNamesIterableContainsNullElementThrowsNPE() {
        // Create a config whose getPropertyNames() returns a collection with a null entry
        SmallRyeConfig real = buildConfig("my.prop[0]");
        SmallRyeConfig spy = Mockito.spy(real);
        Set<String> withNull = new HashSet<>();
        for (String s : real.getPropertyNames()) {
            withNull.add(s);
        }
        withNull.add(null);
        doReturn(withNull).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getIndexedPropertiesIndexes("my.prop"), "Null element inside property names iterable should cause NPE");
    }

    @Test
    void indexOverflowThrowsNumberFormatException() {
        // Index value larger than Integer.MAX_VALUE
        // 2^31
        String overflow = "my.prop[2147483648]";
        SmallRyeConfig config = buildConfig(overflow);
        assertThrows(NumberFormatException.class, () -> config.getIndexedPropertiesIndexes("my.prop"), "Parsing an index larger than Integer.MAX_VALUE should throw NumberFormatException");
    }
}
