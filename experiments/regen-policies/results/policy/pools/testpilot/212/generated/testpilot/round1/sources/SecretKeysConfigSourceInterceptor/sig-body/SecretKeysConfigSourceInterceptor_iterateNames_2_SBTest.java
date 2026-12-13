package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SecretKeysConfigSourceInterceptor_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() {
        // ----- data preparation -------------------------------------------------
        Set<String> secretKeys = new HashSet<>(Arrays.asList("secret.password", "secret.key"));
        // the interceptor under test – it expects the secret set in its constructor
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        // a list that contains both secret and non‑secret property names
        List<String> allNames = Arrays.asList(
                "secret.password",
                "regular.prop",
                "secret.key",
                "another.prop"
        );

        // ----- scenario 1 : SecretKeys is locked (secret filtering active) -----
        ConfigSourceInterceptorContext lockedContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(lockedContext.iterateNames()).thenReturn(allNames.iterator());

        try (MockedStatic<SecretKeys> mockedStatic = Mockito.mockStatic(SecretKeys.class)) {
            mockedStatic.when(SecretKeys::isLocked).thenReturn(true);

            Iterator<String> resultIter = interceptor.iterateNames(lockedContext);
            List<String> result = toList(resultIter);

            // only the non‑secret names must be present
            assertThat(result, Matchers.containsInAnyOrder("regular.prop", "another.prop"));
        }

        // ----- scenario 2 : SecretKeys is NOT locked (no filtering) ------------
        ConfigSourceInterceptorContext unlockedContext = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(unlockedContext.iterateNames()).thenReturn(allNames.iterator());

        try (MockedStatic<SecretKeys> mockedStatic = Mockito.mockStatic(SecretKeys.class)) {
            mockedStatic.when(SecretKeys::isLocked).thenReturn(false);

            Iterator<String> resultIter = interceptor.iterateNames(unlockedContext);
            List<String> result = toList(resultIter);

            // the iterator must return the original collection unchanged
            assertThat(result, Matchers.containsInAnyOrder(
                    "secret.password",
                    "regular.prop",
                    "secret.key",
                    "another.prop"));
        }
    }

    // -------------------------------------------------------------------------
    private static List<String> toList(Iterator<String> iterator) {
        return iterator == null ? List.of() :
                java.util.stream.StreamSupport.stream(
                        java.util.Spliterators.spliteratorUnknownSize(iterator, 0), false)
                        .collect(Collectors.toList());
    }
}
