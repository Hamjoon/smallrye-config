package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
// added import
import java.util.Set;

class SmallRyeConfig_getIndexedProperties_Test {

    /* ----------------------------------------------------------------------
     *  Helper to create a ConfigSource with a single key/value pair
     * ---------------------------------------------------------------------- */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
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
                // any positive ordinal – the default used by SmallRyeConfigBuilder is fine
                return 100;
            }

            // ------------------------------------------------------------------
            //  ConfigSource requires this method; we provide a single‑element set
            // ------------------------------------------------------------------
            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }
        };
    }

    @Test
    void getIndexedProperties_simpleNumericIndexes() {
        SmallRyeConfig config = // numeric indexes – note the order is intentionally scrambled
        new SmallRyeConfigBuilder().// numeric indexes – note the order is intentionally scrambled
        withSources(// non‑numeric index – should be ignored
        config("my.prop[2]", "v2"), // non‑numeric index – should be ignored
        config("my.prop[10]", "v10"), // non‑numeric index – should be ignored
        config("my.prop[1]", "v1"), // same prefix but no index – should be ignored
        config("my.prop[abc]", "ignore"), config("my.prop", "ignore")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        // Collections.sort sorts lexicographically, therefore "[10]" comes before "[1]" and "[2]"
        assertEquals(List.of("my.prop[10]", "my.prop[1]", "my.prop[2]"), indexed);
    }

    @Test
    void getIndexedProperties_excludesNonMatchingPrefix() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "v0"), config("other.prop[0]", "ignore"), config("my.prop2[0]", "ignore")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertEquals(List.of("my.prop[0]"), indexed);
    }

    @Test
    void getIndexedProperties_excludesMalformedAndTrailingDot() {
        SmallRyeConfig config = // missing closing bracket – ignored
        new SmallRyeConfigBuilder().// missing closing bracket – ignored
        withSources(// trailing dot after the indexed property – ignored by the method
        config("my.prop[0", "ignore"), // valid indexed property with a suffix after the index – should be included
        config("my.prop[0].", "ignore"), config("my.prop[0].sub", "ok")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertEquals(List.of("my.prop[0].sub"), indexed);
    }

    @Test
    void getIndexedProperties_sortingVerificationWithUnorderedInput() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[1]", "v1"), config("my.prop[0]", "v0"), config("my.prop[10]", "v10")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertEquals(List.of("my.prop[0]", "my.prop[1]", "my.prop[10]"), indexed);
    }

    @Test
    void getIndexedProperties_nonIndexedMissingOpeningBracket() {
        SmallRyeConfig config = // character after prefix is not '['
        new SmallRyeConfigBuilder().// character after prefix is not '['
        withSources(// exact match without extra characters
        config("my.propX[0]", "ignore"), config("my.prop", "ignore")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertTrue(indexed.isEmpty(), "No indexed properties should be returned");
    }

    @Test
    void getIndexedProperties_nonIndexedMalformedIndex() {
        SmallRyeConfig config = // non‑numeric
        new SmallRyeConfigBuilder().// non‑numeric
        withSources(// missing ']'
        config("my.prop[abc]", "ignore"), // ends with dot
        config("my.prop[0", "ignore"), config("my.prop[0].", "ignore")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertTrue(indexed.isEmpty(), "Malformed indexed properties must be ignored");
    }

    /* --------------------------------------------------------------
     *  Additional valid patterns
     * -------------------------------------------------------------- */
    @Test
    void getIndexedProperties_withSuffixAfterBracket() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0].sub", "v0"), config("my.prop[1].sub", "v1")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertEquals(List.of("my.prop[0].sub", "my.prop[1].sub"), indexed);
    }

    @Test
    void getIndexedProperties_multipleIndexedBrackets() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0][1]", "v0"), config("my.prop[10][2]", "v1")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertEquals(List.of("my.prop[0][1]", "my.prop[10][2]"), indexed);
    }

    @Test
    void getIndexedProperties_negativeIndexExcluded() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[-1]", "ignore")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertTrue(indexed.isEmpty(), "Negative indexes are not numeric according to StringUtil.isNumeric");
    }

    @Test
    void getIndexedProperties_largeNumericIndexInclusion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[2147483647]", "max")).build();
        List<String> indexed = config.getIndexedProperties("my.prop");
        assertEquals(List.of("my.prop[2147483647]"), indexed);
    }

    @Test
    void getIndexedProperties_emptyPrefixHandling() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("[0]", "v0"), config("[1]", "v1"), config("notIndexed", "ignore")).build();
        List<String> indexed = config.getIndexedProperties("");
        assertEquals(List.of("[0]", "[1]"), indexed);
    }

    @Test
    void getIndexedProperties_emptyConfiguration() {
        // no sources
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        List<String> indexed = config.getIndexedProperties("any.prefix");
        assertTrue(indexed.isEmpty(), "Empty configuration must yield an empty list");
    }

    @Test
    void getIndexedProperties_prefixLongerThanAnyProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("short[0]", "v")).build();
        List<String> indexed = config.getIndexedProperties("very.long.prefix.that.does.not.exist");
        assertTrue(indexed.isEmpty(), "No property can start with a longer prefix");
    }

    @Test
    void getIndexedProperties_duplicateIndexedPropertiesPreservedAndSorted() {
        // Build a config that returns duplicate names via a mocked getPropertyNames()
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("my.prop[1]", "v1"), config("my.prop[2]", "v2")).build();
        SmallRyeConfig spy = Mockito.spy(real);
        // Simulate duplicates: ["my.prop[1]", "my.prop[1]", "my.prop[2]"]
        List<String> duplicated = new ArrayList<>();
        duplicated.add("my.prop[1]");
        duplicated.add("my.prop[1]");
        duplicated.add("my.prop[2]");
        Mockito.doReturn(duplicated).when(spy).getPropertyNames();
        List<String> indexed = spy.getIndexedProperties("my.prop");
        assertEquals(List.of("my.prop[1]", "my.prop[1]", "my.prop[2]"), indexed);
    }

    /* --------------------------------------------------------------
     *  Exceptional situations
     * -------------------------------------------------------------- */
    @Test
    void getIndexedProperties_nullPrefix_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getIndexedProperties(null));
    }

    @Test
    void getIndexedProperties_nullPropertyNamesCollection_throwsNPE() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doReturn(null).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getIndexedProperties("any.prefix"));
    }

    @Test
    void getIndexedProperties_nullElementInsidePropertyNames_throwsNPE() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = Mockito.spy(real);
        List<String> withNull = new ArrayList<>();
        withNull.add(null);
        Mockito.doReturn(withNull).when(spy).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spy.getIndexedProperties("my.prop"));
    }
}
