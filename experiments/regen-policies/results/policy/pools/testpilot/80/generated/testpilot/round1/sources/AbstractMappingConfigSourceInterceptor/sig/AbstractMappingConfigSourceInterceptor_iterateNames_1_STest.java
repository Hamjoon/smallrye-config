package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractMappingConfigSourceInterceptor_iterateNames_1_STest {

    @Test
    public void testIterateNames() {
        // Prepare a list of names that the mocked context will return
        List<String> expectedNames = Arrays.asList("first", "second", "third");

        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        when(context.iterateNames()).thenReturn(expectedNames.iterator());

        // Create a concrete interceptor (the abstract method getValue is not used for iterateNames)
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor() {
            @Override
            public String getValue(String name, ConfigSourceInterceptorContext ctx) {
                // Not relevant for this test
                return null;
            }
        };

        // Invoke the method under test
        Iterator<String> iterator = interceptor.iterateNames(context);

        // Collect the iterator's output
        List<String> actualNames = new ArrayList<>();
        while (iterator.hasNext()) {
            actualNames.add(iterator.next());
        }

        // Verify the iterator produced the expected sequence
        assertEquals("The iterator should return the same names as the underlying context",
                expectedNames, actualNames);

        // Verify that the context's iterateNames method was called exactly once
        verify(context, times(1)).iterateNames();
    }
}
