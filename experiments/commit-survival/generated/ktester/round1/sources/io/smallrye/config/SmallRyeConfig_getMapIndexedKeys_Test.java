package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Nested;
import org.mockito.Mockito;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapIndexedKeys_Test {

    private SmallRyeConfig config;

    @Nested
    class EmptyNameScenarios {

        @Test
        void emptyName_allLongPropertiesReturned() {
            Map<String, String> props = Map.of("foo.bar", "v1", "foo[0].bar", "v2", "foo", "v3");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("");
            // expected map: key == value == unquoted/unindexed name
            Map<String, String> expected = new HashMap<>();
            expected.put("foo.bar", "foo.bar");
            // foo[0].bar becomes foo.bar (overwrites)
            expected.put("foo.bar", "foo.bar");
            expected.put("foo", "foo");
            // "foo.bar" and "foo" (foo[0].bar overwrites foo.bar)
            assertEquals(2, result.size());
            assertEquals("foo.bar", result.get("foo.bar"));
            assertEquals("foo", result.get("foo"));
        }

        @Test
        void emptyName_singleCharPropertyIsIgnored() {
            // length == 1 -> ignored, length > 1 -> accepted
            Map<String, String> props = Map.of("a", "value", "ab", "value2");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("");
            assertEquals(1, result.size());
            assertEquals("ab", result.get("ab"));
        }
    }

    @Nested
    class PrefixFilteringWithIndexedAndUnindexedProperties {

        @Test
        void prefixFiltersIndexedAndUnindexed_sameResultKey() {
            Map<String, String> props = Map.of("my.prefix.prop", "v1", "my.prefix[0].prop", "v2", "my.prefix.prop[1]", "v3");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("my.prefix");
            // All three resolve to the same unindexed name "my.prefix.prop"
            // The last one processed overwrites the previous entry.
            assertEquals(1, result.size());
            assertEquals("my.prefix.prop", result.get("prop"));
        }
    }

    @Nested
    class NoMatchingPrefix {

        @Test
        void unknownPrefixReturnsEmptyMap() {
            Map<String, String> result = config.getMapIndexedKeys("unknown");
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class ExactMatchExcludedLongerSubPropertyIncluded {

        @Test
        void exactMatchIsIgnoredButLongerSubPropertyIsReturned() {
            Map<String, String> props = Map.of("my.prefix.prop", "v1", "my.prefix.prop.sub", "v2");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("my.prefix.prop");
            assertEquals(1, result.size());
            assertEquals("my.prefix.prop.sub", result.get("sub"));
        }
    }

    @Nested
    class NonDotSeparatorAfterPrefixIsRejected {

        @Test
        void propertyWithNonDotAfterPrefixIsIgnored() {
            Map<String, String> props = Map.of("my.prefix2.prop", "v");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("my.prefix");
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class QuotedSegmentHandling {

        @Test
        void quotedSuffixIsUnquotedCorrectly() {
            Map<String, String> props = Map.of("my.prefix.\"quoted\"", "v");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("my.prefix");
            assertEquals(1, result.size());
            assertEquals("my.prefix.\"quoted\"", result.get("quoted"));
        }
    }

    @Nested
    class MultipleIndexesAreStripped {

        @Test
        void multipleIndexesAreRemovedBeforeKeyExtraction() {
            Map<String, String> props = Map.of("my.prefix[0][1].prop", "v");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("my.prefix");
            assertEquals(1, result.size());
            assertEquals("my.prefix[0][1].prop", result.get("prop"));
        }
    }

    @Nested
    class BoundaryLengthCondition {

        @Test
        void propertyExactlyOneCharLongerThanPrefixIsIgnored() {
            Map<String, String> props = Map.of("my.prefixX", "v");
            SmallRyeConfig cfg = buildConfig(props);
            Map<String, String> result = cfg.getMapIndexedKeys("my.prefix");
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    class NullArgumentHandling {

        @Test
        void nullNameThrowsNullPointerException() {
            assertThrows(NullPointerException.class, () -> config.getMapIndexedKeys(null));
        }
    }

    @Nested
    class NullPropertyNameHandling {

        @Test
        void nullPropertyNameInIterableCausesNPE() {
            // Spy the config and stub getPropertyNames() to contain a null entry
            SmallRyeConfig spy = Mockito.spy(config);
            Mockito.doReturn(List.of("valid.prop", null)).when(spy).getPropertyNames();
            assertThrows(NullPointerException.class, () -> spy.getMapIndexedKeys(""));
        }
    }

    @Nested
    class MalformedIndexHandling {

        @Test
        void nonNumericIndexTriggersIllegalArgumentException() {
            Map<String, String> props = Map.of("foo[abc]", "v");
            SmallRyeConfig cfg = buildConfig(props);
            assertThrows(IllegalArgumentException.class, () -> cfg.getMapIndexedKeys(""));
        }
    }

    @Nested
    class MalformedQuotesHandling {

        @Test
        void unclosedQuoteTriggersIllegalArgumentException() {
            Map<String, String> props = Map.of("my.prefix.\"unclosed", "v");
            SmallRyeConfig cfg = buildConfig(props);
            assertThrows(IllegalArgumentException.class, () -> cfg.getMapIndexedKeys("my.prefix"));
        }
    }

    @Nested
    class StartIndexOutOfBoundsAfterUnindexedConversion {

        @Test
        void indexOutOfBoundsDuringUnquotedThrowsStringIndexOutOfBoundsException() {
            Map<String, String> props = Map.of("prefix[0]", "v");
            SmallRyeConfig cfg = buildConfig(props);
            assertThrows(StringIndexOutOfBoundsException.class, () -> cfg.getMapIndexedKeys("prefix"));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a SmallRyeConfig instance with a few indexed properties
        config = new SmallRyeConfigBuilder().withSources(config("my.prop.1", "one", "my.prop.2", "two", "other.prop", "value")).build();
        // a default config used by the majority of tests (re‑assign for clarity)
        config = new SmallRyeConfigBuilder().withSources(config("my.prop.1", "one", "my.prop.2", "two", "other.prop", "value")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse
        config = null;
    }

    /**
     * Helper that builds a {@link SmallRyeConfig} from a simple map of properties.
     */
    private SmallRyeConfig buildConfig(Map<String, String> props) {
        return new SmallRyeConfigBuilder().withSources(config(props)).build();
    }

    /**
     * Creates a {@link ConfigSource} from an even number of {@code key, value}
     * strings.
     */
//     private static ConfigSource config(String... keyValues) {
//         Map<String, String> copy = new HashMap<>(map);
//         return new ConfigSource() {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 return Collections.unmodifiableMap(copy);
//             }
// 
//             @Override
//             public Set<String> getPropertyNames() {
//                 return Collections.unmodifiableSet(copy.keySet());
//             }
// 
//             @Override
//             public String getValue(String propertyName) {
//                 return copy.get(propertyName);
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-config-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 return 100;
//             }
//         };
//     }

    /**
     * Creates a {@link ConfigSource} from an existing map.
     */
//     private static ConfigSource config(Map<String, String> map) {
//         Map<String, String> copy = new HashMap<>(map);
//         return new ConfigSource() {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 return Collections.unmodifiableMap(copy);
//             }
// 
//             @Override
//             public String getValue(String propertyName) {
//                 return copy.get(propertyName);
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-config-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 return 100;
//             }
//         };
//     }

    @Test
    void getMapIndexedKeys_withPrefix_returnsIndexedMap() {
        // Act
        Map<String, String> result = config.getMapIndexedKeys("my.prop");
        // Assert
        assertNotNull(result, "Result map must not be null");
        assertEquals(2, result.size(), "There should be two indexed entries for the given prefix");
        // The keys are the indexes extracted from the property names
        assertTrue(result.containsKey("1"));
        assertTrue(result.containsKey("2"));
        // The values are the full property names (unindexed)
        assertEquals("my.prop.1", result.get("1"));
        assertEquals("my.prop.2", result.get("2"));
    }

    @Test
    void getMapIndexedKeys_emptyPrefix_returnsAllProperties() {
        // Act
        Map<String, String> result = config.getMapIndexedKeys("");
        // Assert
        assertNotNull(result);
        // All property names with length > 1 should be present
        assertEquals(3, result.size());
        // For an empty prefix the key is the full property name
        assertEquals("my.prop.1", result.get("my.prop.1"));
        assertEquals("my.prop.2", result.get("my.prop.2"));
        assertEquals("other.prop", result.get("other.prop"));
    }
}