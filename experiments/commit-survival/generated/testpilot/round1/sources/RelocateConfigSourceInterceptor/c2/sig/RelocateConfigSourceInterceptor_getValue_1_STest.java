package io.smallrye.config;

import io.smallrye.config.RelocateConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class RelocateConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // Arrange – create a mock context and a RelocateConfigSourceInterceptor with a single relocation
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Map<String, String> relocations = Collections.singletonMap("old.key", "new.key");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(relocations);

        // Mock ConfigValue instances that the context will return
        ConfigValue relocatedValue = Mockito.mock(ConfigValue.class);
        ConfigValue otherValue = Mockito.mock(ConfigValue.class);

        // Define the behaviour of the mocked context
        Mockito.when(context.proceed("new.key")).thenReturn(relocatedValue);
        Mockito.when(context.proceed("other.key")).thenReturn(otherValue);

        // Act – request a value that is relocated
        ConfigValue resultRelocated = interceptor.getValue(context, "old.key");
        // Assert – the interceptor should have delegated to the relocated name and returned the same ConfigValue
        assertSame("Relocated key should return the value from the new key", relocatedValue, resultRelocated);

        // Act – request a value that is not relocated
        ConfigValue resultOther = interceptor.getValue(context, "other.key");
        // Assert – the interceptor should delegate unchanged and return the value supplied by the context
        assertSame("Non‑relocated key should be passed through unchanged", otherValue, resultOther);
    }
}
