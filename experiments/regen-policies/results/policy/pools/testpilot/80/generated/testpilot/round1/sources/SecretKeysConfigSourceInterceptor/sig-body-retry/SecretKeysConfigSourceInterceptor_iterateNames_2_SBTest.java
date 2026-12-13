package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SecretKeysConfigSourceInterceptor_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext to return a known set of property names
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> allNames = Arrays.asList("db.password", "app.name", "secret.key");
        Mockito.when(context.iterateNames()).thenReturn(allNames.iterator());

        // Create the interceptor instance with a secret‑keys set
        Set<String> secretKeys = new HashSet<>(Arrays.asList("db.password", "secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        // ----- Act & Assert when SecretKeys is locked -------------------------
        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            Iterator<String> filteredIter = interceptor.iterateNames(context);
            List<String> filtered = new ArrayList<>();
            filteredIter.forEachRemaining(filtered::add);

            // Only non‑secret names should be present
            assertThat(filtered, Matchers.containsInAnyOrder("app.name"));
        }

        // ----- Act & Assert when SecretKeys is NOT locked ---------------------
        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(false);

            Iterator<String> unfilteredIter = interceptor.iterateNames(context);
            List<String> unfiltered = new ArrayList<>();
            unfilteredIter.forEachRemaining(unfiltered::add);

            // All names should be returned unchanged
            assertThat(unfiltered, Matchers.containsInAnyOrder("db.password", "app.name", "secret.key"));
        }
    }
}
