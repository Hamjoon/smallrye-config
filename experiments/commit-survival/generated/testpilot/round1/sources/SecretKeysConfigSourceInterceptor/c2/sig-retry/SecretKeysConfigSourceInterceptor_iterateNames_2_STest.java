package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SecretKeysConfigSourceInterceptor_iterateNames_2_STest {

    @Test
    public void testIterateNames() {
        // Prepare a list of property names that the underlying context will return
        List<String> expectedNames = new ArrayList<>();
        expectedNames.add("app.name");
        expectedNames.add("db.password");
        expectedNames.add("service.secret.key");

        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(mockContext.iterateNames()).thenReturn(expectedNames.iterator());

        // Create the interceptor under test – it requires a Set<String> of secret keys.
        // For this test the actual secret‑key set is irrelevant, so we pass an empty set.
        Set<String> secretKeys = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        // Invoke the method under test
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);

        // Collect the iterator contents
        List<String> actualNames = new ArrayList<>();
        while (resultIterator.hasNext()) {
            actualNames.add(resultIterator.next());
        }

        // Verify that the iterator yields exactly the same elements (order preserved)
        assertThat(actualNames, Matchers.contains("app.name", "db.password", "service.secret.key"));

        // Verify that the underlying context was consulted exactly once
        Mockito.verify(mockContext, Mockito.times(1)).iterateNames();
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
