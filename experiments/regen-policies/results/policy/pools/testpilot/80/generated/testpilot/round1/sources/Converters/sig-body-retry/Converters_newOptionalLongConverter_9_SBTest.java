package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newOptionalLongConverter_9_SBTest {

    @Test
    public void testNewOptionalLongConverter() {
        // Arrange: create a mock delegate converter for Long values
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = mock(Converter.class);
        when(delegate.convert("123")).thenReturn(123L);
        when(delegate.convert("")).thenReturn(null);
        when(delegate.convert(null)).thenReturn(null);

        // Act: obtain the OptionalLong converter
        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // Assert: conversion of a valid number yields a present OptionalLong
        OptionalLong present = optionalLongConverter.convert("123");
        assertTrue("OptionalLong should be present for a valid number", present.isPresent());
        assertEquals("OptionalLong value should match the delegate Long value", 123L, present.getAsLong());

        // Assert: conversion of an empty string yields an empty OptionalLong
        OptionalLong empty = optionalLongConverter.convert("");
        assertFalse("OptionalLong should be empty when delegate returns null", empty.isPresent());

        // Verify that the delegate converter was invoked with the exact same input strings
        verify(delegate).convert("123");
        verify(delegate).convert("");
        // No other interactions should have occurred
        verifyNoMoreInteractions(delegate);
    }
}
