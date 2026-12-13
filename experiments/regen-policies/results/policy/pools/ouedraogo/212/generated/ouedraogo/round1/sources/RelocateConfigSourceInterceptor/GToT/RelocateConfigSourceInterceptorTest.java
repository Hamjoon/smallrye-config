package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link RelocateConfigSourceInterceptor}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>Normal behaviour of {@code getValue} when the mapping is an identity mapping.</li>
 *   <li>Behaviour when the mapping changes the property name and the relocated value wins.</li>
 *   <li>Behaviour when the original value wins and the name is rewritten.</li>
 *   <li>Scenarios where one or both {@link ConfigValue} objects are {@code null}.</li>
 *   <li>Edge cases such as a {@code null} mapping result.</li>
 * </ul>
 *
 * <p>Only library‑provided APIs are used; the {@link ConfigSourceInterceptorContext}
 * is mocked with Mockito because a concrete implementation is not part of the public API.
 */
public class RelocateConfigSourceInterceptorTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    /**
     * Creates a {@link ConfigValue} with the given name and source ordinal.
     * The builder API of {@link ConfigValue} is used; only the fields required for
     * the comparator are set.
     */
    private ConfigValue configValue(String name, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue("value-" + name)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /**
     * Returns a mocked {@link ConfigSourceInterceptorContext} that will return the
     * supplied {@code values} map when {@code proceed(String)} is called.
     *
     * @param values map of name → ConfigValue that should be returned
     */
    private ConfigSourceInterceptorContext mockContext(Map<String, ConfigValue> values) {
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        // default: return null for unknown names
        Mockito.when(ctx.proceed(Mockito.anyString()))
               .thenAnswer(invocation -> {
                   String name = invocation.getArgument(0);
                   return values.get(name);
               });
        // restart and iterateNames are not used in the current tests
        Mockito.when(ctx.restart(Mockito.anyString())).thenReturn(null);
        Mockito.when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        return ctx;
    }

    /* ----------------------------------------------------------------------
     * 1. Public constructors
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_withFunction_shouldStoreMapping() {
        Function<String, String> fn = s -> "prefix." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(fn);
        // The mapping is stored in the protected field; we can access it via the protected getter.
        assertSame("Mapping function should be stored unchanged", fn, interceptor.getMapping());
    }

    @Test
    public void constructor_withMap_shouldConvertToFunction() {
        Map<String, String> map = new HashMap<>();
        map.put("old", "new");
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(map);
        // Verify that the generated function behaves as expected
        assertEquals("new", interceptor.getMapping().apply("old"));
        assertEquals("unknown", interceptor.getMapping().apply("unknown"));
    }

    /* ----------------------------------------------------------------------
     * 2. getValue – identity mapping (name == map)
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_identityMapping_returnsRelocatedValueOnly() {
        // Mapping that returns the same name (identity)
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(Function.identity());

        ConfigValue expected = configValue("my.prop", 200);
        ConfigSourceInterceptorContext ctx = mockContext(Collections.singletonMap("my.prop", expected));

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        // The interceptor should have called proceed only once with the original name.
        Mockito.verify(ctx, Mockito.times(1)).proceed("my.prop");
        Mockito.verifyNoMoreInteractions(ctx);
        assertSame("When name equals its mapping, the relocated value must be returned unchanged", expected, result);
    }

    /* ----------------------------------------------------------------------
     * 3. getValue – different mapping, relocated value wins (higher ordinal)
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_differentMapping_relocatedValueHigherOrdinal_isReturned() {
        Function<String, String> fn = s -> "relocated." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(fn);

        ConfigValue relocated = configValue("relocated.test.prop", 300); // higher ordinal
        ConfigValue original   = configValue("test.prop", 100);

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated.test.prop", relocated);
        values.put("test.prop", original);
        ConfigSourceInterceptorContext ctx = mockContext(values);

        ConfigValue result = interceptor.getValue(ctx, "test.prop");

        // Verify that both proceed calls were made
        Mockito.verify(ctx).proceed("relocated.test.prop");
        Mockito.verify(ctx).proceed("test.prop");

        // Since relocated has the higher ordinal, it should be returned unchanged
        assertSame(relocated, result);
    }

    /* ----------------------------------------------------------------------
     * 4. getValue – different mapping, original value wins (higher ordinal)
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_differentMapping_originalValueHigherOrdinal_isReturnedWithRenamedName() {
        Function<String, String> fn = s -> "relocated." + s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(fn);

        ConfigValue relocated = configValue("relocated.test.prop", 100); // lower ordinal
        ConfigValue original   = configValue("test.prop", 300);          // higher ordinal

        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated.test.prop", relocated);
        values.put("test.prop", original);
        ConfigSourceInterceptorContext ctx = mockContext(values);

        ConfigValue result = interceptor.getValue(ctx, "test.prop");

        // The result should be the original value but with its name rewritten to the mapped name
        ConfigValue expected = original.withName("relocated.test.prop");
        assertEquals("Result should have the same properties as the original value", expected, result);
        assertEquals("Result's name must be the mapped name", "relocated.test.prop", result.getName());
    }

    /* ----------------------------------------------------------------------
     * 5. getValue – relocated value present, original value absent
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_onlyRelocatedValuePresent_isReturned() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(s -> "relocated." + s);

        ConfigValue relocated = configValue("relocated.only", 150);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("relocated.only", relocated);
        // original name not present → null
        ConfigSourceInterceptorContext ctx = mockContext(values);

        ConfigValue result = interceptor.getValue(ctx, "only");

        // The interceptor should have called proceed for both names (the second returns null)
        Mockito.verify(ctx).proceed("relocated.only");
        Mockito.verify(ctx).proceed("only");

        assertSame(relocated, result);
    }

    /* ----------------------------------------------------------------------
     * 6. getValue – original value present, relocated value absent
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_onlyOriginalValuePresent_isReturnedWithMappedName() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(s -> "relocated." + s);

        ConfigValue original = configValue("original.only", 150);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("original.only", original);
        // relocated name returns null
        ConfigSourceInterceptorContext ctx = mockContext(values);

        ConfigValue result = interceptor.getValue(ctx, "original.only");

        // Verify calls
        Mockito.verify(ctx).proceed("relocated.original.only");
        Mockito.verify(ctx).proceed("original.only");

        ConfigValue expected = original.withName("relocated.original.only");
        assertEquals("Result must be the original value with its name rewritten to the mapped name",
                expected, result);
        assertEquals("Mapped name must be used", "relocated.original.only", result.getName());
    }

    /* ----------------------------------------------------------------------
     * 7. getValue – both values null → null result
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_bothValuesNull_returnsNull() {
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(s -> "relocated." + s);
        // No entries in the map → both proceeds return null
        ConfigSourceInterceptorContext ctx = mockContext(Collections.emptyMap());

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");

        // Two calls to proceed (relocated name and original name)
        Mockito.verify(ctx).proceed("relocated.missing.prop");
        Mockito.verify(ctx).proceed("missing.prop");

        assertNull("When neither the relocated nor the original value exists, null must be returned", result);
    }

    /* ----------------------------------------------------------------------
     * 8. Edge case – mapping function returns null
     * ---------------------------------------------------------------------- */

    @Test
    public void getValue_mappingReturnsNull_handlesGracefully() {
        // Mapping that deliberately returns null for a specific key
        Function<String, String> fn = s -> s.equals("key") ? null : s;
        RelocateConfigSourceInterceptor interceptor = new RelocateConfigSourceInterceptor(fn);

        ConfigValue original = configValue("key", 200);
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("key", original);
        // The relocated name is null → context.proceed(null) will be called and return null
        ConfigSourceInterceptorContext ctx = mockContext(values);

        ConfigValue result = interceptor.getValue(ctx, "key");

        // Verify that proceed was called with null (Mockito treats null as a valid argument)
        Mockito.verify(ctx).proceed(isNull(String.class));
        Mockito.verify(ctx).proceed("key");

        // Since relocatedValue is null and original is present, result should be original.withName(null)
        ConfigValue expected = original.withName(null);
        assertEquals("Result should be the original value with a null name", expected, result);
        assertNull("Resulting name must be null", result.getName());
    }

    // Helper matcher for a null argument (required for Mockito verification)
    private static String isNull(Class<String> clazz) {
        return Mockito.isNull(clazz);
    }
}
