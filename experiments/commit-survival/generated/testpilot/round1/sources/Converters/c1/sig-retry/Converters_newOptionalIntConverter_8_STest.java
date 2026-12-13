package io.smallrye.config;

import io.smallrye.config.Converter; // corrected import
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_newOptionalIntConverter_8_STest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange: create a mock delegate converter for Integer values
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert(null)).thenReturn(null);
        Mockito.when(delegate.convert("bad")).thenThrow(new IllegalArgumentException("Invalid integer"));

        // Act: obtain the OptionalInt converter from Converters
        Converter<OptionalInt> optionalConverter = Converters.newOptionalIntConverter(delegate);

        // Assert: normal conversion yields a present OptionalInt with the correct value
        OptionalInt present = optionalConverter.convert("42");
        assertTrue(present.isPresent());
        assertEquals(42, present.getAsInt());

        // Assert: conversion of a null source yields an empty OptionalInt
        OptionalInt empty = optionalConverter.convert(null);
        assertFalse(empty.isPresent());

        // Assert: delegate exceptions are propagated unchanged
        try {
            optionalConverter.convert("bad");
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid integer"));
        }

        // Verify that the delegate was invoked with the expected arguments
        Mockito.verify(delegate).convert("42");
        Mockito.verify(delegate).convert(null);
        Mockito.verify(delegate).convert("bad");
    }
}
