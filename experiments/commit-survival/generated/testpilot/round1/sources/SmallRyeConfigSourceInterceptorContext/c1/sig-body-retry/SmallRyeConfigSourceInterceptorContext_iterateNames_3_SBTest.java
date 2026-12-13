package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Tests that {@link SmallRyeConfigSourceInterceptorContext#iterateNames()} correctly delegates to the
 * underlying {@link ConfigSourceInterceptor} and returns the iterator supplied by it.
 */
public class SmallRyeConfigSourceInterceptorContext_iterateNames_3_SBTest {

    @Test
    public void testIterateNames() {
        // Arrange: mock the interceptor, the next context and the config
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext next = Mockito.mock(ConfigSourceInterceptorContext.class);
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // Prepare a deterministic iterator that the interceptor will return
        List<String> expectedNames = Arrays.asList("alpha", "beta", "gamma");
        Iterator<String> expectedIterator = expectedNames.iterator();

        // Stub the interceptor to return the prepared iterator when iterateNames is called
        Mockito.when(interceptor.iterateNames(next)).thenReturn(expectedIterator);

        // Create the SmallRyeConfigSourceInterceptorContext under test
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act: invoke the method under test
        Iterator<String> actualIterator = context.iterateNames();

        // Collect the iterator contents for assertion
        List<String> actualNames = new ArrayList<>();
        actualIterator.forEachRemaining(actualNames::add);

        // Assert: the iterator returned the expected sequence of names
        assertThat(actualNames, Matchers.contains("alpha", "beta", "gamma"));

        // Verify that the interceptor's iterateNames method was called exactly once with the correct argument
        Mockito.verify(interceptor, Mockito.times(1)).iterateNames(next);
        Mockito.verifyNoMoreInteractions(interceptor);
    }
}
