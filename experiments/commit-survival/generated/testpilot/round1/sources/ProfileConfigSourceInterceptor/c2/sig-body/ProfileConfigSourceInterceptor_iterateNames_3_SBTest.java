package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class ProfileConfigSourceInterceptor_iterateNames_3_SBTest {

    @Test
    public void testIterateNames() {
        // ----- arrange -------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext to return a known iterator
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        List<String> suppliedNames = Arrays.asList("my.prop", "my.prop", "other.prop");
        when(context.iterateNames()).thenReturn(suppliedNames.iterator());

        // Create the interceptor with **no** active profiles so that activeName()
        // simply returns the original name (i.e. no transformation)
        ProfileConfigSourceInterceptor interceptor =
                new ProfileConfigSourceInterceptor(Collections.emptyList());

        // ----- act -----------------------------------------------------------
        Iterator<String> resultIterator = interceptor.iterateNames(context);
        // Collect the iterator contents into a list for easier assertion
        List<String> result = Arrays.asList(resultIterator.next(), resultIterator.next());

        // ----- assert --------------------------------------------------------
        // Because the interceptor stores names in a Set, duplicate entries are removed.
        // The order is not guaranteed, so we use a Hamcrest matcher that ignores order.
        assertThat(result, containsInAnyOrder("my.prop", "other.prop"));
    }
}
