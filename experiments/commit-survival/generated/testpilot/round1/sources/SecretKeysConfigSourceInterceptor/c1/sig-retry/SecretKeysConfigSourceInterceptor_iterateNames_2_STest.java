package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.Collections;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SecretKeysConfigSourceInterceptor_iterateNames_2_STest {

    @Test
    public void testIterateNames() {
        // Arrange: create a mock context that returns a known iterator of names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> names = Arrays.asList("app.name", "db.password", "service.url");
        Iterator<String> underlyingIterator = names.iterator();
        Mockito.when(context.iterateNames()).thenReturn(underlyingIterator);

        // The interceptor requires a Set<String> of secret keys; an empty set is sufficient for this test
        Set<String> secretKeys = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        // Act: invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(context);

        // Assert: the iterator should produce the same sequence of names as the underlying iterator
        assertNotNull("Result iterator must not be null", resultIterator);
        // Collect results for easier assertion
        List<String> resultList = Arrays.asList(resultIterator.next(), resultIterator.next(), resultIterator.next());
        assertThat("Result list should contain exactly the original names in order",
                resultList, contains("app.name", "db.password", "service.url"));

        // Verify that the context's iterateNames method was called exactly once
        Mockito.verify(context, Mockito.times(1)).iterateNames();
    }
}
