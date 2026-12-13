package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newOptionalIntConverter_8_SBTest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange: create a mock delegate converter for Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        when(delegate.convert("123")).thenReturn(123);
        when(delegate.convert("empty")).thenReturn(null);

        // Act: obtain the OptionalInt converter
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);

        // Assert: conversion of a valid integer string yields a present OptionalInt
        OptionalInt present = optionalIntConverter.convert("123");
        assertTrue("OptionalInt should be present for non‑null delegate result", present.isPresent());
        assertEquals("OptionalInt value should match delegate conversion", 123, present.getAsInt());

        // Assert: conversion where delegate returns null yields an empty OptionalInt
        OptionalInt empty = optionalIntConverter.convert("empty");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());

        // Verify that the delegate converter was invoked with the correct arguments
        verify(delegate).convert("123");
        verify(delegate).convert("empty");
        verifyNoMoreInteractions(delegate);
    }
}
