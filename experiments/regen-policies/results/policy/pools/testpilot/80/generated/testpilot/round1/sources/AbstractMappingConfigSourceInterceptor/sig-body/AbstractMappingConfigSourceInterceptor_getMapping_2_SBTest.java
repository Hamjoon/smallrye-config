package io.smallrye.config;

import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code getMapping()} method of {@link AbstractMappingConfigSourceInterceptor}.
 */
public class AbstractMappingConfigSourceInterceptor_getMapping_2_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractMappingConfigSourceInterceptor}
     * used only for exercising the protected {@code getMapping()} method.
     */
    static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {
        TestInterceptor(ConfigSourceInterceptor next, Function<String, String> mapping) {
            super(next, mapping);
        }

        @Override
        public String getValue(ConfigSourceInterceptorContext context, String name) {
            // For the purpose of this test we do not need any real delegation logic.
            return null;
        }

        @Override
        public int getPriority() {
            // Arbitrary priority for the test.
            return 0;
        }
    }

    @Test
    public void testGetMapping() {
        // Arrange: a distinct mapping function we can recognise.
        Function<String, String> mapping = s -> "mapped-" + s;

        // Act: create the interceptor and retrieve the mapping via the protected method.
        TestInterceptor interceptor = new TestInterceptor(null, mapping);
        Function<String, String> retrieved = interceptor.getMapping();

        // Assert: the retrieved function is the same instance we supplied.
        assertSame("The mapping function returned by getMapping() should be the same instance passed to the constructor",
                mapping, retrieved);

        // Additionally verify that the function behaves as expected.
        assertEquals("mapped-foo", retrieved.apply("foo"));
    }
}
