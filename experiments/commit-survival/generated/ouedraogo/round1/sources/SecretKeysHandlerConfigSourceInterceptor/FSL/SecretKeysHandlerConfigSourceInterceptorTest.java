package io.smallrye.config;

import io.smallrye.config.SecretKeysHandlerConfigSourceInterceptor;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link SecretKeysHandlerConfigSourceInterceptor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when the interceptor is disabled.</li>
 *   <li>Behaviour when the interceptor is enabled and the value is decoded by a regular (eager) handler.</li>
 *   <li>Edge‑cases such as null {@link ConfigValue}, null secret value, and missing expression handler.</li>
 *   <li>Lazy handler resolution (the lazy branch is exercised via a real {@code LazySecretKeysHandler}).</li>
 *   <li>Missing handler handling – the {@code ConfigMessages.msg} static field is overridden with a test implementation.</li>
 * </ul>
 */
public class SecretKeysHandlerConfigSourceInterceptorTest {

    /** Simple eager handler that prefixes the decoded value with {@code "decoded-"} */
    private static class PrefixHandler implements SecretKeysHandler {
        private final String name;

        PrefixHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return "decoded-" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation used by the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleContext(Map<String, ConfigValue> initial) {
            if (initial != null) {
                values.putAll(initial);
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /** Helper to build a {@link ConfigValue} with the fields we need for the tests. */
    private static ConfigValue buildConfigValue(String name, String value, String handler) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value);
        if (handler != null) {
            builder = builder.withExtendedExpressionHandler(handler);
        }
        return builder.build();
    }

    /**
     * Override {@code ConfigMessages.msg} with a lightweight implementation that only
     * supplies {@code secretKeyHandlerNotFound}. This allows us to test the “handler not
     * found” path without pulling in the full SmallRye implementation.
     */
    static {
        try {
            Field msgField = ConfigMessages.class.getDeclaredField("msg");
            msgField.setAccessible(true);
            msgField.set(null, new ConfigMessages() {
                @Override public IllegalArgumentException secretKeyHandlerNotFound(String handler) {
                    return new IllegalArgumentException("Secret key handler not found: " + handler);
                }
                // All other methods throw UnsupportedOperationException – they are never used in this test.
                @Override public IllegalStateException fileNotFound(String fileName) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException failedToLoadConfig(Throwable throwable) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException failedCharacterConversion(String value) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException singleTypeConverter(String className) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException notArrayType(String arrayType) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException valueNotMatchPattern(java.util.regex.Pattern pattern, String value) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException lessThanMinimumValue(Object minimum, String value) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException lessThanEqualToMinimumValue(Object minimum, String value) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException greaterThanMaximumValue(Object maximum, String value) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException greaterThanEqualToMaximumValue(Object maximum, String value) { throw new UnsupportedOperationException(); }
                @Override public java.io.InvalidObjectException unknownConverterId(int id) { throw new UnsupportedOperationException(); }
                @Override public java.util.NoSuchElementException expandingElementNotFound(String key, String valueName) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException unableToAddConverter(Converter<?> converter) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException noRegisteredConverter(Class<?> type) { throw new UnsupportedOperationException(); }
                @Override public String propertyNotFound(String name) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException noConfigForClassloader() { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException configIsNull() { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException configAlreadyRegistered() { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException malformedEncoding() { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException constructorConverterFailure(Throwable cause) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException staticMethodConverterFailure(Throwable cause) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException classConverterNotFound(Throwable cause, String className) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException unknownHost(Throwable cause, String host) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException unknownArrayType() { throw new UnsupportedOperationException(); }
                @Override public SecurityException notAllowed(String name) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException expressionExpansionTooDepth(String name) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException malformedUUID(Throwable cause, String malformedUUID) { throw new UnsupportedOperationException(); }
                @Override public java.util.NoSuchElementException mappingNotFound(String className) { throw new UnsupportedOperationException(); }
                @Override public java.util.NoSuchElementException mappingPrefixNotFound(String className, String prefix) { throw new UnsupportedOperationException(); }
                @Override public NumberFormatException integerExpected(String value) { throw new UnsupportedOperationException(); }
                @Override public NumberFormatException longExpected(String value) { throw new UnsupportedOperationException(); }
                @Override public NumberFormatException doubleExpected(String value) { throw new UnsupportedOperationException(); }
                @Override public NumberFormatException floatExpected(String value) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException schemeNotSupported(String scheme) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException uriSyntaxInvalid(Throwable cause, String uri) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException failedToLoadResource(Throwable cause, String location) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException getTypeNotSupportedForUnwrapping(Class<?> type) { throw new UnsupportedOperationException(); }
                @Override public NullPointerException converterNullValue() { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException noRawType(java.lang.reflect.Type type) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException converterException(Throwable converterException, String configProperty, String configValue, String causeMessage) { throw new UnsupportedOperationException(); }
                @Override public java.util.NoSuchElementException propertyEmptyString(String configPropertyName, String converter) { throw new UnsupportedOperationException(); }
                @Override public java.util.NoSuchElementException converterReturnedNull(String configPropertyName, String configValue, String converter) { throw new UnsupportedOperationException(); }
                @Override public java.util.NoSuchElementException valueNotMatchMapFormat(String value) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException mappingAnnotationNotSupportedInClass(Class<?> type) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException propertiesAnnotationNotSupportedInInterface(Class<?> type) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException classIsNotAMapping(Class<?> type) { throw new UnsupportedOperationException(); }
                @Override public java.util.NoSuchElementException secretKeyHandlerNotFound(String handler) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException ambiguousMapping(String path, String amb1, String amb2) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException explicitNameInUnnamed(String name, String key) { throw new UnsupportedOperationException(); }
                @Override public IllegalArgumentException cannotConvertEnum(String value, Class<?> enumType, String values) { throw new UnsupportedOperationException(); }
                @Override public IllegalStateException propertyDoesNotMapToAnyRoot(String name, String location) { throw new UnsupportedOperationException(); }
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void disabledInterceptorShouldReturnOriginalValue() {
        // Arrange
        SecretKeysHandler handler = new PrefixHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(false, Collections.singletonList(handler));

        ConfigValue original = buildConfigValue("my.prop", "secretValue", "myHandler");
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – the returned value must be the same instance and unchanged
        assertSame("When disabled the interceptor must return the original ConfigValue instance",
                original, result);
        assertEquals("secretValue", result.getValue());
    }

    @Test
    public void enabledInterceptorDecodesValueUsingEagerHandler() {
        // Arrange
        SecretKeysHandler handler = new PrefixHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = buildConfigValue("my.prop", "mySecret", "myHandler");
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – a new ConfigValue is produced with the decoded value
        assertNotSame("A new ConfigValue should be created when decoding occurs", original, result);
        assertEquals("decoded-mySecret", result.getValue());
        assertEquals(original.getName(), result.getName());
    }

    @Test
    public void enabledInterceptorReturnsNullWhenConfigValueIsNull() {
        // Arrange
        SecretKeysHandler handler = new PrefixHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        SimpleContext context = new SimpleContext(Collections.emptyMap());

        // Act
        ConfigValue result = interceptor.getValue(context, "missing.prop");

        // Assert
        assertNull(result);
    }

    @Test
    public void enabledInterceptorLeavesValueUntouchedWhenSecretIsNull() {
        // Arrange
        SecretKeysHandler handler = new PrefixHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = buildConfigValue("my.prop", null, "myHandler");
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – because the secret value is null the interceptor must return the original object
        assertSame(original, result);
        assertNull(result.getValue());
    }

    @Test
    public void enabledInterceptorLeavesValueUntouchedWhenNoExtendedHandlerDefined() {
        // Arrange
        SecretKeysHandler handler = new PrefixHandler("myHandler");
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(handler));

        ConfigValue original = buildConfigValue("my.prop", "plainValue", null);
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – no handler name → no decoding → same instance
        assertSame(original, result);
        assertEquals("plainValue", result.getValue());
    }

    @Test
    public void enabledInterceptorThrowsWhenHandlerIsMissing() {
        // Arrange
        // No handlers are supplied to the interceptor
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.emptyList());

        ConfigValue original = buildConfigValue("my.prop", "secret", "missingHandler");
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act & Assert
        try {
            interceptor.getValue(context, "my.prop");
            fail("Expected IllegalArgumentException because the handler cannot be found");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("missingHandler"));
        }
    }

    /**
     * Test the lazy‑handler branch.  We create a dummy {@code LazySecretKeysHandler}
     * that returns a concrete eager handler when {@code get(...)} is invoked.
     */
    @Test
    public void enabledInterceptorResolvesLazyHandlerAndDecodes() {
        // Arrange – a real LazySecretKeysHandler needs a SecretKeysHandlerFactory.
        // The library supplies a public constructor that takes a factory instance.
        // For the purpose of this test we can supply a minimal factory implementation.
        SecretKeysHandlerFactory dummyFactory = new SecretKeysHandlerFactory() {
            // The real factory has many methods but they are not used by LazySecretKeysHandler#get.
            // An empty implementation is sufficient.
        };

        // Create a LazySecretKeysHandler that will, on demand, return a PrefixHandler named "lazy".
        SecretKeysHandlerFactory.LazySecretKeysHandler lazyHandler =
                new SecretKeysHandlerFactory.LazySecretKeysHandler(dummyFactory) {
                    @Override
                    public SecretKeysHandler get(ConfigSourceContext configSourceContext) {
                        // Return a simple eager handler that decodes by prefixing "lazy-".
                        return new SecretKeysHandler() {
                            @Override
                            public String decode(String secret) {
                                return "lazy-" + secret;
                            }

                            @Override
                            public String getName() {
                                return "lazy";
                            }
                        };
                    }

                    @Override
                    public String decode(String secret) {
                        // This method is never called because the interceptor resolves the lazy handler first.
                        return secret;
                    }

                    @Override
                    public String getName() {
                        return "lazy";
                    }
                };

        // Interceptor with the lazy handler registered under the name "lazy".
        SecretKeysHandlerConfigSourceInterceptor interceptor =
                new SecretKeysHandlerConfigSourceInterceptor(true, Collections.singletonList(lazyHandler));

        ConfigValue original = buildConfigValue("my.prop", "theSecret", "lazy");
        SimpleContext context = new SimpleContext(Collections.singletonMap("my.prop", original));

        // Act
        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Assert – the lazy handler should have been resolved and applied.
        assertNotSame(original, result);
        assertEquals("lazy-theSecret", result.getValue());
        assertEquals(original.getName(), result.getName());
    }
}
