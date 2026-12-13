package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#iterateNames(ConfigSourceInterceptorContext)}.
 */
public class SecretKeysConfigSourceInterceptor_iterateNames_2_SBTest {

    @Test
    public void testIterateNames() {
        // -----------------------------------------------------------------
        // 1. When SecretKeys is NOT locked the interceptor must return the
        //    original iterator unchanged.
        // -----------------------------------------------------------------
        // make sure the static lock flag is cleared
        SecretKeys.unlock();               // unlock if previously locked
        SecretKeys.clear();                // remove any previously registered secrets

        // mock the context
        ConfigSourceInterceptorContext ctxUnlocked = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> originalNames = Arrays.asList("alpha", "beta", "gamma");
        Mockito.when(ctxUnlocked.iterateNames()).thenReturn(originalNames.iterator());

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        Iterator<String> resultIter = interceptor.iterateNames(ctxUnlocked);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);

        // the result must be exactly the same as the original list
        assertThat("When unlocked the iterator should be unchanged", result, Matchers.contains("alpha", "beta", "gamma"));

        // -----------------------------------------------------------------
        // 2. When SecretKeys IS locked the interceptor must filter out any
        //    name that is registered as a secret.
        // -----------------------------------------------------------------
        // register a secret and lock the static state
        SecretKeys.addSecret("beta");      // mark "beta" as a secret
        SecretKeys.lock();                 // now the interceptor will filter

        // mock a *different* context to avoid interference with the previous stub
        ConfigSourceInterceptorContext ctxLocked = Mockito.mock(ConfigSourceInterceptorContext.class);
        List<String> namesWithSecret = Arrays.asList("alpha", "beta", "delta");
        Mockito.when(ctxLocked.iterateNames()).thenReturn(namesWithSecret.iterator());

        Iterator<String> filteredIter = interceptor.iterateNames(ctxLocked);
        List<String> filtered = new ArrayList<>();
        filteredIter.forEachRemaining(filtered::add);

        // "beta" must have been removed
        assertThat("When locked the secret name must be filtered out", filtered, Matchers.contains("alpha", "delta"));
        // ensure no other names were removed
        assertEquals("Only one element should have been filtered", 2, filtered.size());

        // -----------------------------------------------------------------
        // Clean‑up: unlock and clear static state so other tests are not affected.
        // -----------------------------------------------------------------
        SecretKeys.unlock();
        SecretKeys.clear();
    }
}
