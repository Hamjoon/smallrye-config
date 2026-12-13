package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Tests the {@link ProfileConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)} method.
 * The test verifies that the interceptor:
 * <ul>
 *   <li>delegates to the supplied {@link ConfigSourceInterceptorContext} to obtain the original names,</li>
 *   <li>applies the {@code activeName} transformation (which, with no active profiles, leaves the name unchanged),</li>
 *   <li>removes duplicate entries by collecting the results into a {@code Set} before returning an {@code Iterator}.</li>
 * </ul>
 */
public class ProfileConfigSourceInterceptor_iterateNames_3_SBTest {

    @Test
    public void testIterateNames() {
        // Mock the context to return an iterator with duplicate property names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> originalNames = Arrays.asList("my.prop", "my.prop", "other.prop");
        Mockito.when(context.iterateNames()).thenReturn(originalNames.iterator());

        // Create the interceptor with no active profiles (empty list)
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());

        // Invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(context);

        // Collect the iterator contents into a list for easier assertion
        List<String> result = new ArrayList<>();
        resultIterator.forEachRemaining(result::add);

        // Verify that duplicates have been removed and the remaining names are exactly the original distinct ones
        assertThat(result, Matchers.containsInAnyOrder("my.prop", "other.prop"));
        // Also verify that the context's iterateNames() method was called exactly once
        Mockito.verify(context, Mockito.times(1)).iterateNames();
    }
}
