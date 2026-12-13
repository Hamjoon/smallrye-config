package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ProfileConfigSourceInterceptor_iterateNames_3_STest {

    @Test
    public void testIterateNames() {
        // Arrange: mock the interceptor context to return a known iterator
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> expectedNames = Arrays.asList("my.prop", "my.other.prop");
        Iterator<String> baseIterator = expectedNames.iterator();
        Mockito.when(context.iterateNames()).thenReturn(baseIterator);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

        // Act: invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(context);

        // Assert: the iterator is not null and yields the expected elements
        assertNotNull("Result iterator should not be null", resultIterator);
        List<String> actualNames = new ArrayList<>();
        resultIterator.forEachRemaining(actualNames::add);
        assertEquals("Iterator should return the same names as the underlying context",
                     expectedNames, actualNames);

        // Verify that the context's iterateNames method was called exactly once
        Mockito.verify(context, Mockito.times(1)).iterateNames();
    }
}
