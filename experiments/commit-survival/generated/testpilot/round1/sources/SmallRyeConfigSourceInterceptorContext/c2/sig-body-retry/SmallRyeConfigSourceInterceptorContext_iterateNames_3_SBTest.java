package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#iterateNames()}.
 */
public class SmallRyeConfigSourceInterceptorContext_iterateNames_3_SBTest {

    @Test
    public void testIterateNames() {
        // Arrange: create mocks for the interceptor, the next context and the config
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext next = Mockito.mock(ConfigSourceInterceptorContext.class);
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // Prepare a deterministic iterator to be returned by the mock interceptor
        List<String> expectedNames = Arrays.asList("alpha", "beta", "gamma");
        Iterator<String> expectedIterator = expectedNames.iterator();

        // Stub the interceptor to return the prepared iterator when iterateNames is called
        Mockito.when(interceptor.iterateNames(next)).thenReturn(expectedIterator);

        // Create the context under test – note the additional SmallRyeConfig argument
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act: invoke the method under test
        Iterator<String> actualIterator = context.iterateNames();

        // Assert: the returned iterator is exactly the one supplied by the interceptor
        assertSame("iterateNames should return the iterator supplied by the interceptor",
                expectedIterator, actualIterator);

        // Verify that the interceptor was called exactly once with the correct next context
        Mockito.verify(interceptor, Mockito.times(1)).iterateNames(next);
        Mockito.verifyNoMoreInteractions(interceptor);
        Mockito.verifyNoInteractions(next);
    }
}
