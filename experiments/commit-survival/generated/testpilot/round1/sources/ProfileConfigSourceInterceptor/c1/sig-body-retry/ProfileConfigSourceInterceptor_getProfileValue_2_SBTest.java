package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getProfileValue_2_SBTest {

    @Test
    public void testGetProfileValue() {
        // Arrange
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        ConfigValue withProfileValue = Mockito.mock(ConfigValue.class);

        // The interceptor will look for profiles "dev" then "test".
        // In the current implementation the profiles are checked in reverse order,
        // i.e. the last profile ("test") is evaluated first.
        // The first profile that yields a non‑null ConfigValue is used.
        Mockito.when(context.proceed("%test.my.prop")).thenReturn(originalValue);
        // withProfile should be called with the matching profile ("test")
        Mockito.when(originalValue.withProfile("test")).thenReturn(withProfileValue);

        ProfileConfigSourceInterceptor interceptor =
                new ProfileConfigSourceInterceptor(Arrays.asList("dev", "test"));

        // Act
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");

        // Assert
        assertNotNull("Result should not be null when a profile matches", result);
        assertSame("Result should be the ConfigValue returned by withProfile()", withProfileValue, result);

        // Verify the order of calls to the context (only the matching profile is queried)
        InOrder inOrder = Mockito.inOrder(context);
        inOrder.verify(context).proceed("%test.my.prop");
        inOrder.verifyNoMoreInteractions();

        // Verify that withProfile was called with the correct profile
        Mockito.verify(originalValue).withProfile("test");
        Mockito.verifyNoMoreInteractions(originalValue);
    }
}
