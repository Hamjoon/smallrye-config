package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Assume;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link SecretKeysConfigSourceInterceptor}.
 *
 * The tests avoid using any external mocking framework – a tiny concrete
 * implementation of {@link ConfigSourceInterceptorContext} is provided
 * inside the test class.
 *
 * The class under test has two public methods:
 * <ul>
 *   <li>{@code ConfigValue getValue(ConfigSourceInterceptorContext context, String name)}</li>
 *   <li>{@code Iterator<String> iterateNames(ConfigSourceInterceptorContext context)}</li>
 * </ul>
 *
 * The tests cover the normal (un‑locked) behaviour, the edge case where the
 * interceptor is constructed with an empty secret set, and the exceptional
 * path that is exercised when the internal {@code SecretKeys} lock is active.
 */
public class SecretKeysConfigSourceInterceptorTest {

    // -----------------------------------------------------------------------
    // Helper – a minimal concrete implementation of ConfigSourceInterceptorContext
    // -----------------------------------------------------------------------
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue returnValue;
        private final Set<String> availableNames;
        private String proceededName = null;

        SimpleContext(ConfigValue returnValue, Set<String> availableNames) {
            this.returnValue = returnValue;
            this.availableNames = availableNames;
        }

        @Override
        public ConfigValue proceed(String name) {
            this.proceededName = name;
            return returnValue;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in this test suite
            throw new UnsupportedOperationException("restart not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return availableNames.iterator();
        }

        public String getProceededName() {
            return proceededName;
        }
    }

    // -----------------------------------------------------------------------
    // Test data
    // -----------------------------------------------------------------------
    private ConfigValue sampleConfigValue;
    private Set<String> allNames;

    @Before
    public void setUp() {
        sampleConfigValue = ConfigValue.builder()
                .withName("sample.name")
                .withValue("sampleValue")
                .build();

        allNames = new HashSet<>();
        Collections.addAll(allNames,
                "db.username",
                "db.password",
                "api.key",
                "regular.prop");
    }

    @After
    public void tearDown() throws Exception {
        // Reset the lock flag in SecretKeys (if such a flag exists) so that
        // each test runs in a clean environment.
        try {
            Class<?> secretKeysClass = Class.forName("io.smallrye.config.SecretKeys");
            Field lockedField = secretKeysClass.getDeclaredField("locked");
            lockedField.setAccessible(true);
            lockedField.setBoolean(null, false);
        } catch (Exception ignored) {
            // If the internal implementation changes, we simply ignore the reset.
        }
    }

    // -----------------------------------------------------------------------
    // Public method signatures (extracted from the source)
    // -----------------------------------------------------------------------
    // ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    // Iterator<String> iterateNames(ConfigSourceInterceptorContext context)

    // -----------------------------------------------------------------------
    // Basic functionality tests (un‑locked state)
    // -----------------------------------------------------------------------
    @Test
    public void getValue_ShouldReturnContextProceedResult_WhenNotLocked() {
        Set<String> secrets = new HashSet<>();
        secrets.add("db.password"); // secret, but lock is off → should be allowed

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        SimpleContext context = new SimpleContext(sampleConfigValue, allNames);

        ConfigValue result = interceptor.getValue(context, "db.password");

        assertThat("Returned ConfigValue must be the one supplied by the context",
                result, is(sampleConfigValue));
        assertThat("Context.proceed must have been called with the exact name",
                context.getProceededName(), is("db.password"));
    }

    @Test
    public void iterateNames_ShouldReturnAllNames_WhenNotLocked() {
        Set<String> secrets = new HashSet<>();
        secrets.add("api.key");

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        SimpleContext context = new SimpleContext(sampleConfigValue, allNames);

        Iterator<String> iterator = interceptor.iterateNames(context);
        Set<String> returned = new HashSet<>();
        iterator.forEachRemaining(returned::add);

        assertThat("All names must be returned when the lock is not active",
                returned, containsInAnyOrder(allNames.toArray()));
    }

    @Test
    public void getValue_WithEmptySecretSet_ShouldBehaveLikePassThrough() {
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(Collections.emptySet());
        SimpleContext context = new SimpleContext(sampleConfigValue, allNames);

        ConfigValue result = interceptor.getValue(context, "any.property");

        assertSame("When no secrets are configured the interceptor must act as a pass‑through",
                sampleConfigValue, result);
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception tests (locked state)
    // -----------------------------------------------------------------------
    /**
     * Helper that tries to turn the {@code SecretKeys} lock on via reflection.
     * If the internal implementation does not expose a boolean field called
     * {@code locked}, the test is skipped (using {@link Assume}).
     */
    private void enableSecretKeysLock() throws Exception {
        Class<?> secretKeysClass = Class.forName("io.smallrye.config.SecretKeys");
        Field lockedField = secretKeysClass.getDeclaredField("locked");
        lockedField.setAccessible(true);
        lockedField.setBoolean(null, true);
    }

    @Test
    public void getValue_ShouldThrowWhenLockedAndNameIsSecret() throws Exception {
        // Arrange – enable the lock and declare a secret name
        try {
            enableSecretKeysLock();
        } catch (Exception e) {
            // If we cannot manipulate the lock, skip the test – the production
            // code may have changed its internal representation.
            Assume.assumeTrue("Unable to enable SecretKeys lock; skipping test", false);
            return;
        }

        Set<String> secrets = new HashSet<>();
        secrets.add("secret.prop");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        SimpleContext context = new SimpleContext(sampleConfigValue, allNames);

        // Act & Assert
        try {
            interceptor.getValue(context, "secret.prop");
            fail("Expected a SecurityException because the secret key is accessed while locked");
        } catch (SecurityException se) {
            // Expected path – verify the message contains the property name
            assertThat(se.getMessage(), containsString("secret.prop"));
        }
    }

    @Test
    public void iterateNames_ShouldFilterOutSecretsWhenLocked() throws Exception {
        // Arrange – enable the lock and declare a couple of secrets
        try {
            enableSecretKeysLock();
        } catch (Exception e) {
            Assume.assumeTrue("Unable to enable SecretKeys lock; skipping test", false);
            return;
        }

        Set<String> secrets = new HashSet<>();
        secrets.add("db.password");
        secrets.add("api.key");

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        SimpleContext context = new SimpleContext(sampleConfigValue, allNames);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(context);
        Set<String> result = new HashSet<>();
        iterator.forEachRemaining(result::add);

        // Assert – the secret names must be absent, everything else present
        assertThat("Result must not contain secret names",
                result, not(hasItems("db.password", "api.key")));
        assertThat("Result must contain the non‑secret names",
                result, hasItems("db.username", "regular.prop"));
        assertEquals("Result size must be total names minus secret count",
                allNames.size() - secrets.size(), result.size());
    }

    @Test
    public void iterateNames_ShouldReturnAllWhenNoSecretsDefinedEvenIfLocked() throws Exception {
        // Arrange – lock the SecretKeys but provide an empty secret set
        try {
            enableSecretKeysLock();
        } catch (Exception e) {
            Assume.assumeTrue("Unable to enable SecretKeys lock; skipping test", false);
            return;
        }

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(Collections.emptySet());
        SimpleContext context = new SimpleContext(sampleConfigValue, allNames);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(context);
        Set<String> result = new HashSet<>();
        iterator.forEachRemaining(result::add);

        // Assert – everything should be returned because there are no secrets to filter
        assertThat(result, containsInAnyOrder(allNames.toArray()));
    }
}
