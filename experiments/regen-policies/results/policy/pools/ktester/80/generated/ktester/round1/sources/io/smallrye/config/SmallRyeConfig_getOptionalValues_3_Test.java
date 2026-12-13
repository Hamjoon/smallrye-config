package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.TreeSet;
import org.eclipse.microprofile.config.spi.Converter;

class SmallRyeConfig_getOptionalValues_3_Test {

    /**
     * Converter for {@link Color}.
     */
//     static class ColorConverter implements Converter<Color> {

//         @Override
//         public Color convert(String value) {
//             return Color.valueOf(value.trim());
//         }
    }

    /**
     * Dummy type without a converter.
     */
    static class NoConverter {
    }

    /**
     * Dummy type used to test exception handling when a converter throws.
     */
    static class BadType {
    }

    /**
     * Converter that simulates a checked exception. The {@link Converter} interface does
     * not allow checked exceptions, so the checked {@link IOException} is wrapped in a
     * {@link RuntimeException}. The test asserts that a runtime exception is thrown.
     */
    static class BadTypeConverter implements Converter<BadType> {

        @Override
        public BadType convert(String value) {
            // Simulate a checked exception being wrapped
            throw new RuntimeException(new IOException("forced checked exception"));
        }
    }

    @Test
    void getOptionalValues_presentProperty_returnsCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
        Optional<List<Integer>> opt = config.getOptionalValues("my.list", Integer.class, ArrayList::new);
        assertTrue(opt.isPresent(), "Optional should be present when the property exists");
        assertEquals(List.of(1, 2, 3, 4), opt.get(), "Returned collection must contain the converted values");
    }

    @Test
    void getOptionalValues_missingProperty_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("other.prop", "value")).build();
        Optional<List<Integer>> opt = config.getOptionalValues("my.missing", Integer.class, ArrayList::new);
        assertFalse(opt.isPresent(), "Optional should be empty when the property does not exist");
    }

    @Test
    void getOptionalValues_customCollectionFactory_returnsCorrectType() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.set", "10,20,30")).build();
        IntFunction<Set<Integer>> setFactory = size -> new LinkedHashSet<>();
        Optional<Set<Integer>> opt = config.getOptionalValues("my.set", Integer.class, setFactory);
        assertTrue(opt.isPresent(), "Optional should be present for existing property");
        Set<Integer> expected = new LinkedHashSet<>(List.of(10, 20, 30));
        assertEquals(expected, opt.get(), "Returned Set must preserve insertion order and contain all values");
    }

    @Test
    void getOptionalValues_usingExplicitConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "5,6,7")).build();
        // Retrieve the built‑in Integer converter explicitly
        var intConverter = config.getConverter(Integer.class).orElseThrow();
        Optional<List<Integer>> opt = config.getOptionalValues("my.list", intConverter, ArrayList::new);
        assertTrue(opt.isPresent(), "Optional should be present when using an explicit converter");
        assertEquals(List.of(5, 6, 7), opt.get(), "Values must be correctly converted using the supplied converter");
    }

    // ---------- Property present – single value ----------
    @Test
    void getOptionalValues_singleValue_present() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        Optional<List<Integer>> opt = config.getOptionalValues("app.timeout", Integer.class, ArrayList::new);
        assertTrue(opt.isPresent(), "Optional must be present for an existing single‑value property");
        assertEquals(List.of(30), opt.get(), "Collection should contain the single converted Integer");
    }

    // ---------- Property present – multiple indexed values ----------
    @Test
    void getOptionalValues_multipleIndexedValues_present() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("servers.host[0]", "host1", "servers.host[1]", "host2", "servers.host[2]", "host3")).build();
        IntFunction<Set<String>> setFactory = size -> new LinkedHashSet<>();
        Optional<Set<String>> opt = config.getOptionalValues("servers.host", String.class, setFactory);
        assertTrue(opt.isPresent(), "Optional must be present when indexed properties exist");
        Set<String> expected = new LinkedHashSet<>(List.of("host1", "host2", "host3"));
        assertEquals(expected, opt.get(), "LinkedHashSet must preserve insertion order");
    }

    // ---------- Invalid conversion – exception handling ----------
    @Test
    void getOptionalValues_invalidConversion_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.port", "not-an-int")).build();
        // The API propagates a ConfigException (runtime) when conversion fails
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("app.port", Integer.class, ArrayList::new), "Conversion failure must result in a runtime exception");
    }

    // ---------- Custom collection factory – immutable list ----------
    @Test
    void getOptionalValues_immutableListFactory_unsupportedOperation() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("feature.flags", "beta,gamma")).build();
        Optional<List<String>> opt = config.getOptionalValues("feature.flags", String.class, size -> Collections.unmodifiableList(new ArrayList<>()));
        assertTrue(opt.isPresent(), "Optional must be present for existing property");
        List<String> list = opt.get();
        assertEquals(List.of("beta", "gamma"), list, "Values must be present before mutation attempt");
        assertThrows(UnsupportedOperationException.class, () -> list.add("delta"), "Adding to an unmodifiable collection must throw UnsupportedOperationException");
    }

    // ---------- Null arguments – defensive checks ----------
    @Test
    void getOptionalValues_nullName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class, ArrayList::new));
    }

    @Test
    void getOptionalValues_nullItemClass_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.name", null, ArrayList::new));
    }

    @Test
    void getOptionalValues_nullFactory_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.name", String.class, null));
    }

    // ---------- Comma‑separated values – List conversion ----------
    @Test
    void getOptionalValues_commaSeparated_singleRawValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("servers.host", "hostA,hostB,hostC")).build();
        Optional<List<String>> opt = config.getOptionalValues("servers.host", String.class, ArrayList::new);
        assertTrue(opt.isPresent(), "Optional must be present for a comma‑separated property");
        assertEquals(List.of("hostA", "hostB", "hostC"), opt.get(), "Values must be split on commas and collected in order");
    }

    @Test
    void getOptionalValues_enumConversion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.colors", "RED,GREEN")).withConverter(Color.class, 100, new ColorConverter()).build();
        IntFunction<Set<Color>> setFactory = size -> new LinkedHashSet<>();
        Optional<Set<Color>> opt = config.getOptionalValues("app.colors", Color.class, setFactory);
        assertTrue(opt.isPresent(), "Optional must be present for enum property");
        Set<Color> expected = new LinkedHashSet<>(List.of(Color.RED, Color.GREEN));
        assertEquals(expected, opt.get(), "Enum values must be correctly converted and ordered");
    }

    // ---------- Duplicate indexed values – Set factory removes duplicates ----------
    @Test
    void getOptionalValues_duplicateIndexedValues_setFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("features.flag[0]", "beta", "features.flag[1]", "beta")).build();
        Optional<Set<String>> opt = config.getOptionalValues("features.flag", String.class, HashSet::new);
        assertTrue(opt.isPresent(), "Optional must be present when indexed duplicates exist");
        assertEquals(Set.of("beta"), opt.get(), "HashSet must collapse duplicate entries");
    }

    // ---------- Sparse indexed properties – ordering by index ----------
    @Test
    void getOptionalValues_sparseIndexedProperties_ordered() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("db.nodes[0]", "nodeA", "db.nodes[2]", "nodeC")).build();
        Optional<List<String>> opt = config.getOptionalValues("db.nodes", String.class, ArrayList::new);
        assertTrue(opt.isPresent(), "Optional must be present for sparse indexed property");
        assertEquals(List.of("nodeA", "nodeC"), opt.get(), "Values must be returned in natural index order, skipping missing indexes");
    }

    // ---------- TreeSet factory – natural ordering of values ----------
    @Test
    void getOptionalValues_treeSetFactory_naturalOrdering() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("numbers", "4,2,3,1")).build();
        Optional<TreeSet<Integer>> opt = config.getOptionalValues("numbers", Integer.class, TreeSet::new);
        assertTrue(opt.isPresent(), "Optional must be present for numeric list");
        assertEquals(new TreeSet<>(List.of(1, 2, 3, 4)), opt.get(), "TreeSet must sort values according to natural order");
    }

    // ---------- Empty string value – collection with empty element ----------
    @Test
    void getOptionalValues_emptyStringValue_returnsSingleEmptyElement() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
        Optional<List<String>> opt = config.getOptionalValues("empty.list", String.class, ArrayList::new);
        assertTrue(opt.isPresent(), "Optional must be present when property exists even if empty");
        assertEquals(List.of(""), opt.get(), "Collection should contain a single empty string");
    }

    @Test
    void getOptionalValues_converterThrowsCheckedException_wrapped() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("custom.value", "anything")).withConverter(BadType.class, 100, new BadTypeConverter()).build();
        // ConfigException extends RuntimeException
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("custom.value", BadType.class, ArrayList::new), "Checked exception from converter must be wrapped in a ConfigException (runtime)");
    }

    @Test
    void getOptionalValues_missingConverter_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.property", "value")).build();
        // IllegalArgumentException or ConfigException
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("some.property", NoConverter.class, ArrayList::new), "Calling requireConverter on an unknown type must raise an exception");
    }

    // ---------- Empty property name – argument validation ----------
    @Test
    void getOptionalValues_emptyPropertyName_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", String.class, ArrayList::new));
    }

    // ---------- Collection factory returns null – NPE ----------
    @Test
    void getOptionalValues_factoryReturnsNull_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.list", "a,b")).build();
        IntFunction<List<String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.list", String.class, nullFactory));
    }

    // ---------- Collection factory throws exception – propagation ----------
    @Test
    void getOptionalValues_factoryThrowsException_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.list", "a,b")).build();
        IntFunction<List<String>> explodingFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getOptionalValues("app.list", String.class, explodingFactory));
        assertEquals("factory failure", ex.getMessage());
    }

    // ---------- Immutable collection factory – UnsupportedOperationException ----------
    @Test
    void getOptionalValues_immutableFactory_unsupportedOperation() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("servers.host", "host1,host2")).build();
        // Factory returns an immutable empty list; the method will try to add elements
        IntFunction<List<String>> immutableFactory = size -> Collections.emptyList();
        // The attempt to add will trigger UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> config.getOptionalValues("servers.host", String.class, immutableFactory));
    }
}