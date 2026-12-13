package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class Converters_newEmptyValueConverter_Test {

    /**
     * When the {@code emptyValue} argument is {@code null} the method must return the
     * original delegate converter instance.
     */
    @Test
    void returnsDelegateWhenEmptyValueIsNull() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("any")).thenReturn("any-converted");
        // Act
        Converter<String> result = Converters.newEmptyValueConverter(delegate, null);
        // Assert
        assertSame(delegate, result, "Expected the original delegate to be returned when emptyValue is null");
        // Verify normal delegation still works
        assertEquals("any-converted", result.convert("any"));
        verify(delegate, times(1)).convert("any");
    }

    /**
     * When a non‑null {@code emptyValue} is supplied the returned converter must
     * return that value for an empty input string and delegate for any other value.
     */
    @Test
    void returnsEmptyValueForEmptyStringAndDelegatesOtherwise() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("foo")).thenReturn("foo-converted");
        String emptyReplacement = "EMPTY";
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate, emptyReplacement);
        // Act & Assert
        // Empty input should yield the configured empty value
        assertEquals(emptyReplacement, emptyValueConverter.convert(""), "Converter should return the configured empty value for an empty string");
        // Non‑empty input must be delegated
        assertEquals("foo-converted", emptyValueConverter.convert("foo"), "Converter should delegate to the original converter for non‑empty strings");
        // Verify that the delegate was only invoked for the non‑empty case
        verify(delegate, times(1)).convert("foo");
        verify(delegate, never()).convert("");
    }

    /**
     * If both {@code delegateConverter} and {@code emptyValue} are {@code null},
     * the method should simply return {@code null} without throwing.
     */
    @Test
    void returnsNullWhenDelegateAndEmptyValueAreNull() {
        Converter<Object> result = Converters.newEmptyValueConverter(null, null);
        assertNull(result, "When both arguments are null the method should return null");
    }

    /**
     * Supplying a non‑null {@code emptyValue} while the {@code delegateConverter}
     * is {@code null} must result in a {@link NullPointerException} because the
     * wrapper cannot be created without a delegate.
     */
    @Test
    void throwsNpeWhenDelegateIsNullButEmptyValueIsNonNull() {
        assertThrows(NullPointerException.class, () -> Converters.newEmptyValueConverter(null, "DEFAULT"), "Expected NPE when delegate is null but emptyValue is non‑null");
    }

    /**
     * Whitespace strings are **not** considered empty. The wrapper must delegate
     * to the original converter, preserving the whitespace (after any delegate
     * processing such as upper‑casing).
     */
    @Test
    void whitespaceIsNotTreatedAsEmpty() {
        // simple upper‑casing delegate
        Converter<String> delegate = (String v) -> v.toUpperCase();
        String emptyValue = "DEFAULT";
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        String whitespace = "   ";
        assertEquals(whitespace, converter.convert(whitespace), "A whitespace‑only string should be delegated (upper‑casing leaves spaces unchanged)");
    }

    /**
     * Integer converter – empty string should return the configured empty value.
     */
    @Test
    void integerConverterEmptyStringReturnsConfiguredEmptyValue() {
        Converter<Integer> delegate = (String v) -> Integer.valueOf(v);
        Integer emptyValue = 0;
        Converter<Integer> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        assertEquals(0, converter.convert(""), "Empty string must map to the configured empty integer value");
        assertEquals(42, converter.convert("42"), "Non‑empty string must be parsed by the delegate");
    }

    /**
     * Boolean converter – empty string should return the configured empty value.
     */
    @Test
    void booleanConverterEmptyStringReturnsConfiguredEmptyValue() {
        Converter<Boolean> delegate = (String v) -> Boolean.valueOf(v);
        Boolean emptyValue = true;
        Converter<Boolean> converter = Converters.newEmptyValueConverter(delegate, emptyValue);
        assertTrue(converter.convert(""), "Empty string must map to the configured empty Boolean value");
        assertFalse(converter.convert("false"), "Non‑empty string must be delegated to Boolean.valueOf");
    }

    /**
     * UUID converter – empty string should return the configured UUID.
     */
    @Test
    void uuidConverterEmptyStringReturnsConfiguredEmptyValue() {
        Converter<UUID> delegate = (String v) -> UUID.fromString(v);
        UUID emptyUuid = UUID.fromString("00000000-0000-0000-0000-000000000000");
        Converter<UUID> converter = Converters.newEmptyValueConverter(delegate, emptyUuid);
        assertEquals(emptyUuid, converter.convert(""), "Empty string must map to the configured empty UUID");
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        assertEquals(expected, converter.convert("123e4567-e89b-12d3-a456-426655440000"), "Non‑empty UUID string must be delegated to the original converter");
    }

    /**
     * If the delegate throws an exception for a non‑empty input, the wrapper must
     * propagate that exception unchanged.
     */
    @Test
    void delegateExceptionIsPropagated() {
        Converter<String> delegate = (String v) -> {
            throw new IllegalArgumentException("bad");
        };
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, "DEFAULT");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("non-empty"), "Exception from delegate must be propagated");
        assertEquals("bad", ex.getMessage());
    }

    /**
     * When a non‑null empty value is supplied the returned object must be an
     * instance of the internal {@code EmptyValueConverter} wrapper (checked via
     * reflection, as the class is package‑private).
     */
    @Test
    void wrapperIsInstanceOfEmptyValueConverter() {
        Converter<String> delegate = (String v) -> v;
        Converter<String> result = Converters.newEmptyValueConverter(delegate, "X");
        // The wrapper class is package‑private; we verify its simple name contains the expected token.
        String className = result.getClass().getSimpleName();
        assertTrue(className.contains("EmptyValueConverter"), "Returned converter should be an instance of EmptyValueConverter, but was: " + className);
        assertNotSame(delegate, result, "Wrapper must not be the same instance as the delegate");
    }
}
