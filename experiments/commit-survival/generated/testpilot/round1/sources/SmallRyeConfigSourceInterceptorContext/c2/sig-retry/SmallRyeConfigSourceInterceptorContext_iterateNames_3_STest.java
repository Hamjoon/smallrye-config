package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor; // corrected import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class SmallRyeConfigSourceInterceptorContext_iterateNames_3_STest {

    @Test
    public void testIterateNames() {
        // ----- arrange -------------------------------------------------------
        // Mock two ConfigSource instances with distinct property sets
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        Map<String, String> props1 = new LinkedHashMap<>();
        props1.put("alpha", "1");
        props1.put("beta", "2");
        Mockito.when(source1.getProperties()).thenReturn(props1);
        Mockito.when(source1.getName()).thenReturn("source1");

        ConfigSource source2 = Mockito.mock(ConfigSource.class);
        Map<String, String> props2 = new LinkedHashMap<>();
        props2.put("gamma", "3");
        Mockito.when(source2.getProperties()).thenReturn(props2);
        Mockito.when(source2.getName()).thenReturn("source2");

        // No interceptors for this simple test
        List<ConfigSourceInterceptor> interceptors = Collections.emptyList();

        // Build the interceptor context with the two sources
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(Arrays.asList(source1, source2), interceptors);

        // ----- act -----------------------------------------------------------
        Iterator<String> nameIter = context.iterateNames();

        // Collect the iterator contents into a list for easier assertions
        List<String> names = new ArrayList<>();
        nameIter.forEachRemaining(names::add);

        // ----- assert ---------------------------------------------------------
        // The iterator should contain all property names from both sources,
        // preserving the order of the sources (source1 first, then source2)
        List<String> expected = Arrays.asList("alpha", "beta", "gamma");
        assertThat(names, Matchers.contains(expected.toArray()));
    }
}
