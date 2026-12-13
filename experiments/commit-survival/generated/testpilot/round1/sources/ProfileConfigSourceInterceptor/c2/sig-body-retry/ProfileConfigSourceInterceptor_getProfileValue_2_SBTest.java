package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#getProfileValue(ConfigSourceInterceptorContext, String)}.
 */
public class ProfileConfigSourceInterceptor_getProfileValue_2_SBTest {

    @Test
    public void testGetProfileValue() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a ProfileConfigSourceInterceptor with a known profile order
        // --------------------------------------------------------------------
        // The interceptor does not have a no‑arg constructor; use the List‑based one.
        List<String> dummy = new ArrayList<>();
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(dummy);

        // The interceptor keeps its profiles in a private field called "profiles".
        // Use reflection to inject a deterministic list: ["dev", "test"].
        Field profilesField = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        profilesField.set(interceptor, Arrays.asList("dev", "test"));

        // --------------------------------------------------------------------
        // Scenario 1: the second profile yields a ConfigValue
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx1 = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue cv = Mockito.mock(ConfigValue.class);

        // dev profile does not provide a value
        Mockito.when(ctx1.proceed("%dev.my.prop")).thenReturn(null);
        // test profile provides a value
        Mockito.when(ctx1.proceed("%test.my.prop")).thenReturn(cv);
        // withProfile should return the same (or a new) ConfigValue – we simply return the mock
        Mockito.when(cv.withProfile("test")).thenReturn(cv);

        ConfigValue result1 = interceptor.getProfileValue(ctx1, "my.prop");
        assertSame("Expected the ConfigValue returned by the matching profile", cv, result1);

        // --------------------------------------------------------------------
        // Scenario 2: no profile provides a ConfigValue (method should return null)
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx2 = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx2.proceed("%dev.my.prop")).thenReturn(null);
        Mockito.when(ctx2.proceed("%test.my.prop")).thenReturn(null);

        ConfigValue result2 = interceptor.getProfileValue(ctx2, "my.prop");
        assertNull("When no profile matches, the method must return null", result2);
    }
}
