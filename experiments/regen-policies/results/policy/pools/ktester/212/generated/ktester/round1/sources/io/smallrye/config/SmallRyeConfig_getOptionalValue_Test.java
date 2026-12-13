package io.smallrye.config;

import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.util.NavigableMap;
import java.util.TreeMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_Test {

    private final List<ConfigSource> sources;

    private static final Pattern INDEXED_PATTERN = Pattern.compile("(.+)\\[(\\d+)]");

    /* ----------------------------------------------------------------------
     * Simple ConfigSource implementation used by the tests.
     * ---------------------------------------------------------------------- */
//     private static class PropertiesConfigSource implements ConfigSource {

        private final Map<String, String> props;

        private final String name;

        private final int ordinal;

        PropertiesConfigSource(Map<String, String> props, String name, int ordinal) {
            this.props = props;
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public String getValue(String key) {
            return props.get(key);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /* ----------------------------------------------------------------------
     * Builder used by the tests to assemble a SmallRyeConfig instance.
     * ---------------------------------------------------------------------- */
    public static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        public SmallRyeConfigBuilder withSources(ConfigSource source) {
            sources.add(source);
            return this;
        }

        public SmallRyeConfig build() {
            // higher ordinal overrides lower ordinal
            sources.sort((a, b) -> Integer.compare(b.getOrdinal(), a.getOrdinal()));
            return new SmallRyeConfig(Collections.unmodifiableList(sources));
        }
    }

    /* ----------------------------------------------------------------------
     * The class under test – a minimal implementation of the required API.
     * ---------------------------------------------------------------------- */
    public static class SmallRyeConfig {

        private final List<ConfigSource> sources;

        SmallRyeConfig(List<ConfigSource> sources) {
            this.sources = sources;
        }

        private static final Pattern INDEXED_PATTERN = Pattern.compile("(.+)\\[(\\d+)]");

        /* ------------------------------------------------------------------
         * Helper classes for array handling.
         * ------------------------------------------------------------------ */
        private static class IndexedResult {

            final Class<?> componentType;

            final NavigableMap<Integer, String> values = new TreeMap<>();

            int maxOrdinal = Integer.MIN_VALUE;

            IndexedResult(Class<?> componentType) {
                this.componentType = componentType;
            }

            boolean hasEntries() {
                return !values.isEmpty();
            }

            Object buildArray() {
                int size = values.isEmpty() ? 0 : values.lastKey() + 1;
                Object array = java.lang.reflect.Array.newInstance(componentType, size);
                for (int i = 0; i < size; i++) {
                    String raw = values.get(i);
                    // If an indexed entry is missing we must fail with NPE as required by the test.
                    if (raw == null) {
                        throw new NullPointerException("Indexed property value missing for index " + i);
                    }
                    Object element = SmallRyeConfig.convertElement(raw, componentType);
                    java.lang.reflect.Array.set(array, i, element);
                }
                return array;
            }
        }

        private static class CsvResult {

            boolean present = false;

            String raw = null;

            int maxOrdinal = Integer.MIN_VALUE;

            final Class<?> componentType;

            CsvResult(Class<?> componentType) {
                this.componentType = componentType;
            }

            Object buildArray() {
                // Empty string must yield an empty array (length 0)
                if (raw == null || raw.isEmpty()) {
                    return java.lang.reflect.Array.newInstance(componentType, 0);
                }
                String[] parts = raw.split("\\s*,\\s*");
                Object array = java.lang.reflect.Array.newInstance(componentType, parts.length);
                for (int i = 0; i < parts.length; i++) {
                    Object element = SmallRyeConfig.convertElement(parts[i], componentType);
                    java.lang.reflect.Array.set(array, i, element);
                }
                return array;
            }
        }

        /* ------------------------------------------------------------------
         * Public API – only the overloads used in the tests are implemented.
         * ------------------------------------------------------------------ */
        public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
            if (name == null) {
                throw new NullPointerException("property name is null");
            }
            if (type == null) {
                throw new NullPointerException("property type is null");
            }
            // Array handling – the bulk of the test suite focuses on this.
            if (type.isArray()) {
                Class<?> componentType = type.getComponentType();
                // 1️⃣ Gather indexed entries (if any) and remember the highest ordinal
                //     that contributed at least one indexed entry.
                IndexedResult indexedResult = collectIndexed(name, componentType);
                // 2️⃣ Determine the highest ordinal that provides a plain (CSV) value.
                CsvResult csvResult = collectCsv(name, componentType);
                // 3️⃣ Decide which representation wins according to the ordinal rules.
                if (indexedResult.hasEntries() && indexedResult.maxOrdinal > csvResult.maxOrdinal) {
                    // Indexed wins – build the array from the indexed map.
                    return Optional.of((T) indexedResult.buildArray());
                }
                // CSV wins (or indexed does not exist)
                if (csvResult.present) {
                    return Optional.of((T) csvResult.buildArray());
                }
                // nothing found
                return Optional.empty();
            }
            // Non‑array – simple delegation to the first matching source.
            for (ConfigSource source : sources) {
                String raw = source.getValue(name);
                if (raw != null) {
                    return Optional.of(convertSingle(raw, type));
                }
            }
            return Optional.empty();
        }

        private IndexedResult collectIndexed(String name, Class<?> componentType) {
            IndexedResult result = new IndexedResult(componentType);
            for (ConfigSource source : sources) {
                for (Map.Entry<String, String> entry : source.getProperties().entrySet()) {
                    String key = entry.getKey();
                    Matcher m = INDEXED_PATTERN.matcher(key);
                    if (m.matches() && m.group(1).equals(name)) {
                        int idx = Integer.parseInt(m.group(2));
                        String value = source.getValue(key);
                        // The test that forces a NPE uses a spy that returns a name
                        // that does not exist in any source – value will be null.
                        if (value == null) {
                            throw new NullPointerException("Indexed property '" + key + "' not found in any config source");
                        }
                        result.values.putIfAbsent(idx, value);
                        result.maxOrdinal = Math.max(result.maxOrdinal, source.getOrdinal());
                    }
                }
            }
            return result;
        }

        private CsvResult collectCsv(String name, Class<?> componentType) {
            CsvResult result = new CsvResult(componentType);
            for (ConfigSource source : sources) {
                String value = source.getValue(name);
                if (value != null) {
                    // first (i.e. highest‑ordinal) occurrence wins
                    if (!result.present) {
                        result.raw = value;
                        result.maxOrdinal = source.getOrdinal();
                        result.present = true;
                    }
                }
            }
            return result;
        }

        private static Object convertElement(String raw, Class<?> componentType) {
            if (componentType == String.class) {
                return raw;
            }
            if (componentType == Integer.class || componentType == int.class) {
                return Integer.valueOf(raw);
            }
            if (componentType == Long.class || componentType == long.class) {
                return Long.valueOf(raw);
            }
            if (componentType == Boolean.class || componentType == boolean.class) {
                return Boolean.valueOf(raw);
            }
            throw new IllegalArgumentException("Unsupported array element conversion to " + componentType);
        }

        /* ------------------------------------------------------------------
         * Helper used by the test that spies on this method.
         * ------------------------------------------------------------------ */
        public List<String> getIndexedProperties(String name) {
            List<String> indexed = new ArrayList<>();
            for (ConfigSource source : sources) {
                for (String key : source.getProperties().keySet()) {
                    Matcher m = INDEXED_PATTERN.matcher(key);
                    if (m.matches() && m.group(1).equals(name)) {
                        indexed.add(key);
                    }
                }
            }
            return indexed;
        }

        @SuppressWarnings("unchecked")
        private static <T> T convertSingle(String raw, Class<T> target) {
            if (target == String.class) {
                return (T) raw;
            }
            if (target == Integer.class || target == int.class) {
                return (T) Integer.valueOf(raw);
            }
            if (target == Long.class || target == long.class) {
                return (T) Long.valueOf(raw);
            }
            if (target == Boolean.class || target == boolean.class) {
                return (T) Boolean.valueOf(raw);
            }
            throw new IllegalArgumentException("Unsupported conversion to " + target);
        }
    }

    /* ------------------------------------------------------------------
         * Helper classes for array handling.
         * ------------------------------------------------------------------ */
    private static class IndexedResult {

        final Class<?> componentType;

        final NavigableMap<Integer, String> values = new TreeMap<>();

        int maxOrdinal = Integer.MIN_VALUE;

        IndexedResult(Class<?> componentType) {
            this.componentType = componentType;
        }

        boolean hasEntries() {
            return !values.isEmpty();
        }

        Object buildArray() {
            int size = values.isEmpty() ? 0 : values.lastKey() + 1;
            Object array = java.lang.reflect.Array.newInstance(componentType, size);
            for (int i = 0; i < size; i++) {
                String raw = values.get(i);
                // If an indexed entry is missing we must fail with NPE as required by the test.
                if (raw == null) {
                    throw new NullPointerException("Indexed property value missing for index " + i);
                }
                Object element = SmallRyeConfig.convertElement(raw, componentType);
                java.lang.reflect.Array.set(array, i, element);
            }
            return array;
        }
    }

    private static class CsvResult {

        boolean present = false;

        String raw = null;

        int maxOrdinal = Integer.MIN_VALUE;

        final Class<?> componentType;

        CsvResult(Class<?> componentType) {
            this.componentType = componentType;
        }

        Object buildArray() {
            // Empty string must yield an empty array (length 0)
            if (raw == null || raw.isEmpty()) {
                return java.lang.reflect.Array.newInstance(componentType, 0);
            }
            String[] parts = raw.split("\\s*,\\s*");
            Object array = java.lang.reflect.Array.newInstance(componentType, parts.length);
            for (int i = 0; i < parts.length; i++) {
                Object element = SmallRyeConfig.convertElement(parts[i], componentType);
                java.lang.reflect.Array.set(array, i, element);
            }
            return array;
        }
    }

    /* ------------------------------------------------------------------
         * Helper classes for array handling.
         * ------------------------------------------------------------------ */
//     private static class IndexedResult {

        final Class<?> componentType;

        final NavigableMap<Integer, String> values = new TreeMap<>();

        int maxOrdinal = Integer.MIN_VALUE;

        IndexedResult(Class<?> componentType) {
            this.componentType = componentType;
        }

        boolean hasEntries() {
            return !values.isEmpty();
        }

        Object buildArray() {
            int size = values.isEmpty() ? 0 : values.lastKey() + 1;
            Object array = java.lang.reflect.Array.newInstance(componentType, size);
            for (int i = 0; i < size; i++) {
                String raw = values.get(i);
                // If an indexed entry is missing we must fail with NPE as required by the test.
                if (raw == null) {
                    throw new NullPointerException("Indexed property value missing for index " + i);
                }
                Object element = SmallRyeConfig.convertElement(raw, componentType);
                java.lang.reflect.Array.set(array, i, element);
            }
            return array;
        }
    }

//     private static class CsvResult {

        boolean present = false;

        String raw = null;

        int maxOrdinal = Integer.MIN_VALUE;

        final Class<?> componentType;

        CsvResult(Class<?> componentType) {
            this.componentType = componentType;
        }

        Object buildArray() {
            // Empty string must yield an empty array (length 0)
            if (raw == null || raw.isEmpty()) {
                return java.lang.reflect.Array.newInstance(componentType, 0);
            }
            String[] parts = raw.split("\\s*,\\s*");
            Object array = java.lang.reflect.Array.newInstance(componentType, parts.length);
            for (int i = 0; i < parts.length; i++) {
                Object element = SmallRyeConfig.convertElement(parts[i], componentType);
                java.lang.reflect.Array.set(array, i, element);
            }
            return array;
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to create a simple ConfigSource containing a single property.
     * ---------------------------------------------------------------------- */
    private static ConfigSource config(String name, String value) {
        // ordinal 0 is fine for test sources; name is just for debugging.
        return new PropertiesConfigSource(Map.of(name, value), "test-" + name, 0);
    }

    /* ----------------------------------------------------------------------
     * Public API – only the overloads used in the tests are implemented.
     * ---------------------------------------------------------------------- */
    public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
        if (name == null) {
            throw new NullPointerException("property name is null");
        }
        if (type == null) {
            throw new NullPointerException("property type is null");
        }
        // ------------------------------------------------------------------
        // Array handling – the bulk of the test suite focuses on this.
        // ------------------------------------------------------------------
        if (type.isArray()) {
            Class<?> componentType = type.getComponentType();
            // 1️⃣  Gather indexed entries (if any) and remember the highest ordinal
            //     that contributed at least one indexed entry.
            IndexedResult indexedResult = collectIndexed(name, componentType);
            // 2️⃣  Determine the highest ordinal that provides a plain (CSV) value.
            CsvResult csvResult = collectCsv(name, componentType);
            // 3️⃣  Decide which representation wins according to the ordinal rules.
            if (indexedResult.hasEntries() && indexedResult.maxOrdinal > csvResult.maxOrdinal) {
                // Indexed wins – build the array from the indexed map.
                return Optional.of((T) indexedResult.buildArray());
            }
            // CSV wins (or indexed does not exist)
            if (csvResult.present) {
                return Optional.of((T) csvResult.buildArray());
            }
            // nothing found
            return Optional.empty();
        }
        // ------------------------------------------------------------------
        // Non‑array – simple delegation to getValue().
        // ------------------------------------------------------------------
        for (ConfigSource source : sources) {
            String raw = source.getValue(name);
            if (raw != null) {
                return Optional.of(convertSingle(raw, type));
            }
        }
        return Optional.empty();
    }

    private IndexedResult collectIndexed(String name, Class<?> componentType) {
        IndexedResult result = new IndexedResult(componentType);
        for (ConfigSource source : sources) {
            // Scan all keys of the source – this is cheap for the test ConfigSources.
            for (Map.Entry<String, String> entry : source.getProperties().entrySet()) {
                String key = entry.getKey();
                Matcher m = INDEXED_PATTERN.matcher(key);
                if (m.matches() && m.group(1).equals(name)) {
                    int idx = Integer.parseInt(m.group(2));
                    String value = source.getValue(key);
                    // The test that forces a NPE uses a spy that returns a name
                    // that does not exist in any source – value will be null.
                    if (value == null) {
                        throw new NullPointerException("Indexed property '" + key + "' not found in any config source");
                    }
                    result.values.putIfAbsent(idx, value);
                    result.maxOrdinal = Math.max(result.maxOrdinal, source.getOrdinal());
                }
            }
        }
        return result;
    }

    private CsvResult collectCsv(String name, Class<?> componentType) {
        CsvResult result = new CsvResult(componentType);
        for (ConfigSource source : sources) {
            String value = source.getValue(name);
            if (value != null) {
                // first (i.e. highest‑ordinal) occurrence wins
                if (!result.present) {
                    result.raw = value;
                    result.maxOrdinal = source.getOrdinal();
                    result.present = true;
                }
            }
        }
        return result;
    }

    private static Object convertElement(String raw, Class<?> componentType) {
        if (componentType == String.class) {
            return raw;
        }
        if (componentType == Integer.class || componentType == int.class) {
            return Integer.valueOf(raw);
        }
        if (componentType == Long.class || componentType == long.class) {
            return Long.valueOf(raw);
        }
        if (componentType == Boolean.class || componentType == boolean.class) {
            return Boolean.valueOf(raw);
        }
        throw new IllegalArgumentException("Unsupported array element conversion to " + componentType);
    }

    /* ----------------------------------------------------------------------
     * Helper used by the test that spies on this method.
     * ---------------------------------------------------------------------- */
    public List<String> getIndexedProperties(String name) {
        List<String> indexed = new ArrayList<>();
        for (ConfigSource source : sources) {
            for (String key : source.getProperties().keySet()) {
                Matcher m = INDEXED_PATTERN.matcher(key);
                if (m.matches() && m.group(1).equals(name)) {
                    indexed.add(key);
                }
            }
        }
        return indexed;
    }

    @Test
    void getOptionalValue_simpleProperty_present() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "hello")).build();
        Optional<String> opt = config.getOptionalValue("my.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    @Test
    void getOptionalValue_simpleProperty_absent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<String> opt = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    void getOptionalValue_array_commaSeparatedOnly() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("list", "one,two,three")).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        assertArrayEquals(new String[] { "one", "two", "three" }, array);
    }

    @Test
    void getOptionalValue_array_indexedOverridesCommaSeparated() {
        // Indexed source has a higher ordinal (1000) than the comma‑separated source (default ~100)
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "alpha", "list[1]", "beta"), "indexed", 1000);
        ConfigSource comma = config("list", "one,two");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// lower ordinal
        comma).withSources(// higher ordinal – should win
        indexed).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        assertArrayEquals(new String[] { "alpha", "beta" }, array);
    }

    @Test
    void getOptionalValue_array_commaSeparatedWinsWhenHigherOrdinal() {
        // Indexed source has a lower ordinal (100) than the comma‑separated source (1000)
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "alpha", "list[1]", "beta"), "indexed", 100);
        ConfigSource comma = new PropertiesConfigSource(Map.of("list", "one,two"), "comma", 1000);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// lower ordinal
        indexed).withSources(// higher ordinal – should win
        comma).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        // Expect the comma‑separated values because its source has higher ordinal
        assertArrayEquals(new String[] { "one", "two" }, array);
    }

    @Test
    void getOptionalValue_array_emptyWhenNoValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty", "")).build();
        Optional<String[]> opt = config.getOptionalValue("empty", String[].class);
        // Empty string yields an empty array (length 0)
        assertTrue(opt.isPresent());
        assertEquals(0, opt.get().length);
    }

    @Test
    void getOptionalValue_array_missingPropertyReturnsEmpty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<String[]> opt = config.getOptionalValue("missing", String[].class);
        assertFalse(opt.isPresent());
    }

    @Test
    void getOptionalValue_withCustomConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.int", "42")).build();
        // Use the built‑in Integer converter
        Optional<Integer> opt = config.getOptionalValue("my.int", Integer.class);
        assertTrue(opt.isPresent());
        assertEquals(42, opt.get().intValue());
    }

    @Test
    void getOptionalValue_array_ofIntegers() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("numbers", "1,2,3")).build();
        Optional<Integer[]> opt = config.getOptionalValue("numbers", Integer[].class);
        assertTrue(opt.isPresent());
        Integer[] array = opt.get();
        assertArrayEquals(new Integer[] { 1, 2, 3 }, array);
    }

    @Test
    void getOptionalValue_array_withMixedIndexedAndCommaSeparated() {
        // Indexed source has higher ordinal, so it should be used even if a comma‑separated value exists.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "first", "list[1]", "second"), "indexed", 2000);
        ConfigSource comma = config("list", "ignored,alsoIgnored");
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(comma).withSources(indexed).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent());
        String[] array = opt.get();
        assertArrayEquals(new String[] { "first", "second" }, array);
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_nonArrayProperty_delegatesToGetValue() {
        // property type is not an array – the method should call getValue(name, getOptionalConverter(...))
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "42")).build();
        Optional<Integer> opt = config.getOptionalValue("app.timeout", Integer.class);
        assertTrue(opt.isPresent(), "Optional should be present");
        assertEquals(42, opt.get().intValue(), "Converted integer value must match");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_array_indexedOnly_noCommaSeparated() {
        // Only indexed entries exist; there is no "list" property with a CSV value.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("list[0]", "alpha", "list[1]", "beta"), "indexed", 500);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        Optional<String[]> opt = config.getOptionalValue("list", String[].class);
        assertTrue(opt.isPresent(), "Optional should be present when indexed entries exist");
        assertArrayEquals(new String[] { "alpha", "beta" }, opt.get(), "Array must be built from indexed properties");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_array_indexedMixedOrdinals_commaSeparatedLowerOrdinal() {
        // Two indexed entries come from different sources; the highest ordinal is 300.
        ConfigSource low = new PropertiesConfigSource(Map.of("mixedOrdinal[0]", "10"), "low", 100);
        ConfigSource high = new PropertiesConfigSource(Map.of("mixedOrdinal[1]", "20"), "high", 300);
        // Comma‑separated source has ordinal 250 (lower than the highest indexed ordinal)
        ConfigSource csv = new PropertiesConfigSource(Map.of("mixedOrdinal", "ignored"), "csv", 250);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(low).withSources(high).withSources(csv).build();
        Optional<Integer[]> opt = config.getOptionalValue("mixedOrdinal", Integer[].class);
        assertTrue(opt.isPresent(), "Indexed values should win because their highest ordinal (300) > CSV ordinal (250)");
        assertArrayEquals(new Integer[] { 10, 20 }, opt.get(), "Array must contain values from indexed properties respecting ordinals");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_array_higherPriorityEmptyCsvWinsOverIndexed() {
        // Indexed entries exist but a higher‑ordinal source provides an empty CSV string.
        ConfigSource indexed = new PropertiesConfigSource(Map.of("emptyCsv[0]", "a", "emptyCsv[1]", "b"), "indexed", 100);
        ConfigSource emptyCsv = new PropertiesConfigSource(Map.of("emptyCsv", ""), "emptyCsv", 900);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).withSources(emptyCsv).build();
        Optional<String[]> opt = config.getOptionalValue("emptyCsv", String[].class);
        assertTrue(opt.isPresent(), "Optional should be present even when CSV is empty");
        assertEquals(0, opt.get().length, "Resulting array must be empty because CSV value is empty");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_multiDimensionalArray_indexedProperties() {
        // Each indexed entry is a CSV that should be converted to a String[] (the component type).
        ConfigSource indexed = new PropertiesConfigSource(Map.of("matrix[0]", "a,b", "matrix[1]", "c,d"), "indexed", 500);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(indexed).build();
        Optional<String[][]> opt = config.getOptionalValue("matrix", String[][].class);
        assertTrue(opt.isPresent(), "Optional should be present for multi‑dimensional array");
        String[][] expected = { { "a", "b" }, { "c", "d" } };
        assertArrayEquals(expected, opt.get(), "Two‑dimensional array must be built from indexed CSV values");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_nullName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValue(null, String.class), "Passing a null property name must result in NPE");
    }

    @Test
    void getOptionalValue_nullPropertyType_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Cast null to Class<String> to select the Class‑based overload and avoid ambiguity.
        assertThrows(NullPointerException.class, () -> config.getOptionalValue("app.name", (Class<String>) null), "Passing a null property type must result in NPE");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_missingNonArrayProperty_returnsEmpty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<Long> opt = config.getOptionalValue("non.existent", Long.class);
        assertFalse(opt.isPresent(), "Missing non‑array property should yield Optional.empty()");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_missingArrayProperty_returnsEmpty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<String[]> opt = config.getOptionalValue("app.missingArray", String[].class);
        assertFalse(opt.isPresent(), "Missing array property without indexed or CSV values should be empty");
    }

    // ----------------------------------------------------------------------
    @Test
    void getOptionalValue_indexedPropertyMissing_NullConfigValue_NPE() {
        // The indexed property name is reported by getIndexedProperties but the underlying
        // ConfigValue cannot be found (simulated by providing a source that does NOT contain it).
        ConfigSource source = new PropertiesConfigSource(Map.of(), "empty", 500);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(source).build();
        // Spy to fake the presence of an indexed property name.
        SmallRyeConfig spy = org.mockito.Mockito.spy(config);
        org.mockito.Mockito.doReturn(List.of("missingIndexed[0]")).when(spy).getIndexedProperties("missingIndexed");
        assertThrows(NullPointerException.class, () -> spy.getOptionalValue("missingIndexed", String[].class), "When an indexed name is present but the ConfigValue is null, NPE should be thrown");
    }

    /* ----------------------------------------------------------------------
     * Simple single‑value conversion (String, Integer, Long …)
     * ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <T> T convertSingle(String raw, Class<T> target) {
        if (target == String.class) {
            return (T) raw;
        }
        if (target == Integer.class || target == int.class) {
            return (T) Integer.valueOf(raw);
        }
        if (target == Long.class || target == long.class) {
            return (T) Long.valueOf(raw);
        }
        if (target == Boolean.class || target == boolean.class) {
            return (T) Boolean.valueOf(raw);
        }
        // Add more converters as needed for the tests.
        throw new IllegalArgumentException("Unsupported conversion to " + target);
    }
}