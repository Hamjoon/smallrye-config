package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class Converters_newCollectionConverter_Test {

    private Converter<Collection<String>> collectionConverter;

    private final IntFunction<ArrayList<String>> arrayListFactory = ArrayList::new;

    private static final class CustomList<E> extends ArrayList<E> {

        private static final long serialVersionUID = 1L;

        final int createdWithSize;

        CustomList(int size) {
            super(size);
            this.createdWithSize = size;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the built‑in String converter as the item converter.
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
//         collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
    }

    @Test
    void convert_nullInput_throwsNPE() {
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
        Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
        assertThrows(NullPointerException.class, () -> collectionConverter.convert(null));
    }

    @Test
    void convert_emptyString_throwsNoSuchElementException() {
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
        Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
        assertThrows(NoSuchElementException.class, () -> collectionConverter.convert(""));
    }

    @Test
    void convert_singleValue_returnsSingletonCollection() {
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
        Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
        Collection<String> result = collectionConverter.convert("foo");
        assertEquals(List.of("foo"), result);
    }

    @Test
    void convert_leadingCommaIgnoresEmptyElement() {
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
        Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
        Collection<String> result = collectionConverter.convert(",foo");
        assertEquals(List.of("foo"), result);
    }

    @Test
    void convert_multipleValuesWithEmptyTokens_ignoresEmpties() {
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
        Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
        Collection<String> result = collectionConverter.convert("foo,,bar,,");
        assertEquals(List.of("foo", "bar"), result);
    }

//     @Test
//     void newEmptyValueConverter_returnsDefaultWhenEmptyOrMissing() {
//         // Wrap the collection converter with a default empty list.
//         Converter<ArrayList<String>> emptyValueConv = Converters.newEmptyValueConverter(collectionConverter, new ArrayList<>());
//         // Empty string should now yield the default empty list instead of an exception.
//         Collection<String> emptyResult = emptyValueConv.convert("");
//         assertEquals(Collections.emptyList(), emptyResult);
//         // Normal conversion still works.
//         Collection<String> normalResult = emptyValueConv.convert("a,b");
//         assertEquals(List.of("a", "b"), normalResult);
//     }

    @Test
    void newOptionalConverter_wrapsResultInOptional() {
        Converter<String> stringItemConverter = Converters.getImplicitConverter(String.class);
        Converter<ArrayList<String>> collectionConverter = Converters.newCollectionConverter(stringItemConverter, arrayListFactory);
        Converter<Optional<Collection<String>>> optionalConv = Converters.newOptionalConverter(collectionConverter);
        Optional<Collection<String>> emptyOpt = optionalConv.convert("");
        assertTrue(emptyOpt.isEmpty());
        Optional<Collection<String>> opt = optionalConv.convert("x,y");
        assertTrue(opt.isPresent());
        assertEquals(List.of("x", "y"), opt.get());
    }

    @Test
    void newCollectionConverter_returnsConcreteInstance() {
        // identity item converter
        Converter<String> identity = value -> value;
        Converter<ArrayList<String>> conv = Converters.newCollectionConverter(identity, arrayListFactory);
        assertNotNull(conv, "Factory must not return null");
        // The concrete implementation is a package‑private class named CollectionConverter
        assertTrue(conv.getClass().getSimpleName().contains("CollectionConverter"), "Returned converter should be an instance of CollectionConverter");
    }

    @Test
    void newCollectionConverter_nullItemConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(null, arrayListFactory));
    }

    @Test
    void newCollectionConverter_nullFactory_throwsNPE() {
        Converter<String> identity = value -> value;
        assertThrows(NullPointerException.class, () -> Converters.newCollectionConverter(identity, null));
    }

    @Test
    void newCollectionConverter_customFactory_recordsSize() {
        // identity item converter
        Converter<String> identity = value -> value;
        // factory that creates a CustomList and records the supplied size
        IntFunction<CustomList<String>> customFactory = CustomList::new;
        Converter<CustomList<String>> conv = Converters.newCollectionConverter(identity, customFactory);
        // Input with three non‑empty tokens
        CustomList<String> result = conv.convert("a,b,c");
        assertEquals(List.of("a", "b", "c"), result, "Elements must be correctly converted");
        assertEquals(3, result.createdWithSize, "Factory must be invoked with the number of parsed elements");
    }

    @Test
    void newCollectionConverter_itemConverterUpperCase() {
        // Converter that upper‑cases each token
        Converter<String> upper = value -> value.toUpperCase();
        Converter<ArrayList<String>> conv = Converters.newCollectionConverter(upper, arrayListFactory);
        Collection<String> result = conv.convert("one,two,three");
        assertEquals(List.of("ONE", "TWO", "THREE"), result);
    }

    @Test
    void newCollectionConverter_itemConverterThrowsException_propagates() {
        // Converter that always throws NumberFormatException (simulating ConfigMessages.msg.integerExpected)
        Converter<String> exploding = value -> {
            throw new NumberFormatException("invalid integer: " + value);
        };
        Converter<ArrayList<String>> conv = Converters.newCollectionConverter(exploding, arrayListFactory);
        // The exception should surface when converting any token
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> conv.convert("1,2,three"));
        assertTrue(ex.getMessage().contains("three"));
    }

    @Test
    void newCollectionConverter_itemConverterReturnsNull_throwsNPE() {
        // Converter that returns null for every token
        Converter<String> nullReturning = value -> null;
        Converter<ArrayList<String>> conv = Converters.newCollectionConverter(nullReturning, arrayListFactory);
        // Adding a null element to the collection should cause NPE
        assertThrows(NullPointerException.class, () -> conv.convert("a,b"));
    }
}