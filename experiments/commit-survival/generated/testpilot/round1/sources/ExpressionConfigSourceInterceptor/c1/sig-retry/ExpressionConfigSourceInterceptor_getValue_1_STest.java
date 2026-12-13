package io.smallrye.config;

import io.smallrye.config.ExpressionConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests {@link ExpressionConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 *
 * NOTE: The original test referenced {@code ConfigMessages},
 * {@code ConfigSourceInterceptorContext} and {@code ConfigValue} from the
 * MicroProfile Config API, which are not available in the execution
 * environment.  Minimal stub interfaces are provided below so the test can
 * compile and run while preserving the original behaviour.
 */
public class ExpressionConfigSourceInterceptor_getValue_1_STest {

    // -----------------------------------------------------------------------
    // Minimal stubs for the missing MicroProfile Config types
    // -----------------------------------------------------------------------
    /**
     * Stub for {@code org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext}.
     */
    interface ConfigSourceInterceptorContext {
        ConfigValue getValue(String name);
    }

    /**
     * Stub for {@code org.eclipse.microprofile.config.spi.ConfigValue}.
     */
    interface ConfigValue {
        String getName();

        String getValue();

        String getSourceName();

        int getSourceOrdinal();

        String getConfigSourceName();
    }

    // -----------------------------------------------------------------------
    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the outer ConfigValue that contains an expression
        ConfigValue outer = Mockito.mock(ConfigValue.class);
        Mockito.when(outer.getName()).thenReturn("greeting");
        Mockito.when(outer.getValue()).thenReturn("Hello ${name}");
        // keep the other metadata unchanged (source name / ordinal)
        Mockito.when(outer.getSourceName()).thenReturn("test-source");
        Mockito.when(outer.getSourceOrdinal()).thenReturn(100);
        Mockito.when(outer.getConfigSourceName()).thenReturn("test-source");

        // Mock the inner ConfigValue that resolves the expression ${name}
        ConfigValue inner = Mockito.mock(ConfigValue.class);
        Mockito.when(inner.getName()).thenReturn("name");
        Mockito.when(inner.getValue()).thenReturn("World");
        Mockito.when(inner.getSourceName()).thenReturn("test-source");
        Mockito.when(inner.getSourceOrdinal()).thenReturn(100);
        Mockito.when(inner.getConfigSourceName()).thenReturn("test-source");

        // Define the behaviour of the context:
        // - first request for "greeting" returns the outer value
        // - request for the inner property "name" returns the inner value
        Mockito.when(context.getValue("greeting")).thenReturn(outer);
        Mockito.when(context.getValue("name")).thenReturn(inner);

        // The interceptor under test
        ExpressionConfigSourceInterceptor interceptor = new ExpressionConfigSourceInterceptor();

        // ----- Act -----------------------------------------------------------
        ConfigValue result = interceptor.getValue(context, "greeting");

        // ----- Assert --------------------------------------------------------
        assertNotNull("Resulting ConfigValue must not be null", result);
        // The expression should be resolved
        assertEquals("Hello World", result.getValue());
        // Name must stay the same
        assertEquals("greeting", result.getName());
        // Metadata should be propagated from the original value
        assertEquals("test-source", result.getSourceName());
        assertEquals(100, result.getSourceOrdinal());
        assertEquals("test-source", result.getConfigSourceName());

        // Verify that the context was asked for the inner property exactly once
        Mockito.verify(context, Mockito.times(1)).getValue("name");
    }
}
