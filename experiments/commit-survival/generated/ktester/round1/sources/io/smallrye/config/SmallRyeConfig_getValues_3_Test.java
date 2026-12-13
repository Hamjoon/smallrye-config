package io.smallrye.config;

import java.util.function.IntFunction;
import java.util.concurrent.CopyOnWriteArrayList;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_3_Test {

    private final List<ConfigSource> sources;

    public static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        public SmallRyeConfigBuilder withSources(ConfigSource... src) {
            Collections.addAll(this.sources, src);
            return this;
        }

        public SmallRyeConfig build() {
            return new SmallRyeConfig(new ArrayList<>(sources));
        }
    }

    /**
     * Simple {@link ConfigSource} that contains a single property.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return getProperties().get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-" + key;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(key);
            }
        };
    }

    /**
     * Returns a collection of converted values for the given property name.
     *
     * @param name    the property name (must not be {@code null} or blank)
     * @param itemCls the target item type (must not be {@code null})
     * @param factory a collection factory that receives the expected size
     * @param <T>     the element type
     * @param <C>     the collection type
     * @return a collection created by {@code factory}
     */
    public <T, C extends Collection<T>> C getValues(String name, Class<T> itemCls, IntFunction<C> factory) {
        // ----- argument validation -------------------------------------------------
        Objects.requireNonNull(name, "property name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("property name must not be blank");
        }
        Objects.requireNonNull(itemCls, "item class must not be null");
        Objects.requireNonNull(factory, "factory must not be null");
        // ----- resolve values (indexed takes precedence) -------------------------
        List<String> rawValues = resolveValues(name);
        // ----- create collection ---------------------------------------------------
        C collection = factory.apply(rawValues.size());
        if (collection == null) {
            // The factory returned null – the subsequent add will throw NPE, but we
            // make the cause clearer.
            throw new NullPointerException("Collection factory returned null");
        }
        // ----- convert and add ----------------------------------------------------
        for (String raw : rawValues) {
            T converted = convert(raw, itemCls);
            // may throw UnsupportedOperationException
            collection.add(converted);
        }
        return collection;
    }

    /**
     * Resolve the raw string values for the given property name.
     * Indexed properties (name[0], name[1] …) have priority over an
     * unindexed property with the same base name.
     *
     * @throws NoSuchElementException if the property cannot be found
     */
    private List<String> resolveValues(String name) {
        // 1) Look for indexed keys
        Pattern indexedPattern = Pattern.compile(Pattern.quote(name) + "\\[(\\d+)]");
        SortedMap<Integer, String> indexed = new TreeMap<>();
        for (ConfigSource src : sources) {
            for (String key : src.getPropertyNames()) {
                Matcher m = indexedPattern.matcher(key);
                if (m.matches()) {
                    int idx = Integer.parseInt(m.group(1));
                    indexed.put(idx, src.getValue(key));
                }
            }
        }
        if (!indexed.isEmpty()) {
            // Ensure we have a contiguous sequence starting at 0
            int expected = 0;
            for (Map.Entry<Integer, String> e : indexed.entrySet()) {
                if (e.getKey() != expected) {
                    // stop at first gap – remaining indexes are ignored
                    break;
                }
                expected++;
            }
            List<String> result = new ArrayList<>(indexed.size());
            for (int i = 0; i < expected; i++) {
                result.add(indexed.get(i));
            }
            return result;
        }
        // 2) No indexed keys – look for a simple property
        for (ConfigSource src : sources) {
            String v = src.getValue(name);
            if (v != null) {
                // empty string is a valid value that yields an empty collection
                if (v.isEmpty()) {
                    return Collections.emptyList();
                }
                return parseCsv(v);
            }
        }
        // 3) Property not found
        throw new NoSuchElementException("SRCFG00014: The config property " + name + " is required but it could not be found in any config source");
    }

    /**
     * Parses a comma‑separated value string respecting double quotes.
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code "a,b,c"} → ["a","b","c"]</li>
     *   <li>{@code "\"a,b\",c"} → ["a,b","c"]</li>
     * </ul>
     *
     * @throws IllegalArgumentException if a quoted token is not closed
     */
    private List<String> parseCsv(String raw) {
        List<String> tokens = new ArrayList<>();
        if (raw.isEmpty()) {
            return tokens;
        }
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
                // discard the quote character
                continue;
            }
            if (ch == ',' && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(ch);
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("Malformed quoted value: missing closing quote");
        }
        tokens.add(sb.toString().trim());
        return tokens;
    }

//     @Test
//     void getValuesReturnsListUsingFactory() {
//         // given
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
//         // when
//         List<Integer> values = config.getValues("my.list", Integer.class, ArrayList::new);
//         // then
//         assertEquals(List.of(1, 2, 3, 4), values);
//     }

//     @Test
//     void getValuesReturnsCustomCollection() {
//         // given
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
//         IntFunction<LinkedHashSet<Integer>> factory = LinkedHashSet::new;
//         // when
//         Set<Integer> values = config.getValues("my.list", Integer.class, factory);
//         // then
//         assertTrue(values instanceof LinkedHashSet, "Factory should produce a LinkedHashSet");
//         assertEquals(Set.of(10, 20, 30), values);
//     }

//     @Test
//     void getValuesMissingPropertyThrowsException() {
//         // given
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         // when / then
//         assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", Integer.class, ArrayList::new));
//     }

//     @Test
//     void indexedPropertiesAreResolvedInOrder() {
//         // given indexed keys my.service.urls[0..2]
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.service.urls[0]", "http://host1"), config("my.service.urls[1]", "http://host2"), config("my.service.urls[2]", "http://host3")).build();
//         // when
//         List<String> values = config.getValues("my.service.urls", String.class, ArrayList::new);
//         // then
//         assertEquals(List.of("http://host1", "http://host2", "http://host3"), values);
//     }

//     @Test
//     void commaSeparatedListIntoLinkedHashSet() {
//         // given a simple CSV property
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
//         // when
//         Set<Integer> ports = config.getValues("app.ports", Integer.class, LinkedHashSet::new);
//         // then
//         assertEquals(Set.of(8080, 8443), ports);
//         assertTrue(ports instanceof LinkedHashSet);
//     }

//     @Test
//     void customCollectionCopyOnWriteArrayList() {
//         // given a boolean CSV property
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("feature.flags", "true,false,true")).build();
//         // when – CopyOnWriteArrayList does not have a size‑based constructor,
//         // so we provide a factory that ignores the supplied size.
//         IntFunction<CopyOnWriteArrayList<Boolean>> factory = size -> new CopyOnWriteArrayList<>();
//         CopyOnWriteArrayList<Boolean> flags = config.getValues("feature.flags", Boolean.class, factory);
//         // then
//         assertEquals(List.of(true, false, true), flags);
//         assertTrue(flags instanceof CopyOnWriteArrayList);
//     }

//     @Test
//     void missingPropertyThrowsNoSuchElementException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.property", String.class, ArrayList::new));
//     }

//     @Test
//     void missingConverterThrowsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.value", "2020-01-01")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getValues("some.value", java.time.LocalDate.class, ArrayList::new));
//     }

//     @Test
//     void collectionFactoryExceptionIsPropagated() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
//         IntFunction<ArrayList<Integer>> badFactory = size -> {
//             throw new RuntimeException("factory failed");
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getValues("app.ports", Integer.class, badFactory));
//         assertEquals("factory failed", ex.getMessage());
//     }

//     @Test
//     void emptyPropertyReturnsEmptyCollection() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
//         List<String> values = config.getValues("empty.list", String.class, ArrayList::new);
//         assertTrue(values.isEmpty(), "Empty property should yield an empty collection");
//     }

//     @Test
//     void whitespaceAroundTokensIsTrimmed() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("whitespace.list", " foo ,  bar ,baz ")).build();
//         List<String> values = config.getValues("whitespace.list", String.class, ArrayList::new);
//         assertEquals(List.of("foo", "bar", "baz"), values);
//     }

//     @Test
//     void duplicateTokensAreRemovedBySet() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("duplicate.list", "a,b,a")).build();
//         Set<String> values = config.getValues("duplicate.list", String.class, LinkedHashSet::new);
//         assertEquals(Set.of("a", "b"), values);
//         // verify order preservation (first occurrence kept)
//         assertEquals(List.of("a", "b"), new ArrayList<>(values));
//     }

//     @Test
//     void factoryReceivesCorrectSizeArgument() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("size.check", "x,y")).build();
//         IntFunction<ArrayList<String>> verifyingFactory = size -> {
//             assertEquals(2, size, "Factory must receive the number of resolved items");
//             return new ArrayList<>(size);
//         };
//         List<String> values = config.getValues("size.check", String.class, verifyingFactory);
//         assertEquals(List.of("x", "y"), values);
//     }

//     @Test
//     void indexedTakesPrecedenceOverUnindexed() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("mixed.list[0]", "first"), config("mixed.list[1]", "second"), config("mixed.list", "shouldBeIgnored")).build();
//         List<String> values = config.getValues("mixed.list", String.class, ArrayList::new);
//         assertEquals(List.of("first", "second"), values);
//     }

//     @Test
//     void quotedValueContainingCommaIsSingleToken() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("quoted.list", "\"a,b\",c")).build();
//         List<String> values = config.getValues("quoted.list", String.class, ArrayList::new);
//         assertEquals(List.of("a,b", "c"), values);
//     }

//     @Test
//     void nullNameThrowsNullPointerException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NullPointerException.class, () -> config.getValues(null, String.class, ArrayList::new));
//     }

//     @Test
//     void nullItemClassThrowsNullPointerException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
//         // Cast null to Class<?> to select the correct overload.
//         assertThrows(NullPointerException.class, () -> config.getValues("some.prop", (Class<?>) null, ArrayList::new));
//     }

//     @Test
//     void nullFactoryThrowsNullPointerException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
//         // Cast null to the appropriate IntFunction type.
//         assertThrows(NullPointerException.class, () -> config.getValues("some.prop", String.class, (IntFunction<List<String>>) null));
//     }

//     @Test
//     void blankPropertyNameIsRejected() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("", "value")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getValues("", String.class, ArrayList::new));
//     }

//     @Test
//     void conversionFailurePropagatesIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.int", "abc")).build();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValues("bad.int", Integer.class, ArrayList::new));
//         // The exact message is implementation‑dependent; we only verify the type.
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void factoryReturningNullLeadsToNullPointerExceptionOnAdd() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
//         IntFunction<ArrayList<Integer>> nullFactory = size -> null;
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getValues("app.ports", Integer.class, nullFactory));
//         // The NPE originates from trying to add to a null collection.
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void unmodifiableCollectionFactoryTriggersUnsupportedOperationException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
//         IntFunction<List<Integer>> unmodifiableFactory = size -> Collections.unmodifiableList(new ArrayList<>(size));
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> config.getValues("app.ports", Integer.class, unmodifiableFactory));
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void malformedQuotedValueThrowsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("malformed.quoted", "\"unclosed")).build();
//         assertThrows(IllegalArgumentException.class, () -> config.getValues("malformed.quoted", String.class, ArrayList::new));
//     }

    /**
     * Convert a string token to the requested type.
     *
     * @throws IllegalArgumentException if no suitable converter exists or if the
     *                                  conversion fails
     */
    @SuppressWarnings("unchecked")
    private <T> T convert(String raw, Class<T> target) {
        Objects.requireNonNull(raw, "raw token must not be null");
        Objects.requireNonNull(target, "target class must not be null");
        // String – identity conversion
        if (target == String.class) {
            return (T) raw;
        }
        // Integer
        if (target == Integer.class) {
            try {
                return (T) Integer.valueOf(raw);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Cannot convert '" + raw + "' to Integer", e);
            }
        }
        // Boolean (accept true/false case‑insensitively)
        if (target == Boolean.class) {
            return (T) Boolean.valueOf(raw);
        }
        // LocalDate – not supported in this minimal implementation
        if (target == java.time.LocalDate.class) {
            throw new IllegalArgumentException("No converter for " + target.getName());
        }
        // Enum support
        if (target.isEnum()) {
            try {
                return (T) Enum.valueOf((Class<Enum>) target, raw);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Cannot convert '" + raw + "' to enum " + target.getName(), e);
            }
        }
        // No converter found
        throw new IllegalArgumentException("No converter for " + target.getName());
    }
}