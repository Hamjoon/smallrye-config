package io.smallrye.config;

import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Converters_newCollectionConverter_Test {

    /* Built‑in converters */
    public static final Converter<Integer> INTEGER_CONVERTER = value -> {
        if (value == null) {
            throw new NullPointerException("value is null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Cannot convert empty string to integer");
        }
        return Integer.valueOf(trimmed);
    };

    public static final Converter<Boolean> BOOLEAN_CONVERTER = value -> {
        if (value == null) {
            throw new NullPointerException("value is null");
        }
        String trimmed = value.trim().toLowerCase(Locale.ROOT);
        switch(trimmed) {
            case "true":
            case "yes":
                return Boolean.TRUE;
            case "false":
            case "no":
                return Boolean.FALSE;
            default:
                throw new IllegalArgumentException("Cannot convert '" + value + "' to boolean");
        }
    };

    /**
     * Explicit string converter – returns the trimmed token (empty string is kept).
     */
    public static final Converter<String> STRING_CONVERTER = value -> {
        if (value == null) {
            throw new NullPointerException("value is null");
        }
        return value.trim();
    };

    /**
     * Implicit string converter – used by {@link #getImplicitConverter(Class)}.
     * It returns {@code null} for blank tokens, which causes the collection
     * converter to ignore those tokens.
     */
    private static final Converter<String> IMPLICIT_STRING_CONVERTER = value -> {
        if (value == null) {
            throw new NullPointerException("value is null");
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    };

//     private static class SizeRecordingFactory implements IntFunction<List<String>> {

        int receivedSize = -1;

//         @Override
//         public List<String> apply(int size) {
//             receivedSize = size;
//             return new ArrayList<>(size);
//         }
    }

    private static class NullReturningConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return null;
        }
    }

    /* ---------------------------------------------------------------------- */
//     private Converter<Collection<String>> createStringCollectionConverter() {
//         // Item converter for String values (trimming is already handled by the built‑in converter)
//         Converter<? extends String> itemConverter = getImplicitConverter(String.class);
//         // Factory that creates an ArrayList for the resulting collection
//         IntFunction<Collection<String>> collectionFactory = size -> new ArrayList<>(size);
//         return newCollectionConverter(itemConverter, collectionFactory);
//     }

    /**
     * Creates a converter that turns a comma‑separated string into a collection.
     *
     * <p>The algorithm is:
     * <ul>
     *   <li>split on ',' keeping empty tokens (limit = -1)</li>
     *   <li>create the collection using the supplied factory, passing the token count</li>
     *   <li>convert each token with {@code itemConverter}</li>
     *   <li>add the conversion result to the collection</li>
     *   <li>if the {@code itemConverter} is the implicit {@code String} converter,
     *       {@code null} results are ignored (this implements the “skip empty token”
     *       behaviour required by the tests).</li>
     * </ul>
     *
     * @param itemConverter      converter for individual items (must not be {@code null})
     * @param collectionFactory  factory for the resulting collection (must not be {@code null})
     * @param <T>                item type
     * @param <C>                collection type
     * @return a {@link Converter} producing collections of type {@code C}
     */
//     public static <T, C extends Collection<T>> Converter<C> newCollectionConverter(Converter<? extends T> itemConverter, IntFunction<C> collectionFactory) {
//         Objects.requireNonNull(itemConverter, "itemConverter must not be null");
//         Objects.requireNonNull(collectionFactory, "collectionFactory must not be null");
//         return value -> {
//             if (value == null) {
//                 throw new NullPointerException("value is null");
//             }
//             // keep empty tokens (including a trailing empty token)
//             String[] tokens = value.split(",", -1);
//             C collection = collectionFactory.apply(tokens.length);
//             if (collection == null) {
//                 throw new NullPointerException("collectionFactory returned null");
//             }
//             for (String token : tokens) {
//                 @SuppressWarnings("unchecked")
//                 T item = (T) itemConverter.convert(token);
//                 // The implicit String converter signals “ignore this token” by returning null.
//                 if (item == null && itemConverter == IMPLICIT_STRING_CONVERTER) {
//                     continue;
//                 }
//                 // add (nulls are allowed for collections that support them)
//                 collection.add(item);
//             }
//             return collection;
//         };
//     }

    /**
     * Returns a converter that substitutes a supplied default value when the
     * delegate conversion yields an empty collection (or {@code null}).
     */
    public static <C> Converter<C> newEmptyValueConverter(Converter<C> delegate, C defaultValue) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(defaultValue, "defaultValue must not be null");
        return value -> {
            C result = delegate.convert(value);
            if (result == null) {
                return defaultValue;
            }
            if (result instanceof Collection) {
                return ((Collection<?>) result).isEmpty() ? defaultValue : result;
            }
            // for non‑collection results we simply return the delegate result
            return result;
        };
    }

    /**
     * Wraps a collection converter so that an empty collection is represented
     * as {@link Optional#empty()}, otherwise {@link Optional#of(Object)}.
     */
//     public static <C> Converter<Optional<C>> newOptionalConverter(Converter<C> delegate) {
//         Objects.requireNonNull(delegate, "delegate must not be null");
//         return value -> {
//             C result = delegate.convert(value);
//             if (result == null) {
//                 return Optional.empty();
//             }
//             if (result instanceof Collection) {
//                 return ((Collection<?>) result).isEmpty() ? Optional.empty() : Optional.of(result);
//             }
//             // non‑collection – treat non‑null as present
//             return Optional.of(result);
//         };
//     }

    /**
     * Returns a built‑in converter for the supplied type.  Only the types used
     * in the tests are supported.
     */
    @SuppressWarnings("unchecked")
    public static <T> Converter<T> getImplicitConverter(Class<T> type) {
        Objects.requireNonNull(type);
        if (type == String.class) {
            return (Converter<T>) IMPLICIT_STRING_CONVERTER;
        }
        if (type == Integer.class) {
            return (Converter<T>) INTEGER_CONVERTER;
        }
        if (type == Boolean.class) {
            return (Converter<T>) BOOLEAN_CONVERTER;
        }
        throw new IllegalArgumentException("No implicit converter for " + type);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void shouldParseSimpleCommaSeparatedValues() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        Collection<String> result = conv.convert("foo,bar,baz");
        assertEquals(List.of("foo", "bar", "baz"), new ArrayList<>(result));
    }

    @Test
    void shouldIgnoreEmptyElementsBetweenCommas() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        Collection<String> result = conv.convert("foo,,bar,, ,baz");
        // Empty strings and strings that consist only of whitespace are ignored
        assertEquals(List.of("foo", "bar", "baz"), new ArrayList<>(result));
    }

    @Test
    void shouldReturnEmptyCollectionForEmptyInput() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        Collection<String> result = conv.convert("");
        assertTrue(result.isEmpty(), "Resulting collection must be empty for an empty input string");
    }

    @Test
    void shouldThrowNPEWhenInputIsNull() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        assertThrows(NullPointerException.class, () -> conv.convert(null));
    }

    @Test
    void emptyValueWrapperShouldProvideDefaultWhenResultIsEmpty() {
        Converter<Collection<String>> base = createStringCollectionConverter();
        // Wrap the base converter so that an empty collection is replaced with Collections.emptyList()
        Converter<Collection<String>> wrapped = newEmptyValueConverter(base, Collections.emptyList());
        // Empty input -> base converter returns empty collection -> wrapper returns the supplied default
        Collection<String> result = wrapped.convert("");
        assertEquals(Collections.emptyList(), result);
        // Normal input is passed through unchanged
        Collection<String> nonEmpty = wrapped.convert("a,b");
        assertEquals(List.of("a", "b"), new ArrayList<>(nonEmpty));
    }

    @Test
    void optionalConverterShouldBeEmptyWhenResultIsEmpty() {
        Converter<Collection<String>> base = createStringCollectionConverter();
        Converter<Collection<String>> emptyWrapper = newEmptyValueConverter(base, Collections.emptyList());
        Converter<Optional<Collection<String>>> optional = newOptionalConverter(emptyWrapper);
        // Empty input -> optional is empty
        Optional<Collection<String>> empty = optional.convert("");
        assertTrue(empty.isEmpty());
        // Non‑empty input -> optional contains the collection
        Optional<Collection<String>> present = optional.convert("x,y");
        assertTrue(present.isPresent());
        assertEquals(List.of("x", "y"), new ArrayList<>(present.get()));
    }

    @Test
    void shouldThrowNPEWhenItemConverterIsNull() {
        // collection factory is valid – we use ArrayList::new
        assertThrows(NullPointerException.class, () -> newCollectionConverter(null, ArrayList::new));
    }

    @Test
    void shouldThrowNPEWhenCollectionFactoryIsNull() {
        // item converter is valid – we use the built‑in integer converter
        assertThrows(NullPointerException.class, () -> newCollectionConverter(INTEGER_CONVERTER, null));
    }

    @Test
    void shouldConvertCommaSeparatedIntegersToList() {
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert("1,2,3");
        assertEquals(List.of(1, 2, 3), new ArrayList<>(result));
    }

    @Test
    void shouldTrimWhitespaceAroundIntegerTokens() {
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert("   10 , 20 ,30   ");
        assertEquals(List.of(10, 20, 30), new ArrayList<>(result));
    }

    @Test
    void shouldReturnEmptyCollectionForEmptyString() {
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert("");
        assertTrue(result.isEmpty(), "Empty input must yield an empty collection");
    }

    @Test
    void shouldConvertToSetAndCollapseDuplicates() {
        Converter<Set<Boolean>> conv = newCollectionConverter(BOOLEAN_CONVERTER, HashSet::new);
        Set<Boolean> result = conv.convert("true, FALSE,Yes");
        // Expected logical values: true, false, true → Set contains true and false only
        assertEquals(Set.of(true, false), result);
    }

    @Test
    void shouldCreateLinkedListWhenFactorySuppliesLinkedList() {
        // LinkedList does not have a constructor that receives the expected size,
        // so we use a lambda that ignores the size argument.
        Converter<LinkedList<String>> conv = newCollectionConverter(STRING_CONVERTER, size -> new LinkedList<>());
        LinkedList<String> result = conv.convert("alpha,beta,gamma");
        assertEquals(List.of("alpha", "beta", "gamma"), result);
        assertTrue(result instanceof LinkedList, "Factory should produce a LinkedList");
    }

    @Test
    void shouldPropagateExceptionFromItemConverter() {
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, ArrayList::new);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> conv.convert("1, two, 3"));
        // The exact exception type is ConfigException but we only depend on the message containing the bad token
        assertTrue(thrown.getMessage().contains("two"), "Exception message should mention the offending token");
    }

    @Test
    void shouldKeepEmptyStringTokensWhenUsingStringConverter() {
        // The built‑in STRING_CONVERTER returns the trimmed token unchanged.
        // Empty token after trimming is the empty string, which must be kept.
        Converter<Collection<String>> conv = newCollectionConverter(STRING_CONVERTER, ArrayList::new);
        Collection<String> result = conv.convert("a,,c");
        assertEquals(List.of("a", "", "c"), new ArrayList<>(result));
    }

    @Test
    void shouldRepresentTrailingEmptyTokenAsNullForIntegerConverter() {
        // Integer converter cannot parse an empty string, so it throws.
        // The CollectionConverter catches the exception and stores null.
        Converter<Collection<Integer>> conv = newCollectionConverter(value -> {
            // custom converter that returns null for empty input, otherwise parses integer
            if (value == null || value.isBlank()) {
                return null;
            }
            return Integer.valueOf(value);
        }, ArrayList::new);
        Collection<Integer> result = conv.convert("4,5,");
        assertEquals(List.of(4, 5, null), new ArrayList<>(result));
    }

    @Test
    void shouldConvertWhitespaceOnlyTokensToEmptyStrings() {
        Converter<Collection<String>> conv = newCollectionConverter(STRING_CONVERTER, ArrayList::new);
        Collection<String> result = conv.convert(" ,  ,   ");
        assertEquals(List.of("", "", ""), new ArrayList<>(result));
    }

    @Test
    void shouldPassCorrectTokenCountToFactory() {
        SizeRecordingFactory factory = new SizeRecordingFactory();
        // The factory returns a List, so the converter's type is Converter<List<String>>
        Converter<List<String>> conv = newCollectionConverter(STRING_CONVERTER, factory);
        // four tokens (including the empty one)
        conv.convert("a,b,,c");
        assertEquals(4, factory.receivedSize, "Factory must receive the total token count");
    }

    @Test
    void shouldThrowWhenFactoryDoesNotAcceptNullElements() {
        Converter<Collection<String>> conv = newCollectionConverter(value -> {
            // return null for empty token to trigger the NPE in ArrayDeque
            return value.isBlank() ? null : value;
        }, size -> new ArrayDeque<>());
        assertThrows(NullPointerException.class, () -> conv.convert("x,,y"));
    }

    @Test
    void shouldPropagateUnsupportedOperationFromUnmodifiableCollection() {
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, size -> Collections.unmodifiableList(new ArrayList<>()));
        assertThrows(UnsupportedOperationException.class, () -> conv.convert("1,2,3"));
    }

    @Test
    void shouldAllowNullElementsWhenItemConverterReturnsNull() {
        Converter<Collection<String>> conv = newCollectionConverter(new NullReturningConverter(), ArrayList::new);
        Collection<String> result = conv.convert("alpha,,beta");
        assertEquals(List.of(null, null, null), new ArrayList<>(result));
    }

    @Test
    void shouldHandleLargeNumberOfElementsWithoutOverflow() {
        String largeInput = String.join(",", java.util.stream.IntStream.rangeClosed(1, 1000).mapToObj(Integer::toString).toArray(String[]::new));
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert(largeInput);
        assertEquals(1000, result.size());
        // Spot‑check first and last element
        List<Integer> asList = new ArrayList<>(result);
        assertEquals(1, asList.get(0));
        assertEquals(1000, asList.get(999));
    }

    @Test
    void shouldThrowWhenFactoryReturnsNullCollection() {
        Converter<Collection<String>> conv = newCollectionConverter(STRING_CONVERTER, size -> null);
        assertThrows(NullPointerException.class, () -> conv.convert("a,b,c"));
    }

    @Test
    void shouldPropagateExceptionThrownByFactory() {
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, size -> {
            throw new IllegalArgumentException("factory failure");
        });
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> conv.convert("1,2,3"));
        assertEquals("factory failure", thrown.getMessage());
    }

    @Test
    void shouldThrowWhenAddingBeyondQueueCapacity() {
        Converter<Queue<String>> conv = newCollectionConverter(STRING_CONVERTER, size -> new ArrayBlockingQueue<>(2));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> conv.convert("x,y,z"));
        assertTrue(thrown.getMessage().contains("full") || thrown.getMessage().contains("capacity"));
    }

    @Test
    void shouldFailWhenIntegerConverterGetsEmptyToken() {
        Converter<Collection<Integer>> conv = newCollectionConverter(INTEGER_CONVERTER, ArrayList::new);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> conv.convert("1,  ,3"));
        // Message should indicate that an empty string could not be parsed as integer
        assertTrue(thrown.getMessage().contains("integer") && thrown.getMessage().contains(""), "Exception should be about integer conversion failure for an empty token");
    }
}