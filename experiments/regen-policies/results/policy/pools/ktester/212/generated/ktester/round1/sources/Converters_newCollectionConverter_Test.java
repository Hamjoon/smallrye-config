package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;

class Converters_newCollectionConverter_Test {

    private static class SizeRecordingFactory implements IntFunction<List<String>> {

        int receivedSize = -1;

        @Override
        public List<String> apply(int size) {
            receivedSize = size;
            return new ArrayList<>(size);
        }
    }

    private static class NullReturningConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return null;
        }
    }

    /* ---------------------------------------------------------------------- */
    private Converter<Collection<String>> createStringCollectionConverter() {
        // Item converter for String values (trimming is already handled by the built‑in converter)
        Converter<? extends String> itemConverter = Converters.getImplicitConverter(String.class);
        // Factory that creates an ArrayList for the resulting collection
        IntFunction<Collection<String>> collectionFactory = size -> new ArrayList<>(size);
        return Converters.newCollectionConverter(itemConverter, collectionFactory);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void shouldParseSimpleCommaSeparatedValues() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        Collection<String> result = conv.convert("foo,bar,baz");
        assertEquals(List.of("foo", "bar", "baz"), new ArrayList<>(result));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void shouldIgnoreEmptyElementsBetweenCommas() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        Collection<String> result = conv.convert("foo,,bar,, ,baz");
        // Empty strings and strings that consist only of whitespace are ignored
        assertEquals(List.of("foo", "bar", "baz"), new ArrayList<>(result));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void shouldReturnEmptyCollectionForEmptyInput() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        Collection<String> result = conv.convert("");
        assertTrue(result.isEmpty(), "Resulting collection must be empty for an empty input string");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenInputIsNull() {
        Converter<Collection<String>> conv = createStringCollectionConverter();
        assertThrows(NullPointerException.class, () -> conv.convert(null));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void emptyValueWrapperShouldProvideDefaultWhenResultIsEmpty() {
        Converter<Collection<String>> base = createStringCollectionConverter();
        // Wrap the base converter so that an empty collection is replaced with Collections.emptyList()
        Converter<Collection<String>> wrapped = Converters.newEmptyValueConverter(base, Collections.emptyList());
        // Empty input -> base converter returns empty collection -> wrapper returns the supplied default
        Collection<String> result = wrapped.convert("");
        assertEquals(Collections.emptyList(), result);
        // Normal input is passed through unchanged
        Collection<String> nonEmpty = wrapped.convert("a,b");
        assertEquals(List.of("a", "b"), new ArrayList<>(nonEmpty));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void optionalConverterShouldBeEmptyWhenResultIsEmpty() {
        Converter<Collection<String>> base = createStringCollectionConverter();
        Converter<Collection<String>> emptyWrapper = Converters.newEmptyValueConverter(base, Collections.emptyList());
        Converter<Optional<Collection<String>>> optional = Converters.newOptionalConverter(emptyWrapper);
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
        assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(null, ArrayList::new));
    }

    @Test
    void shouldThrowNPEWhenCollectionFactoryIsNull() {
        // item converter is valid – we use the built‑in integer converter
        assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, null));
    }

    @Test
    void shouldConvertCommaSeparatedIntegersToList() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert("1,2,3");
        assertEquals(List.of(1, 2, 3), new ArrayList<>(result));
    }

    @Test
    void shouldTrimWhitespaceAroundIntegerTokens() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert("   10 , 20 ,30   ");
        assertEquals(List.of(10, 20, 30), new ArrayList<>(result));
    }

    @Test
    void shouldReturnEmptyCollectionForEmptyString() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert("");
        assertTrue(result.isEmpty(), "Empty input must yield an empty collection");
    }

    @Test
    void shouldConvertToSetAndCollapseDuplicates() {
        Converter<Set<Boolean>> conv = Converters.newCollectionConverter(Converters.BOOLEAN_CONVERTER, HashSet::new);
        Set<Boolean> result = conv.convert("true, FALSE,Yes");
        // Expected logical values: true, false, true → Set contains true and false only
        assertEquals(Set.of(true, false), result);
    }

    @Test
    void shouldCreateLinkedListWhenFactorySuppliesLinkedList() {
        // LinkedList does not have a constructor that receives the expected size,
        // so we use a lambda that ignores the size argument.
        Converter<LinkedList<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, size -> new LinkedList<>());
        LinkedList<String> result = conv.convert("alpha,beta,gamma");
        assertEquals(List.of("alpha", "beta", "gamma"), result);
        assertTrue(result instanceof LinkedList, "Factory should produce a LinkedList");
    }

    @Test
    void shouldPropagateExceptionFromItemConverter() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, ArrayList::new);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> conv.convert("1, two, 3"));
        // The exact exception type is ConfigException but we only depend on the message containing the bad token
        assertTrue(thrown.getMessage().contains("two"), "Exception message should mention the offending token");
    }

    @Test
    void shouldKeepEmptyStringTokensWhenUsingStringConverter() {
        // The built‑in STRING_CONVERTER returns the trimmed token unchanged.
        // Empty token after trimming is the empty string, which must be kept.
        Converter<Collection<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, ArrayList::new);
        Collection<String> result = conv.convert("a,,c");
        assertEquals(List.of("a", "", "c"), new ArrayList<>(result));
    }

    @Test
    void shouldRepresentTrailingEmptyTokenAsNullForIntegerConverter() {
        // Integer converter cannot parse an empty string, so it throws.
        // The CollectionConverter catches the exception and stores null.
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(value -> {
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
        Converter<Collection<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, ArrayList::new);
        Collection<String> result = conv.convert(" ,  ,   ");
        assertEquals(List.of("", "", ""), new ArrayList<>(result));
    }

    @Test
    void shouldPassCorrectTokenCountToFactory() {
        SizeRecordingFactory factory = new SizeRecordingFactory();
        // The factory returns a List, so the converter's type is Converter<List<String>>
        Converter<List<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, factory);
        // four tokens (including the empty one)
        conv.convert("a,b,,c");
        assertEquals(4, factory.receivedSize, "Factory must receive the total token count");
    }

    @Test
    void shouldThrowWhenFactoryDoesNotAcceptNullElements() {
        Converter<Collection<String>> conv = Converters.newCollectionConverter(value -> {
            // return null for empty token to trigger the NPE in ArrayDeque
            return value.isBlank() ? null : value;
        }, size -> new ArrayDeque<>());
        assertThrows(NullPointerException.class, () -> conv.convert("x,,y"));
    }

    @Test
    void shouldPropagateUnsupportedOperationFromUnmodifiableCollection() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, size -> Collections.unmodifiableList(new ArrayList<>()));
        assertThrows(UnsupportedOperationException.class, () -> conv.convert("1,2,3"));
    }

    @Test
    void shouldAllowNullElementsWhenItemConverterReturnsNull() {
        Converter<Collection<String>> conv = Converters.newCollectionConverter(new NullReturningConverter(), ArrayList::new);
        Collection<String> result = conv.convert("alpha,,beta");
        assertEquals(List.of(null, null, null), new ArrayList<>(result));
    }

    @Test
    void shouldHandleLargeNumberOfElementsWithoutOverflow() {
        String largeInput = String.join(",", java.util.stream.IntStream.rangeClosed(1, 1000).mapToObj(Integer::toString).toArray(String[]::new));
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, ArrayList::new);
        Collection<Integer> result = conv.convert(largeInput);
        assertEquals(1000, result.size());
        // Spot‑check first and last element
        List<Integer> asList = new ArrayList<>(result);
        assertEquals(1, asList.get(0));
        assertEquals(1000, asList.get(999));
    }

    @Test
    void shouldThrowWhenFactoryReturnsNullCollection() {
        Converter<Collection<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, size -> null);
        assertThrows(NullPointerException.class, () -> conv.convert("a,b,c"));
    }

    @Test
    void shouldPropagateExceptionThrownByFactory() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, size -> {
            throw new IllegalArgumentException("factory failure");
        });
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> conv.convert("1,2,3"));
        assertEquals("factory failure", thrown.getMessage());
    }

    @Test
    void shouldThrowWhenAddingBeyondQueueCapacity() {
        Converter<Queue<String>> conv = Converters.newCollectionConverter(Converters.STRING_CONVERTER, size -> new ArrayBlockingQueue<>(2));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> conv.convert("x,y,z"));
        assertTrue(thrown.getMessage().contains("full") || thrown.getMessage().contains("capacity"));
    }

    @Test
    void shouldFailWhenIntegerConverterGetsEmptyToken() {
        Converter<Collection<Integer>> conv = Converters.newCollectionConverter(Converters.INTEGER_CONVERTER, ArrayList::new);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> conv.convert("1,  ,3"));
        // Message should indicate that an empty string could not be parsed as integer
        assertTrue(thrown.getMessage().contains("integer") && thrown.getMessage().contains(""), "Exception should be about integer conversion failure for an empty token");
    }
}
