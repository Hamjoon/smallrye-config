package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple test implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private final Iterator<String> namesIterator;

        SimpleContext(ConfigValue valueToReturn, Iterator<String> namesIterator) {
            this.valueToReturn = valueToReturn;
            this.namesIterator = namesIterator;
        }

        @Override
        public ConfigValue proceed(String name) {
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the interceptor – simple delegate to proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return namesIterator;
        }
    }

    /** Helper to flip the lock state of {@link SecretKeys}. */
    private static void setSecretKeysLocked(boolean locked) throws Exception {
        // The actual implementation of SecretKeys is not part of the supplied source.
        // Most SmallRye versions keep a private static volatile boolean field named "locked".
        // We use reflection to modify it for test purposes.
        Class<?> secretKeysClass = Class.forName("io.smallrye.config.SecretKeys");
        Field lockedField = null;
        for (Field f : secretKeysClass.getDeclaredFields()) {
            if (f.getType() == boolean.class && (f.getName().equalsIgnoreCase("locked") || f.getName().equalsIgnoreCase("isLocked"))) {
                lockedField = f;
                break;
            }
        }
        if (lockedField == null) {
            throw new IllegalStateException("Unable to locate lock flag in SecretKeys");
        }
        lockedField.setAccessible(true);
        lockedField.setBoolean(null, locked);
    }

    @Before
    public void unlockSecretKeys() throws Exception {
        setSecretKeysLocked(false);
    }

    @After
    public void cleanUp() throws Exception {
        setSecretKeysLocked(false);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getValue(...)                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void getValue_UnlockedAndNotSecret_ReturnsProceededValue() throws Exception {
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        ConfigValue mockedValue = mock(ConfigValue.class);
        SimpleContext ctx = new SimpleContext(mockedValue, Collections.emptyIterator());

        ConfigValue result = interceptor.getValue(ctx, "regular.property");

        assertSame("When not locked, interceptor must delegate directly to context", mockedValue, result);
    }

    @Test
    public void getValue_LockedAndSecretName_ThrowsSecurityException() throws Exception {
        setSecretKeysLocked(true);
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        ConfigValue mockedValue = mock(ConfigValue.class);
        SimpleContext ctx = new SimpleContext(mockedValue, Collections.emptyIterator());

        try {
            interceptor.getValue(ctx, "my.secret");
            fail("Expected SecurityException because secret key is locked");
        } catch (SecurityException e) {
            // Verify that the message comes from ConfigMessages.msg.notAllowed(...)
            // (the exact message text is not part of the public contract)
            assertThat(e.getMessage(), notNullValue());
        }
    }

    @Test
    public void getValue_LockedAndNonSecret_ReturnsProceededValue() throws Exception {
        setSecretKeysLocked(true);
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        ConfigValue mockedValue = mock(ConfigValue.class);
        SimpleContext ctx = new SimpleContext(mockedValue, Collections.emptyIterator());

        ConfigValue result = interceptor.getValue(ctx, "regular.property");

        assertSame("When locked but name is not a secret, interceptor must delegate", mockedValue, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for iterateNames(...)                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void iterateNames_Unlocked_ReturnsOriginalIterator() throws Exception {
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.one"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> names = Arrays.asList("a", "b", "c");
        SimpleContext ctx = new SimpleContext(mock(ConfigValue.class), names.iterator());

        Iterator<String> resultIter = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);

        assertEquals("When not locked, iterator should be unchanged", names, result);
    }

    @Test
    public void iterateNames_EmptySecretSet_Locked_ReturnsOriginalIterator() throws Exception {
        setSecretKeysLocked(true);
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> names = Arrays.asList("x", "y");
        SimpleContext ctx = new SimpleContext(mock(ConfigValue.class), names.iterator());

        Iterator<String> resultIter = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);

        assertEquals("With empty secret set, iterator must be unchanged even when locked", names, result);
    }

    @Test
    public void iterateNames_LockedFiltersSecretNames() throws Exception {
        setSecretKeysLocked(true);
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.one", "secret.two"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> originalNames = Arrays.asList("secret.one", "normal.one", "secret.two", "normal.two");
        SimpleContext ctx = new SimpleContext(mock(ConfigValue.class), originalNames.iterator());

        Iterator<String> filteredIter = interceptor.iterateNames(ctx);
        List<String> filtered = new ArrayList<>();
        filteredIter.forEachRemaining(filtered::add);

        List<String> expected = Arrays.asList("normal.one", "normal.two");
        assertEquals("When locked, secret names must be filtered out", expected, filtered);
    }

    @Test
    public void iterateNames_LockedWithAllSecrets_ReturnsEmptyIterator() throws Exception {
        setSecretKeysLocked(true);
        Set<String> secretSet = new HashSet<>(Arrays.asList("s1", "s2"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> originalNames = Arrays.asList("s1", "s2");
        SimpleContext ctx = new SimpleContext(mock(ConfigValue.class), originalNames.iterator());

        Iterator<String> filteredIter = interceptor.iterateNames(ctx);
        assertFalse("Iterator should be empty when all names are secret", filteredIter.hasNext());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case validations                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_NullSecretSet_AllowsNullPointerExceptionLater() {
        // The class does not guard against null; passing null will cause NPE when used.
        try {
            new SecretKeysConfigSourceInterceptor(null);
            // If construction succeeds, the subsequent call should NPE.
            SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(null);
            ConfigValue mockedValue = mock(ConfigValue.class);
            SimpleContext ctx = new SimpleContext(mockedValue, Collections.emptyIterator());

            interceptor.getValue(ctx, "any");
            fail("Expected NullPointerException because secret set is null");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }

    @Test
    public void getValue_NullContext_ThrowsNullPointerException() {
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        try {
            interceptor.getValue(null, "any");
            fail("Expected NullPointerException when context is null");
        } catch (NullPointerException expected) {
            // Expected
        }
    }

    @Test
    public void iterateNames_NullContext_ThrowsNullPointerException() {
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        try {
            interceptor.iterateNames(null);
            fail("Expected NullPointerException when context is null");
        } catch (NullPointerException expected) {
            // Expected
        }
    }
}
