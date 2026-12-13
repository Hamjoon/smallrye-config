package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import org.mockito.Mockito;

/**
 * Tests for {@link RelocateConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class RelocateConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // ------------------------------------------------------------
        // Arrange – set up a relocation map: "old.prop" → "new.prop"
        // ------------------------------------------------------------
        Map<String, String> relocations = new HashMap<>();
        relocations.put("old.prop", "new.prop");

        // The interceptor under test
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        // Mock the interceptor context that will be asked for the relocated name
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // A mock ConfigValue that should be returned for the relocated property
        ConfigValue relocatedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(relocatedValue.getName()).thenReturn("new.prop");
        Mockito.when(relocatedValue.getValue()).thenReturn("theValue");

        // Define the behaviour of the mocked context – interceptors use `proceed`
        Mockito.when(context.proceed("new.prop")).thenReturn(relocatedValue);
        Mockito.when(context.proceed("unmapped.prop")).thenReturn(null);

        // ------------------------------------------------------------
        // Act – request a value for a property that is relocated
        // ------------------------------------------------------------
        ConfigValue resultRelocated = interceptor.getValue(context, "old.prop");

        // ------------------------------------------------------------
        // Assert – the interceptor should have delegated to the relocated name
        // ------------------------------------------------------------
        assertSame(
                "The interceptor must return the ConfigValue obtained for the relocated name",
                relocatedValue,
                resultRelocated);

        // ------------------------------------------------------------
        // Act – request a value for a property that has no relocation entry
        // ------------------------------------------------------------
        ConfigValue resultUnmapped = interceptor.getValue(context, "unmapped.prop");

        // ------------------------------------------------------------
        // Assert – the interceptor should return null when no relocation exists
        // ------------------------------------------------------------
        assertNull(
                "When no relocation is defined the interceptor should return null",
                resultUnmapped);
    }
}
