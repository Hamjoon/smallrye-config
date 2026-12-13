package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SecretKeysConfigSourceInterceptor_iterateNames_2_STest {

    @Test
    public void testIterateNames() {
        // Arrange: mock the interceptor context to return a known iterator of property names
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> expectedNames = Arrays.asList("first.prop", "second.prop", "third.prop");
        Mockito.when(mockContext.iterateNames()).thenReturn(expectedNames.iterator());

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // Act: invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);

        // Collect the iterator contents for easy assertion
        List<String> actualNames = new ArrayList<>();
        resultIterator.forEachRemaining(actualNames::add);

        // Assert: the iterator should contain exactly the names supplied by the context
        assertThat("Iterator should return the same property names as the delegate context",
                actualNames, Matchers.contains(expectedNames.toArray()));

        // Verify that the delegate method was called exactly once
        Mockito.verify(mockContext, Mockito.times(1)).iterateNames();
    }
}
