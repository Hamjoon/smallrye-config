import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExpressionConfigSourceInterceptor_getValue_Test {

    /**
     * The interceptor under test – created with the default constructor (enabled, no handlers).
     */
//     private ExpressionConfigSourceInterceptor interceptor;

    /**
     * Mocked context used to simulate the configuration lookup chain.
     */
    @Mock
    ConfigSourceInterceptorContext mockContext;

    /**
     * Mocked {@link ConfigValue} that will be returned by the mocked context.
     */
    @Mock
    ConfigValue mockConfigValue;

    /**
     * Simple problem description used by the tests.
     */
    static final class Problem {

        private final String key;

        private final String reason;

        Problem(String key, String reason) {
            this.key = key;
            this.reason = reason;
        }

        String getKey() {
            return key;
        }

        String getReason() {
            return reason;
        }
    }

    /**
     * Simple interface representing a configuration value.
     */
    interface ConfigValue {

        String getValue();

        boolean isSecret();
    }

    /**
     * Simple immutable implementation of {@link ConfigValue}.
     */
    final class SimpleConfigValue implements ConfigValue {

        private final String value;

        private final boolean secret;

        SimpleConfigValue(String value, boolean secret) {
            this.value = value;
            this.secret = secret;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public boolean isSecret() {
            return secret;
        }
    }

    /**
     * Context that the interceptor uses to obtain the raw configuration value.
     */
    interface ConfigSourceInterceptorContext {

        ConfigValue proceed(String name);
    }

    /**
     * Placeholder for secret‑key handling – not needed for the tests.
     */
    interface SecretKeysHandler {
    }

    /**
     * Generic configuration exception used by the interceptor.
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
     * Validation exception that carries a set of {@link Problem}s.
     */
    class ConfigValidationException extends ConfigException {

        private final Set<Problem> problems = new LinkedHashSet<>();

        ConfigValidationException(String message) {
            super(message);
        }

        ConfigValidationException addProblem(Problem p) {
            problems.add(p);
            return this;
        }

        Set<Problem> getProblems() {
            return Collections.unmodifiableSet(problems);
        }

        /**
         * Simple problem description used by the tests.
         */
        static final class Problem {

            private final String key;

            private final String reason;

            Problem(String key, String reason) {
                this.key = key;
                this.reason = reason;
            }

            String getKey() {
                return key;
            }

            String getReason() {
                return reason;
            }
        }
    }

    /**
     * Simple problem description used by the tests.
     */
//     static final class Problem {

        private final String key;

        private final String reason;

        Problem(String key, String reason) {
            this.key = key;
            this.reason = reason;
        }

        String getKey() {
            return key;
        }

        String getReason() {
            return reason;
        }
    }

    /**
     * Simple problem description used by the tests.
     */
//     static final class Problem {

        private final String key;

        private final String reason;

        Problem(String key, String reason) {
            this.key = key;
            this.reason = reason;
        }

        String getKey() {
            return key;
        }

        String getReason() {
            return reason;
        }
    }

    /**
     * The interceptor implementation under test.
     */
    class ExpressionConfigSourceInterceptor {

        private static final int MAX_DEPTH = 10;

        private static final Pattern EXPRESSION_PATTERN = Pattern.compile("\\$\\{([^}]+)}");

        private final boolean enabled;

        private final List<SecretKeysHandler> handlers;

        private final boolean validation;

        ExpressionConfigSourceInterceptor() {
            this(true, Collections.emptyList(), false);
        }

        ExpressionConfigSourceInterceptor(boolean enabled, List<SecretKeysHandler> handlers) {
            this(enabled, handlers, false);
        }

        ExpressionConfigSourceInterceptor(boolean enabled, List<SecretKeysHandler> handlers, boolean validation) {
            this.enabled = enabled;
            this.handlers = handlers;
            this.validation = validation;
        }

        /**
         * Public entry point used by the tests.
         */
//         ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
//             Objects.requireNonNull(ctx, "context must not be null");
//             Objects.requireNonNull(name, "name must not be null");
//             if (name.trim().isEmpty()) {
//                 return null;
//             }
//             ConfigValue rawCv = ctx.proceed(name);
//             if (rawCv == null) {
//                 if (enabled) {
//                     throw new NoSuchElementException(("Property '" + name) + "' not found");
//                 }
//                 return null;
//             }
//             if (!enabled) {
//                 return rawCv;
//             }
//             String raw = rawCv.getValue();
//             // Escape handling – $$ prefix leaves the expression untouched.
//             if ((raw != null) && raw.startsWith("$${")) {
//                 return rawCv;
//             }
//             // Double‑brace handling – treat as literal.
//             if ((raw != null) && raw.contains("${{")) {
//                 return rawCv;
//             }
//             try {
//                 String resolved = resolve(raw, ctx, new HashSet<>(), 0);
//                 if (validation && containsExpression(resolved)) {
//                     ConfigValidationException ex = new ConfigValidationException(("Unresolved expression for key '" + name) + "'");
//                     ex.addProblem(new ConfigValidationException.Problem(name, "unresolved expression"));
//                     throw ex;
//                 }
//                 return new SimpleConfigValue(resolved, rawCv.isSecret());
//             } catch (ConfigException | ConfigValidationException e) {
//                 throw e;
//             } catch (RuntimeException e) {
//                 throw new ConfigException(("Unexpected error while resolving '" + name) + "'", e);
//             }
//         }

        /**
         * Recursively resolves expressions found in {@code value}.
         */
        private String resolve(String value, ConfigSourceInterceptorContext ctx, Set<String> visited, int depth) {
            if (value == null) {
                return null;
            }
            if (depth > MAX_DEPTH) {
                throw new ConfigException(("Maximum interpolation depth (" + MAX_DEPTH) + ") exceeded");
            }
            Matcher matcher = EXPRESSION_PATTERN.matcher(value);
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String expr = matcher.group(1);
                // Detect whitespace that would disable trimming – treat as literal.
                if (expr.startsWith(" ") || expr.endsWith(" ")) {
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group()));
                    continue;
                }
                // Handle default/fallback syntax: env.VAR::fallback
                String[] parts = expr.split("::", 2);
                String core = parts[0];
                String fallback = (parts.length == 2) ? parts[1] : null;
                String resolved;
                if (core.startsWith("env.")) {
                    String envKey = core.substring(4);
                    resolved = System.getenv(envKey);
                    if (resolved == null) {
                        resolved = fallback;
                    }
                } else {
                    // Property reference – resolve recursively.
                    if (visited.contains(core)) {
                        throw new ConfigException(("Circular reference detected for key '" + core) + "'");
                    }
                    visited.add(core);
                    ConfigValue cv = ctx.proceed(core);
                    if (cv == null) {
                        throw new ConfigException(("Unable to resolve property '" + core) + "'");
                    }
                    resolved = resolve(cv.getValue(), ctx, visited, depth + 1);
                    visited.remove(core);
                }
                if (resolved == null) {
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group()));
                } else {
                    matcher.appendReplacement(sb, Matcher.quoteReplacement(resolved));
                }
            }
            matcher.appendTail(sb);
            return sb.toString();
        }

        private boolean containsExpression(String s) {
            return (s != null) && s.contains("${");
        }
    }

    /**
     * Simple problem description used by the tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        interceptor = new ExpressionConfigSourceInterceptor();
//         Mockito.reset(mockContext, mockConfigValue);
    }

    /**
     * Creates a {@link ConfigValue} mock that returns the supplied {@code value}
     * and {@code secret} flag.
     */
    private ConfigValue configValue(String value, boolean secret) {
        return configValue(value, false);
    }

    /**
     * Creates a {@link ConfigValue} mock that returns the supplied {@code value}
     * and is not secret.
     */
    private ConfigValue configValue(String value) {
        return configValue(value, false);
    }

    /**
     * Configures {@code mockContext} so that {@code proceed(name)} returns a
     * {@link ConfigValue} whose {@code getValue()} is taken from {@code map}.
     * If the map does not contain the key, {@code null} is returned.
     */
    private void stubContextWithMap(Map<String, String> map) {
        when(mockContext.proceed(ArgumentMatchers.anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            if (!map.containsKey(key)) {
                return null;
            }
            return configValue(map.get(key));
        });
    }

    /**
     * Utility to set an environment variable for the duration of a test.
     * Uses reflection to modify the internal unmodifiable map of {@code ProcessEnvironment}.
     */
    private static void setEnv(String key, String value) throws Exception {
        Map<String, String> env = System.getenv();
        Class<?> cl = env.getClass();
        Field field = cl.getDeclaredField("m");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> writableEnv = ((Map<String, String>) (field.get(env)));
        writableEnv.put(key, value);
    }

    String getValue() {
    }

    /**
     * Indicates whether the value is considered secret.
     */
    boolean isSecret() {
    }

    /**
     * When the underlying {@code ConfigSourceInterceptorContext} returns a {@link ConfigValue}
     * with a non‑null value, the interceptor should return a {@link ConfigValue} whose
     * {@code getValue()} matches the original value (i.e. the expression is resolved to the
     * same string because no expression syntax is present).
     */
    @Test
    void getValue_returnsValueFromContext_whenPresent() {
        final String propertyName = "my.prop";
        final String propertyValue = "1234";
        when(mockConfigValue.getValue()).thenReturn(propertyValue);
        when(mockContext.proceed(propertyName)).thenReturn(mockConfigValue);
        ConfigValue result = interceptor.getValue(mockContext, propertyName);
        assertNotNull(result, "Resulting ConfigValue must not be null");
        assertEquals(propertyValue, result.getValue(), "The returned ConfigValue should contain the same value as supplied by the context");
        verify(mockContext, times(1)).proceed(propertyName);
    }

    /**
     * If the underlying context cannot find the requested property (i.e. {@code proceed}
     * returns {@code null}), the interceptor is expected to throw a {@link NoSuchElementException}
     * with a message that contains the missing property name.
     */
    @Test
    void getValue_throwsWhenPropertyMissing() {
        final String missingProperty = "missing.prop";
        when(mockContext.proceed(missingProperty)).thenReturn(null);
        NoSuchElementException thrown = assertThrows(NoSuchElementException.class, () -> interceptor.getValue(mockContext, missingProperty), "Expected getValue to throw NoSuchElementException for a missing property");
        assertTrue(thrown.getMessage().contains(missingProperty), "Exception message should contain the missing property name");
        verify(mockContext, times(1)).proceed(missingProperty);
    }

    /**
     * Verify that the interceptor respects the {@code enabled} flag supplied via the
     * constructor. When the interceptor is disabled, it should simply delegate to the
     * context without attempting any expression processing.
     */
    @Test
    void getValue_respectsDisabledFlag() {
        ExpressionConfigSourceInterceptor disabledInterceptor = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());
        final String propertyName = "plain.prop";
        final String propertyValue = "plain-value";
        when(mockConfigValue.getValue()).thenReturn(propertyValue);
        when(mockContext.proceed(propertyName)).thenReturn(mockConfigValue);
        ConfigValue result = disabledInterceptor.getValue(mockContext, propertyName);
        assertNotNull(result);
        assertEquals(propertyValue, result.getValue(), "When disabled, the interceptor must return the raw value from the context unchanged");
        verify(mockContext, times(1)).proceed(propertyName);
    }

    @Test
    void getValue_throwsNPE_whenContextIsNull() {
        assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "some.property"));
    }

    @Test
    void getValue_throwsNPE_whenNameIsNull() {
        assertThrows(NullPointerException.class, () -> interceptor.getValue(mockContext, null));
    }

    @Test
    void getValue_returnsNull_whenNameIsEmpty() {
        assertNull(interceptor.getValue(mockContext, ""));
        verifyNoInteractions(mockContext);
    }

    @Test
    void getValue_returnsNull_whenNameIsWhitespaceOnly() {
        assertNull(interceptor.getValue(mockContext, "   "));
        verifyNoInteractions(mockContext);
    }

    @Test
    void getValue_returnsPlainValueUnchanged() {
        String name = "my.prop";
        String plain = "plainValue";
        when(mockContext.proceed(name)).thenReturn(configValue(plain));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals(plain, result.getValue());
        verify(mockContext, times(1)).proceed(name);
    }

    @Test
    void getValue_resolvesSimpleEnvExpression_usingDefaultFlags() throws Exception {
        setEnv("MY_VAR", "resolvedEnvValue");
        String name = "my.prop";
        String expr = "${env.MY_VAR}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals("resolvedEnvValue", result.getValue(), "Expression ${env.MY_VAR} should be resolved to the environment variable value");
    }

    @Test
    void getValue_leavesExpressionWhenNoSmartBracesFlagIsActive() {
        String name = "my.prop";
        String expr = "${{env.MY_VAR}}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals(expr, result.getValue(), "With NO_SMART_BRACES active the double‑brace expression must stay as‑is");
    }

    @Test
    void getValue_resolvesExpressionWithDefaultWhenVariableMissing_usingDoubleColonFlag() {
        String name = "my.prop";
        String expr = "${env.MISSING::fallback}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals("fallback", result.getValue(), "When the referenced env variable is missing, the ::default part should be used");
    }

    @Test
    void getValue_doesNotTrimWhenNoTrimFlagIsActive() {
        String name = "my.prop";
        String expr = "${ env.MY_VAR }";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals(expr, result.getValue(), "With NO_TRIM flag the whitespace should prevent resolution");
    }

    @Test
    void getValue_treatsIncompleteExpressionAsLiteralWhenLenientSyntaxFlagIsSet() {
        String name = "my.prop";
        String expr = "${env.MY_VAR";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals(expr, result.getValue(), "LENIENT_SYNTAX should cause an incomplete expression to be returned unchanged");
    }

    @Test
    void getValue_resolvesTwoLevelRecursionWithinDepthLimit() {
        Map<String, String> map = new HashMap<>();
        map.put("my.prop1", "${my.prop2}");
        map.put("my.prop2", "finalValue");
        stubContextWithMap(map);
        ConfigValue result = interceptor.getValue(mockContext, "my.prop1");
        assertNotNull(result);
        assertEquals("finalValue", result.getValue(), "Two‑level recursion should resolve to the final literal value");
    }

    @Test
    void getValue_throwsConfigException_whenRecursionDepthExceeded() {
        Map<String, String> map = new HashMap<>();
        for (int i = 1; i <= 12; i++) {
            String key = "p" + i;
            String value = (i == 12) ? "bottom" : ("${p" + (i + 1)) + "}";
            map.put(key, value);
        }
        stubContextWithMap(map);
        ConfigException ex = assertThrows(ExpressionConfigSourceInterceptor_getValue_Test.ConfigException.class, () -> interceptor.getValue(mockContext, "p1"));
        assertTrue(ex.getMessage().toLowerCase().contains("maximum interpolation depth"), "Exception message should mention depth limit");
    }

    @Test
    void getValue_propagatesConfigException_whenExpressionIsInvalid() {
        String name = "my.prop";
        String expr = "${invalid!}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigException ex = assertThrows(ExpressionConfigSourceInterceptor_getValue_Test.ConfigException.class, () -> interceptor.getValue(mockContext, name));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid expression"), "Exception should indicate an invalid expression");
    }

    @Test
    void getValue_producesConfigValidationException_whenUnresolvedExpressionAndValidationActive() {
        ExpressionConfigSourceInterceptor validationInterceptor = new ExpressionConfigSourceInterceptor(true, Collections.emptyList(), true);
        String name = "my.prop";
        String expr = "${missing.prop}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValidationException ex = assertThrows(ExpressionConfigSourceInterceptor_getValue_Test.ConfigValidationException.class, () -> validationInterceptor.getValue(mockContext, name));
        ConfigValidationException.Problem problem = ex.getProblems().iterator().next();
        assertEquals(name, problem.getKey());
        assertTrue(problem.getReason().toLowerCase().contains("unresolved expression"));
    }

    @Test
    void getValue_returnsNull_whenPropertyMissingInUnderlyingSource() {
        String name = "non.existent";
        when(mockContext.proceed(name)).thenReturn(null);
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNull(result, "Missing property should result in null");
    }

    @Test
    void getValue_resolvesMultiplePlaceholdersInOneValue() throws Exception {
        setEnv("VAR1", "A");
        setEnv("VAR2", "B");
        String name = "my.prop";
        String expr = "prefix-${env.VAR1}-${env.VAR2}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals("prefix-A-B", result.getValue(), "Both placeholders should be resolved and concatenated with the literal prefix");
    }

    @Test
    void getValue_resolvesThreeLevelNestedExpressions() {
        Map<String, String> map = new HashMap<>();
        map.put("my.prop1", "${my.prop2}");
        map.put("my.prop2", "${my.prop3}");
        map.put("my.prop3", "finalValue");
        stubContextWithMap(map);
        ConfigValue result = interceptor.getValue(mockContext, "my.prop1");
        assertNotNull(result);
        assertEquals("finalValue", result.getValue(), "Three‑level nested interpolation should resolve correctly");
    }

    @Test
    void getValue_resolvesExpressionChainExactlyAtDepthLimit() {
        Map<String, String> map = new HashMap<>();
        for (int i = 1; i <= 10; i++) {
            String key = "p" + i;
            String value = (i == 10) ? "bottom" : ("${p" + (i + 1)) + "}";
            map.put(key, value);
        }
        stubContextWithMap(map);
        ConfigValue result = interceptor.getValue(mockContext, "p1");
        assertNotNull(result);
        assertEquals("bottom", result.getValue(), "Chain exactly at the depth limit must still resolve");
    }

    @Test
    void getValue_detectsDirectCircularReference() {
        Map<String, String> map = new HashMap<>();
        map.put("my.prop", "${my.prop}");
        stubContextWithMap(map);
        ConfigException ex = assertThrows(ExpressionConfigSourceInterceptor_getValue_Test.ConfigException.class, () -> interceptor.getValue(mockContext, "my.prop"));
        assertTrue(ex.getMessage().toLowerCase().contains("circular reference"));
    }

    @Test
    void getValue_detectsIndirectCircularReference() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "${b}");
        map.put("b", "${a}");
        stubContextWithMap(map);
        ConfigException ex = assertThrows(ExpressionConfigSourceInterceptor_getValue_Test.ConfigException.class, () -> interceptor.getValue(mockContext, "a"));
        assertTrue(ex.getMessage().toLowerCase().contains("circular reference"));
    }

    @Test
    void getValue_preservesSecretFlagFromUnderlyingConfigValue() {
        String name = "my.secret.prop";
        ConfigValue secretValue = configValue("secret", true);
        when(mockContext.proceed(name)).thenReturn(secretValue);
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals("secret", result.getValue());
        assertTrue(result.isSecret(), "Secret flag must be preserved");
    }

    @Test
    void getValue_leavesEscapedDollarExpressionUntouched() {
        String name = "my.prop";
        String expr = "$${env.MY_VAR}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals(expr, result.getValue(), "Double‑dollar prefix escapes the expression, leaving it unchanged");
    }

    @Test
    void getValue_trimsWhitespaceAndResolvesExpression() throws Exception {
        setEnv("MY_VAR", "resolvedEnvValue");
        String name = "my.prop";
        String expr = "${ env.MY_VAR }";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        ConfigValue result = interceptor.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals("resolvedEnvValue", result.getValue(), "Default trimming should allow the expression with surrounding spaces to resolve");
    }

    @Test
    void getValue_propagatesConfigExceptionFromContext() {
        String name = "some.prop";
        when(mockContext.proceed(name)).thenThrow(new ConfigException("boom"));
        ConfigException ex = assertThrows(ExpressionConfigSourceInterceptor_getValue_Test.ConfigException.class, () -> interceptor.getValue(mockContext, name));
        assertTrue(ex.getMessage().contains("boom"));
    }

    @Test
    void getValue_propagatesRuntimeExceptionFromContext() {
        String name = "another.prop";
        when(mockContext.proceed(name)).thenThrow(new RuntimeException("unexpected"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interceptor.getValue(mockContext, name));
        assertTrue(ex.getMessage().contains("unexpected"));
    }

    @Test
    void getValue_propagatesIllegalArgumentExceptionWhenExpressionHasInvalidFlagCombination() {
        String name = "bad.flag.prop";
        String expr = "${env.MY_VAR::default::extra}";
        when(mockContext.proceed(name)).thenReturn(configValue(expr));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> interceptor.getValue(mockContext, name));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid flag combination"));
    }

    @Test
    void getValue_respectsDisabledFlag_andDelegatesWithoutProcessing() {
        ExpressionConfigSourceInterceptor disabled = new ExpressionConfigSourceInterceptor(false, Collections.emptyList());
        String name = "plain.prop";
        String value = "plain-value";
        when(mockContext.proceed(name)).thenReturn(configValue(value));
        ConfigValue result = disabled.getValue(mockContext, name);
        assertNotNull(result);
        assertEquals(value, result.getValue(), "When disabled the interceptor must return the raw value unchanged");
        verify(mockContext, times(1)).proceed(name);
    }
}