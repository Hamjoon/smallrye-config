package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Iterator;

/**
 * Test for {@link SmallRyeConfigSourceInterceptorContext#iterateNames()}.
 */
public class SmallRyeConfigSourceInterceptorContext_iterateNames_3_SBTest {

    @Test
    public void testIterateNames() {
        // Arrange: mock the interceptor, the next context and the config instance
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext next = Mockito.mock(ConfigSourceInterceptorContext.class);
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // The iterator that the interceptor should return
        Iterator<String> expectedIterator = Collections.singletonList("my.prop").iterator();

        // Stub the interceptor to return the expected iterator when called with the next context
        Mockito.when(interceptor.iterateNames(next)).thenReturn(expectedIterator);

        // Create the context under test (package‑private constructor is accessible because the test is in the same package)
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act: invoke the method under test
        Iterator<String> actualIterator = context.iterateNames();

        // Assert: the iterator returned is the one supplied by the interceptor
        assertSame("The iterator returned by iterateNames() should be the one from the interceptor",
                expectedIterator, actualIterator);

        // Additionally verify the iterator's contents
        assertTrue("Iterator should have at least one element", actualIterator.hasNext());
        assertEquals("Iterator element should match the stubbed value", "my.prop", actualIterator.next());
        assertFalse("Iterator should be exhausted after one element", actualIterator.hasNext());

        // Verify that the interceptor was called exactly once with the correct next context
        Mockito.verify(interceptor, Mockito.times(1)).iterateNames(next);
        Mockito.verifyNoMoreInteractions(interceptor);
    }
}
