package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SecretKeysConfigSourceInterceptor_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a mock ConfigSourceInterceptorContext that returns a known set
        // of property names.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> allNames = Arrays.asList("public.prop", "secret.key", "another.prop");
        Mockito.when(context.iterateNames()).thenReturn(allNames.iterator());

        // --------------------------------------------------------------------
        // Create the interceptor instance and inject a secret‑key set containing
        // "secret.key".  The field is private, so we use reflection.
        // --------------------------------------------------------------------
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();
        Field secretsField = SecretKeysConfigSourceInterceptor.class.getDeclaredField("secrets");
        secretsField.setAccessible(true);
        Set<String> secretSet = new HashSet<>(Collections.singletonList("secret.key"));
        secretsField.set(interceptor, secretSet);

        // --------------------------------------------------------------------
        // 1) When SecretKeys.isLocked() returns true the interceptor must filter
        //    out the secret names.
        // --------------------------------------------------------------------
        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            Iterator<String> resultIter = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIter.forEachRemaining(result::add);

            // "secret.key" must be removed
            assertThat(result, Matchers.containsInAnyOrder("public.prop", "another.prop"));
            // No secret key should be present
            assertFalse("Result must not contain secret.key", result.contains("secret.key"));
        }

        // --------------------------------------------------------------------
        // 2) When SecretKeys.isLocked() returns false the interceptor must return
        //    the original iterator unchanged.
        // --------------------------------------------------------------------
        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(false);

            Iterator<String> resultIter = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIter.forEachRemaining(result::add);

            // All names must be present and in the original order
            assertEquals(allNames, result);
        }
    }
}
