package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import org.mockito.Mockito;

public class SecretKeysConfigSourceInterceptor_iterateNames_2_STest {

    @Test
    public void testIterateNames() {
        // Arrange: a mock ConfigSourceInterceptorContext that returns a known iterator of names
        List<String> expectedNames = List.of("my.prop", "my.secret", "another.prop");
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(mockContext.iterateNames()).thenReturn(expectedNames.iterator());

        // SecretKeysConfigSourceInterceptor requires a Set<String> of secret keys in its constructor.
        // For this test the actual set content does not affect the behavior of iterateNames,
        // so we can provide any set (including an empty one or a set containing a sample key).
        Set<String> secretKeys = Set.of("my.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        // Act: invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);

        // Collect the iterator contents for easy comparison
        List<String> actualNames = new ArrayList<>();
        resultIterator.forEachRemaining(actualNames::add);

        // Assert: the iterator should contain exactly the names supplied by the context
        assertEquals("Iterated names should match those provided by the context",
                     expectedNames, actualNames);

        // Verify that the interceptor delegated to the context exactly once
        Mockito.verify(mockContext, Mockito.times(1)).iterateNames();
    }
}
