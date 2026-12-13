package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import io.smallrye.config.ConfigSourceInterceptor;   // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#iterateNames()}.
 */
public class SmallRyeConfigSourceInterceptorContext_iterateNames_3_STest {

    @Test
    public void testIterateNames() {
        // Prepare a mock ConfigSource that returns a known set of property names
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Set<String> names = new HashSet<>();
        Collections.addAll(names, "alpha", "beta", "gamma");
        Mockito.when(mockSource.getPropertyNames()).thenReturn(names);

        // No interceptors – the context should simply delegate to the ConfigSource
        List<ConfigSourceInterceptor> emptyInterceptors = Collections.emptyList();

        // Create the context (the constructor is package‑private, but the test lives in the same package)
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(emptyInterceptors, mockSource, 0);

        // Invoke iterateNames and collect the results
        Iterator<String> iterator = context.iterateNames();
        assertNotNull("Iterator must not be null", iterator);

        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Verify that the iterator returned exactly the names supplied by the ConfigSource
        assertThat("Returned names should match the source names (order not significant)",
                result, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Verify that the ConfigSource's getPropertyNames() was called exactly once
        Mockito.verify(mockSource, Mockito.times(1)).getPropertyNames();
    }
}
