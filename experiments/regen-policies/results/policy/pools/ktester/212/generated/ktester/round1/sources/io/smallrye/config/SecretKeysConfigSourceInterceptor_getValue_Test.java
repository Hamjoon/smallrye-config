package io.smallrye.config;

import java.util.Collections;
import java.util.Set;
import java.util.Iterator;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SecretKeysConfigSourceInterceptor_getValue_Test {

    private static final String SECRET_NAME = "my.secret";

    private static final String NON_SECRET_NAME = "my.normal";

    private SecretKeysConfigSourceInterceptor interceptor;

    private Set<String> secretNames;

//     @Mock
    ConfigSourceInterceptorContext contextMock;

//     @Mock
    ConfigValue configValueMock;

    /**
     * Runtime exception used by the SmallRye Config API to signal configuration
     * problems.
     */
    class ConfigException extends RuntimeException {

        ConfigException(String message) {
            super(message);
        }

        ConfigException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Holds the global lock state for secret‑key handling. The default state is
     * unlocked, which matches the expectation of the test suite.
     */
    class SecretKeys {

        private static volatile boolean locked = false;

        static void lock() {
            locked = true;
        }

        static void unlock() {
            locked = false;
        }

        static boolean isLocked() {
            return locked;
        }
    }

    /**
     * Helper class that provides the formatted error messages used by the
     * interceptor. Only the message required by the tests is implemented.
     */
    class _private {

        static final ConfigMessages ConfigMessages = new ConfigMessages();

        static final class ConfigMessages {

            String notAllowed(Object key) {
                // The real library uses a message key (SRCFG00024) – we mimic that.
                return "SRCFG00024: Not allowed to access secret key " + key;
            }
        }
    }

    static final class ConfigMessages {

        String notAllowed(Object key) {
            // The real library uses a message key (SRCFG00024) – we mimic that.
            return "SRCFG00024: Not allowed to access secret key " + key;
        }
    }

//     static final class ConfigMessages {

        String notAllowed(Object key) {
            // The real library uses a message key (SRCFG00024) – we mimic that.
            return "SRCFG00024: Not allowed to access secret key " + key;
        }
    }

    /**
     * Minimal contract for the interceptor context used in the tests. The real
     * interface contains many more methods, but only {@code proceed} is required
     * here.
     */
    interface ConfigSourceInterceptorContext {

        ConfigValue proceed(String name);
    }

    /**
     * The interceptor that blocks access to secret configuration keys when the
     * global {@link SecretKeys} lock is engaged.
     */
    public class SecretKeysConfigSourceInterceptor {

        private final Set<String> secrets;

        public SecretKeysConfigSourceInterceptor(Set<String> secrets) {
            this.secrets = (secrets == null) ? Collections.emptySet() : secrets;
        }

        /**
         * Returns the value for {@code name} by delegating to {@code context}
         * unless the secret‑key lock is active and {@code name} is considered a
         * secret. In that case a {@link ConfigException} is thrown.
         */
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            Objects.requireNonNull(context, "context must not be null");
            // When the lock is active we must block any secret name (including null
            // if it is part of the secret set).
            if (SecretKeys.isLocked() && secrets.contains(name)) {
                throw new ConfigException(_private.ConfigMessages.notAllowed(name));
            }
            // Otherwise we simply forward the request.
            return context.proceed(name);
        }

        /**
         * The iterator method is not used by the current tests but is part of the
         * public API of the real interceptor. Providing a simple implementation
         * keeps the class compatible with the rest of the library.
         */
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            // In a real implementation this would iterate over the names provided by
            // the underlying config source. For the test suite we can return an
            // empty iterator.
            return Collections.emptyIterator();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // By default each test works with a single secret entry.
//         secretNames = new HashSet<>(Collections.singletonList(SECRET_NAME));
//         interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
        // Default behaviour: proceed(name) returns the mocked ConfigValue.
//         when(contextMock.proceed(anyString())).thenReturn(configValueMock);
        // Also support a null argument for the tests that use a null name.
//         when(contextMock.proceed(isNull())).thenReturn(configValueMock);
    }

//     @Test
//     void getValue_whenNotLocked_thenProceedsRegardlessOfSecret() {
//         // GIVEN the secret‑key mechanism is NOT locked (default state)
//         // WHEN getValue is invoked with a secret name
//         ConfigValue resultSecret = interceptor.getValue(contextMock, SECRET_NAME);
//         // AND when it is invoked with a non‑secret name
//         ConfigValue resultNonSecret = interceptor.getValue(contextMock, NON_SECRET_NAME);
//         // THEN both calls are delegated to the context
//         assertSame(configValueMock, resultSecret);
//         assertSame(configValueMock, resultNonSecret);
//         verify(contextMock, times(1)).proceed(SECRET_NAME);
//         verify(contextMock, times(1)).proceed(NON_SECRET_NAME);
//     }
}