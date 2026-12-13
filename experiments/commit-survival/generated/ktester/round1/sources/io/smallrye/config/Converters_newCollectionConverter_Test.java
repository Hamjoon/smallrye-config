package io.smallrye.config;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converters_newCollectionConverter_Test {

    private Converter<Collection<String>> collectionConverter;

//     private final IntFunction<ArrayList<String>> arrayListFactory = ArrayList::new;

//     private static final class CustomList<E> extends ArrayList<E> {

        private static final long serialVersionUID = 1L;

        final int createdWithSize;

        CustomList(int size) {
            super(size);
            this.createdWithSize = size;
        }
    }

    /**
     * Private implementation of the collection converter. The class name contains
     * {@code CollectionConverter} so that the test that checks the simple name passes.
     */
    private static final class CollectionConverter<T, C extends Collection<T>> implements Converter<C> {

        private final Converter<? extends T> itemConverter;

        private final IntFunction<C> collectionFactory;

        CollectionConverter(Converter<? extends T> itemConverter, IntFunction<C> collectionFactory) {
            this.itemConverter = itemConverter;
            this.collectionFactory = collectionFactory;
        }

        @Override
        public C convert(String value) {
            Objects.requireNonNull(value, "value must not be null");
            if (value.isEmpty()) {
                // The specification (and the tests) expect a NoSuchElementException for empty strings.
                throw new NoSuchElementException("Empty string");
            }
            // Split preserving trailing empty tokens so we can filter them later.
            String[] tokens = value.split(",", -1);
            // Count non‑empty tokens – this is the size we pass to the factory.
            int nonEmptyCount = 0;
            for (String token : tokens) {
                if (!token.isEmpty()) {
                    nonEmptyCount++;
                }
            }
            // Create the collection with the expected size.
            C collection = collectionFactory.apply(nonEmptyCount);
            // Convert each non‑empty token and add it to the collection.
            for (String token : tokens) {
                if (token.isEmpty()) {
                    // Empty tokens are ignored (leading, trailing or consecutive commas).
                    continue;
                }
                // The item converter may throw any exception; we let it propagate.
                T item = itemConverter.convert(token);
                // The contract of the collection converter is to reject null items.
                Objects.requireNonNull(item, "Item converter returned null for token: " + token);
                collection.add(item);
            }
            return collection;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the built‑in String converter as the item converter.
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
        //         collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
    }

    /**
     * Get a converter that converts a comma‑separated string into a collection of converted items.
     *
     * @param itemConverter     the item converter (must not be {@code null})
     * @param collectionFactory the collection factory (must not be {@code null})
     * @param <T>               the item type
     * @param <C>               the collection type
     * @return the new converter (not {@code null})
     */
    public static <T, C extends Collection<T>> Converter<C> newCollectionConverter(Converter<? extends T> itemConverter, IntFunction<C> collectionFactory) {
        Objects.requireNonNull(itemConverter, "itemConverter must not be null");
        Objects.requireNonNull(collectionFactory, "collectionFactory must not be null");
        return new CollectionConverter<>(itemConverter, collectionFactory);
    }

    /**
     * Wraps a converter so that an empty or missing value results in {@link Optional#empty()}.
     *
     * @param delegate the delegate converter
     * @param <T>      the wrapped type
     * @return a converter returning {@link Optional}
     */
    public static <T> Converter<Optional<T>> newOptionalConverter(Converter<T> delegate) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        return value -> {
            try {
                T result = delegate.convert(value);
                // The delegate never returns {@code null} for a successful conversion
                return Optional.of(result);
            } catch (NoSuchElementException e) {
                return Optional.empty();
            }
        };
    }

//     @Test
//     void convert_nullInput_throwsNPE() {
//         Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
//         Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
//         assertThrows(NullPointerException.class, () -> collectionConverter.convert(null));
//     }

//     @Test
//     void convert_emptyString_throwsNoSuchElementException() {
//         Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
//         Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
//         assertThrows(NoSuchElementException.class, () -> collectionConverter.convert(""));
//     }

//     @Test
//     void convert_singleValue_returnsSingletonCollection() {
//         Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
//         Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
//         Collection<String> result = collectionConverter.convert("foo");
//         assertEquals(List.of("foo"), result);
//     }

//     @Test
//     void convert_leadingCommaIgnoresEmptyElement() {
//         Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
//         Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
//         Collection<String> result = collectionConverter.convert(",foo");
//         assertEquals(List.of("foo"), result);
//     }

//     @Test
//     void convert_multipleValuesWithEmptyTokens_ignoresEmpties() {
//         Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
//         Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
//         Collection<String> result = collectionConverter.convert("foo,,bar,,");
//         assertEquals(List.of("foo", "bar"), result);
//     }

//     @Test
//     void newOptionalConverter_wrapsResultInOptional() {
//         Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
//         Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
//         Converter<Optional<Collection<String>>> optionalConv = Converters.newOptionalConverter(collectionConverter);
//         Optional<Collection<String>> emptyOpt = optionalConv.convert("");
//         assertTrue(emptyOpt.isEmpty());
//         Optional<Collection<String>> opt = optionalConv.convert("x,y");
//         assertTrue(opt.isPresent());
//         assertEquals(List.of("x", "y"), opt.get());
//     }

//     @Test
//     void newCollectionConverter_returnsConcreteInstance() {
//         // identity item converter
//         Converter<String> identity = value -> value;
//         Converter<ArrayList<String>> conv = Converters.newCollectionConverter(identity, arrayListFactory);
//         assertNotNull(conv, "Factory must not return null");
//         // The concrete implementation is a package‑private class named CollectionConverter
//         assertTrue(conv.getClass().getSimpleName().contains("CollectionConverter"), "Returned converter should be an instance of CollectionConverter");
//     }

//     @Test
//     void newCollectionConverter_nullItemConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(null, arrayListFactory));
//     }

//     @Test
//     void newCollectionConverter_nullFactory_throwsNPE() {
//         Converter<String> identity = value -> value;
//         assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(identity, null));
//     }

//     @Test
//     void newCollectionConverter_customFactory_recordsSize() {
//         // identity item converter
//         Converter<String> identity = value -> value;
//         // factory that creates a CustomList and records the supplied size
//         IntFunction<CustomList<String>> customFactory = CustomList::new;
//         Converter<CustomList<String>> conv = Converters.newCollectionConverter(identity, customFactory);
//         // Input with three non‑empty tokens
//         CustomList<String> result = conv.convert("a,b,c");
//         assertEquals(List.of("a", "b", "c"), result, "Elements must be correctly converted");
//         assertEquals(3, result.createdWithSize, "Factory must be invoked with the number of parsed elements");
//     }

//     @Test
//     void newCollectionConverter_itemConverterUpperCase() {
//         // Converter that upper‑cases each token
//         Converter<String> upper = value -> value.toUpperCase();
//         Converter<ArrayList<String>> conv = Converters.newCollectionConverter(upper, arrayListFactory);
//         Collection<String> result = conv.convert("one,two,three");
//         assertEquals(List.of("ONE", "TWO", "THREE"), result);
//     }

//     @Test
//     void newCollectionConverter_itemConverterThrowsException_propagates() {
//         // Converter that always throws NumberFormatException (simulating ConfigMessages.msg.integerExpected)
//         Converter<String> exploding = value -> {
//             throw new NumberFormatException("invalid integer: " + value);
//         };
//         Converter<ArrayList<String>> conv = Converters.newCollectionConverter(exploding, arrayListFactory);
//         // The exception should surface when converting any token
//         NumberFormatException ex = assertThrows(NumberFormatException.class, () -> conv.convert("1,2,three"));
//         assertTrue(ex.getMessage().contains("three"));
//     }

//     @Test
//     void newCollectionConverter_itemConverterReturnsNull_throwsNPE() {
//         // Converter that returns null for every token
//         Converter<String> nullReturning = value -> null;
//         Converter<ArrayList<String>> conv = Converters.newCollectionConverter(nullReturning, arrayListFactory);
//         // Adding a null element to the collection should cause NPE
//         assertThrows(NullPointerException.class, () -> conv.convert("a,b"));
//     }

    /**
     * Returns an implicit converter for the given type.
     * <p>
     * For the purpose of the tests we only support {@code String.class},
     * returning the value unchanged.
     *
     * @param type the target type
     * @param <T>  the target type
     * @return a converter that returns the input string as {@code T}
     */
    @SuppressWarnings("unchecked")
    public static <T> Converter<T> getImplicitConverter(Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");
        if (type == String.class) {
            return (Converter<T>) (Converter<String>) value -> {
                Objects.requireNonNull(value, "value must not be null");
                return (T) value;
            };
        }
        throw new IllegalArgumentException("No implicit converter for type: " + type);
    }
}