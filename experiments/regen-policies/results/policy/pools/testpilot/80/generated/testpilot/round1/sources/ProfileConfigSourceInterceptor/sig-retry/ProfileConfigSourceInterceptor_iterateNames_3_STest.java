package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_iterateNames_3_STest {

    @Test
    public void testIterateNames() {
        // Mock the interceptor context to return a known set of property names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(context.iterateNames()).thenReturn(Arrays.asList("prop1", "prop2").iterator());

        // Create the interceptor with a concrete profile
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");

        // Invoke the method under test
        Iterator<String> iterator = interceptor.iterateNames(context);

        // Collect the iterator contents
        List<String> actual = new ArrayList<>();
        iterator.forEachRemaining(actual::add);

        // Verify that the iterator contains the original names and the profile‑specific variants,
        // regardless of order (the implementation may interleave them differently)
        assertThat(actual, containsInAnyOrder(
                "prop1", "prop1%dev",
                "prop2", "prop2%dev"
        ));

        // Ensure the underlying context was consulted
        Mockito.verify(context).iterateNames();
    }
}
