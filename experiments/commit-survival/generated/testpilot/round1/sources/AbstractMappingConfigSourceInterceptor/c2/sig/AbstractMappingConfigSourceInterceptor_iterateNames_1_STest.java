package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class AbstractMappingConfigSourceInterceptor_iterateNames_1_STest {

    @Test
    public void testIterateNames() {
        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        // Original property names supplied by the context
        List<String> originalNames = Arrays.asList("foo.bar", "baz");
        when(context.iterateNames()).thenReturn(originalNames.iterator());

        // Create a concrete interceptor that maps '.' to '_' in property names
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor() {
            @Override
            protected String mapName(String name) {
                return name.replace('.', '_');
            }
        };

        // Invoke the method under test
        Iterator<String> iterator = interceptor.iterateNames(context);

        // Collect the results
        List<String> mappedNames = new ArrayList<>();
        while (iterator.hasNext()) {
            mappedNames.add(iterator.next());
        }

        // Verify that the names have been correctly mapped
        assertThat(mappedNames, Matchers.contains("foo_bar", "baz"));

        // Verify that the underlying context's iterateNames() was called exactly once
        verify(context, times(1)).iterateNames();
        // No other interactions should have occurred
        verifyNoMoreInteractions(context);
    }
}
