package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_getProfileValue_2_STest {

    @Test
    public void testGetProfileValue() throws Exception {
        // -------------------------------------------------
        // Arrange – mock context and a ConfigValue for a profile
        // -------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue devValue = Mockito.mock(ConfigValue.class);
        Mockito.when(devValue.getName()).thenReturn("my.prop%dev");
        Mockito.when(devValue.getValue()).thenReturn("devValue");

        // When the interceptor asks for the profile‑specific name it should receive the mocked value
        Mockito.when(context.proceed("my.prop%dev")).thenReturn(devValue);
        // When the interceptor asks for the plain name it returns null (no base value needed for this test)
        Mockito.when(context.proceed("my.prop")).thenReturn(null);

        // -------------------------------------------------
        // Create the interceptor and inject the active profile "dev"
        // -------------------------------------------------
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor();

        // The interceptor keeps the active profile in a private field called "profile".
        // Use reflection to set it to "dev".
        Field profileField = ProfileConfigSourceInterceptor.class.getDeclaredField("profile");
        profileField.setAccessible(true);
        profileField.set(interceptor, "dev");

        // -------------------------------------------------
        // Act – call the method under test
        // -------------------------------------------------
        ConfigValue result = interceptor.getProfileValue(context, "my.prop");

        // -------------------------------------------------
        // Assert – the profile‑specific value is returned
        // -------------------------------------------------
        assertNotNull("Profile specific ConfigValue should be returned", result);
        assertEquals("devValue", result.getValue());
        assertEquals("my.prop%dev", result.getName());

        // -------------------------------------------------
        // Now verify the behaviour when no profile specific value exists
        // -------------------------------------------------
        // Change the mock to return null for the profile specific lookup
        Mockito.when(context.proceed("my.prop%dev")).thenReturn(null);

        ConfigValue noResult = interceptor.getProfileValue(context, "my.prop");
        assertNull("When no profile specific value exists the method should return null", noResult);
    }
}
