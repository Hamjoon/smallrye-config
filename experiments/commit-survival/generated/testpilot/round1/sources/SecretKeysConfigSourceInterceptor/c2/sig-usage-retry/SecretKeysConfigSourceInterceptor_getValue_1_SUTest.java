package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // Arrange
        String secretName = "my.secret.password";
        String secretValue = "mySuperSecret";

        // Mock the ConfigValue that would be returned by the downstream interceptor/context
        ConfigValue downstreamValue = Mockito.mock(ConfigValue.class);
        Mockito.when(downstreamValue.getName()).thenReturn(secretName);
        Mockito.when(downstreamValue.getValue()).thenReturn(secretValue);
        Mockito.when(downstreamValue.getRawValue()).thenReturn(secretValue);
        Mockito.when(downstreamValue.getSourceName()).thenReturn("mock-source");
        Mockito.when(downstreamValue.getSourceOrdinal()).thenReturn(100);

        // Mock the interceptor context to return the downstream ConfigValue
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(context.proceed(secretName)).thenReturn(downstreamValue);

        // The interceptor under test – it needs the set of secret keys
        Set<String> secretKeys = Collections.singleton(secretName);
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        // Act – secret property
        ConfigValue result = interceptor.getValue(context, secretName);

        // Assert – secret values must be masked
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("ConfigValue name must be unchanged", secretName, result.getName());
        assertEquals("Secret values must be masked", "******", result.getValue());

        // -----------------------------------------------------------------
        // Non‑secret property should be passed through unchanged
        String normalName = "app.name";
        ConfigValue normalDownstream = Mockito.mock(ConfigValue.class);
        Mockito.when(normalDownstream.getName()).thenReturn(normalName);
        Mockito.when(normalDownstream.getValue()).thenReturn("myApp");
        Mockito.when(normalDownstream.getRawValue()).thenReturn("myApp");
        Mockito.when(normalDownstream.getSourceName()).thenReturn("mock-source");
        Mockito.when(normalDownstream.getSourceOrdinal()).thenReturn(100);
        Mockito.when(context.proceed(normalName)).thenReturn(normalDownstream);

        ConfigValue normalResult = interceptor.getValue(context, normalName);
        assertNotNull("Resulting ConfigValue for normal property must not be null", normalResult);
        assertEquals("Normal property name must be unchanged", normalName, normalResult.getName());
        assertEquals("Normal property value must be unchanged", "myApp", normalResult.getValue());
    }
}
