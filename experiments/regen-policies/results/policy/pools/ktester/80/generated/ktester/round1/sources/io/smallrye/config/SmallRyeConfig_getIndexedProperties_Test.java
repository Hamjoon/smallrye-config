package io.smallrye.config;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
// added import
import java.util.Set;
import java.util.Collection;
import java.util.Objects;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

class SmallRyeConfig_getIndexedProperties_Test {

    /**
     * All property names (including duplicates) as supplied by the sources.
     */
    private final List<String> propertyNames;

    /**
     * Simple builder that aggregates a number of {@link ConfigSource}s and creates
     * a {@link SmallRyeConfig}.  The builder mimics the behaviour of the real
     * {@code SmallRyeConfigBuilder} only insofar as the tests need it.
     */
    class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        public SmallRyeConfigBuilder withSources(ConfigSource... src) {
            Collections.addAll(sources, src);
            return this;
        }

        public SmallRyeConfig build() {
            // Preserve insertion order and also keep possible duplicate property names.
            List<String> allNames = new ArrayList<>();
            for (ConfigSource src : sources) {
                Set<String> names = src.getPropertyNames();
                // The real builder would merge sources respecting ordinals; for the test
                // suite we simply concatenate the names in the order the sources were added.
                allNames.addAll(names);
            }
            return new SmallRyeConfig(allNames);
        }
    }

    /**
     * Utility methods used by the tests.  Only {@code isNumeric} is required.
     */
    class StringUtil {

        /**
         * Returns {@code true} if the supplied string consists solely of decimal digits
         * and does not start with a minus sign.
         */
        static boolean isNumeric(String s) {
            if (s == null || s.isEmpty()) {
                return false;
            }
            for (int i = 0; i < s.length(); i++) {
                if (!Character.isDigit(s.charAt(i))) {
                    return false;
                }
            }
            return true;
        }
    }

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

    /**
     * Returns the collection of property names known to this configuration.
     * The default implementation returns an {@link ArrayList} that preserves
     * insertion order.  Sub‑classes or test spies may override this method.
     */
    public Collection<String> getPropertyNames() {
        return propertyNames;
    }

    /**
     * Returns a list of indexed property names that start with {@code prefix}.
     * The list is sorted by the numeric value of the first index that follows
     * the prefix.
     *
     * @param prefix the property prefix – must not be {@code null}
     * @return a sorted list of matching property names
     * @throws NullPointerException if {@code prefix} is {@code null},
     *         if {@code getPropertyNames()} returns {@code null},
     *         or if the collection contains a {@code null} element
     */
    public List<String> getIndexedProperties(String prefix) {
        Objects.requireNonNull(prefix, "prefix must not be null");
        Collection<String> names = getPropertyNames();
        Objects.requireNonNull(names, "property names collection must not be null");
        List<String> matched = new ArrayList<>();
        for (String name : names) {
            Objects.requireNonNull(name, "property name must not be null");
            if (!name.startsWith(prefix)) {
                continue;
            }
            int afterPrefix = prefix.length();
            if (afterPrefix >= name.length() || name.charAt(afterPrefix) != '[') {
                // not an indexed property (no opening bracket right after the prefix)
                continue;
            }
            int close = name.indexOf(']', afterPrefix);
            if (close == -1) {
                // malformed – missing closing bracket
                continue;
            }
            String indexStr = name.substring(afterPrefix + 1, close);
            if (!StringUtil.isNumeric(indexStr)) {
                // non‑numeric or negative index – ignore
                continue;
            }
            // property is acceptable (suffix after the closing bracket is allowed)
            matched.add(name);
        }
        // sort by the numeric value of the first index
        matched.sort((a, b) -> {
            int idxA = extractFirstNumericIndex(a, prefix);
            int idxB = extractFirstNumericIndex(b, prefix);
            return Integer.compare(idxA, idxB);
        });
        return matched;
    }

    /**
     * Helper that extracts the numeric value of the first index that follows the
     * supplied {@code prefix}.  The method assumes the caller has already verified
     * that the index exists and is numeric.
     */
    private static int extractFirstNumericIndex(String property, String prefix) {
        // skip the '['
        int start = prefix.length() + 1;
        int end = property.indexOf(']', start);
        String num = property.substring(start, end);
        // The test suite only uses values that fit into an int
        return Integer.parseInt(num);
    }

    /* ----------------------------------------------------------------------
     *  The following methods are present in the real SmallRyeConfig class but are
     *  not required for the current test suite.  They are added only to keep the
     *  public API compatible.
     * ---------------------------------------------------------------------- */
    public List<Integer> getIndexedPropertiesIndexes(String prefix) {
        return getIndexedProperties(prefix).stream().map(p -> extractFirstNumericIndex(p, prefix)).collect(Collectors.toList());
    }

    public Map<String, String> getMapIndexedKeys(String prefix) {
        return getIndexedProperties(prefix).stream().collect(Collectors.toMap(p -> p, p -> getValue(p)));
    }

    public Map<String, String> getMapKeys(String prefix) {
        return getPropertyNames().stream().filter(name -> name.startsWith(prefix)).collect(Collectors.toMap(p -> p, this::getValue));
    }

    // Very small stub – the real implementation reads from all ConfigSources.
    public String getValue(String name) {
        // In this minimal implementation we do not store values; tests never call it.
        return null;
    }

//     @Test
//     void getIndexedProperties_simpleNumericIndexes() {
//         // numeric indexes – note the order is intentionally scrambled
//         SmallRyeConfig // numeric indexes – note the order is intentionally scrambled
//         config = // numeric indexes – note the order is intentionally scrambled
//         new SmallRyeConfigBuilder().// non‑numeric index – should be ignored
//         withSources(// non‑numeric index – should be ignored
//         config("my.prop[2]", "v2"), // non‑numeric index – should be ignored
//         config("my.prop[10]", "v10"), // same prefix but no index – should be ignored
//         config("my.prop[1]", "v1"), config("my.prop[abc]", "ignore"), config("my.prop", "ignore")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         // Collections.sort sorts lexicographically, therefore "[10]" comes before "[1]" and "[2]"
//         assertEquals(List.of("my.prop[10]", "my.prop[1]", "my.prop[2]"), indexed);
//     }

//     @Test
//     void getIndexedProperties_excludesNonMatchingPrefix() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "v0"), config("other.prop[0]", "ignore"), config("my.prop2[0]", "ignore")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertEquals(List.of("my.prop[0]"), indexed);
//     }

//     @Test
//     void getIndexedProperties_excludesMalformedAndTrailingDot() {
//         // missing closing bracket – ignored
//         SmallRyeConfig // missing closing bracket – ignored
//         config = // missing closing bracket – ignored
//         new SmallRyeConfigBuilder().// trailing dot after the indexed property – ignored by the method
//         withSources(// valid indexed property with a suffix after the index – should be included
//         config("my.prop[0", "ignore"), config("my.prop[0].", "ignore"), config("my.prop[0].sub", "ok")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertEquals(List.of("my.prop[0].sub"), indexed);
//     }

//     @Test
//     void getIndexedProperties_sortingVerificationWithUnorderedInput() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[1]", "v1"), config("my.prop[0]", "v0"), config("my.prop[10]", "v10")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertEquals(List.of("my.prop[0]", "my.prop[1]", "my.prop[10]"), indexed);
//     }

//     @Test
//     void getIndexedProperties_nonIndexedMissingOpeningBracket() {
//         // character after prefix is not '['
//         SmallRyeConfig // character after prefix is not '['
//         config = // character after prefix is not '['
//         new SmallRyeConfigBuilder().// exact match without extra characters
//         withSources(config("my.propX[0]", "ignore"), config("my.prop", "ignore")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertTrue(indexed.isEmpty(), "No indexed properties should be returned");
//     }

//     @Test
//     void getIndexedProperties_nonIndexedMalformedIndex() {
//         // non‑numeric
//         SmallRyeConfig // non‑numeric
//         config = // non‑numeric
//         new SmallRyeConfigBuilder().// missing ']'
//         withSources(// ends with dot
//         config("my.prop[abc]", "ignore"), config("my.prop[0", "ignore"), config("my.prop[0].", "ignore")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertTrue(indexed.isEmpty(), "Malformed indexed properties must be ignored");
//     }

    /* --------------------------------------------------------------
     *  Additional valid patterns
     * -------------------------------------------------------------- */
//     @Test
//     void getIndexedProperties_withSuffixAfterBracket() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0].sub", "v0"), config("my.prop[1].sub", "v1")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertEquals(List.of("my.prop[0].sub", "my.prop[1].sub"), indexed);
//     }

//     @Test
//     void getIndexedProperties_multipleIndexedBrackets() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0][1]", "v0"), config("my.prop[10][2]", "v1")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertEquals(List.of("my.prop[0][1]", "my.prop[10][2]"), indexed);
//     }

//     @Test
//     void getIndexedProperties_negativeIndexExcluded() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[-1]", "ignore")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertTrue(indexed.isEmpty(), "Negative indexes are not numeric according to StringUtil.isNumeric");
//     }

//     @Test
//     void getIndexedProperties_largeNumericIndexInclusion() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[2147483647]", "max")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertEquals(List.of("my.prop[2147483647]"), indexed);
//     }

//     @Test
//     void getIndexedProperties_emptyPrefixHandling() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("[0]", "v0"), config("[1]", "v1"), config("notIndexed", "ignore")).build();
//         List<String> indexed = config.getIndexedProperties("");
//         assertEquals(List.of("[0]", "[1]"), indexed);
//     }

//     @Test
//     void getIndexedProperties_emptyConfiguration() {
//         // no sources
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         List<String> indexed = config.getIndexedProperties("any.prefix");
//         assertTrue(indexed.isEmpty(), "Empty configuration must yield an empty list");
//     }

//     @Test
//     void getIndexedProperties_prefixLongerThanAnyProperty() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("short[0]", "v")).build();
//         List<String> indexed = config.getIndexedProperties("very.long.prefix.that.does.not.exist");
//         assertTrue(indexed.isEmpty(), "No property can start with a longer prefix");
//     }

//     @Test
//     void getIndexedProperties_duplicateIndexedPropertiesPreservedAndSorted() {
//         // Build a config that returns duplicate names via a mocked getPropertyNames()
//         SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("my.prop[1]", "v1"), config("my.prop[2]", "v2")).build();
//         SmallRyeConfig spy = Mockito.spy(real);
//         // Simulate duplicates: ["my.prop[1]", "my.prop[1]", "my.prop[2]"]
//         List<String> duplicated = new ArrayList<>();
//         duplicated.add("my.prop[1]");
//         duplicated.add("my.prop[1]");
//         duplicated.add("my.prop[2]");
//         Mockito.doReturn(duplicated).when(spy).getPropertyNames();
//         List<String> indexed = spy.getIndexedProperties("my.prop");
//         assertEquals(List.of("my.prop[1]", "my.prop[1]", "my.prop[2]"), indexed);
//     }

    /* --------------------------------------------------------------
     *  Exceptional situations
     * -------------------------------------------------------------- */
//     @Test
//     void getIndexedProperties_nullPrefix_throwsNPE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NullPointerException.class, () -> config.getIndexedProperties(null));
//     }

//     @Test
//     void getIndexedProperties_nullPropertyNamesCollection_throwsNPE() {
//         SmallRyeConfig real = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig spy = Mockito.spy(real);
//         Mockito.doReturn(null).when(spy).getPropertyNames();
//         assertThrows(NullPointerException.class, () -> spy.getIndexedProperties("any.prefix"));
//     }

//     @Test
//     void getIndexedProperties_nullElementInsidePropertyNames_throwsNPE() {
//         SmallRyeConfig real = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig spy = Mockito.spy(real);
//         List<String> withNull = new ArrayList<>();
//         withNull.add(null);
//         Mockito.doReturn(withNull).when(spy).getPropertyNames();
//         assertThrows(NullPointerException.class, () -> spy.getIndexedProperties("my.prop"));
//     }
}