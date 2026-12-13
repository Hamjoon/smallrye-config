package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ProfileConfigSourceInterceptor_iterateNames_3_STest {

    @Test
    public void testIterateNames() {
        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);

        // Prepare a known iterator of property names
        List<String> originalNames = Arrays.asList("my.prop.one", "my.prop.two");
        Iterator<String> originalIterator = originalNames.iterator();

        // Configure the mock to return the prepared iterator
        when(context.iterateNames()).thenReturn(originalIterator);

        // Create the interceptor (no profile set, so it should delegate directly)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

        // Invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(context);

        // Collect the results
        List<String> result = new ArrayList<>();
        resultIterator.forEachRemaining(result::add);

        // Verify that the iterator returned the same elements in the same order
        assertEquals("The iterator should return the original property names unchanged",
                originalNames, result);

        // Verify that the context's iterateNames method was called exactly once
        verify(context, times(1)).iterateNames();
    }
}
