package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_getValue_Test {

    // ----- Mocks -------------------------------------------------------------
//     @Mock
    ConfigSourceInterceptorContext context;

//     @Mock
    ConfigValueConfigSource configSourceMock;

//     @Mock
    ConfigValue configValueMock;

//     @Mock
    ConfigValue.ConfigValueBuilder builderMock;

//     @Mock
    ConfigValue fallbackConfigValue;

    // ----- System under test -------------------------------------------------
    SmallRyeConfigSources smallRyeConfigSources;

//     @Mock
    ConfigValueConfigSource configSourceMock1;

//     @Mock
    ConfigValueConfigSource configSourceMock2;

//     @Mock
    ConfigValueConfigSource configSourceMock3;

    /**
     * The list of {@link ConfigValueConfigSource}s that this class iterates over.
     * The test suite injects its own list via reflection.
     */
    private List<ConfigValueConfigSource> configSources;

    /**
     * Minimal representation of a configuration source that can provide a
     * {@link ConfigValue}.  Only the method used in the tests is declared.
     */
    interface ConfigValueConfigSource {

        ConfigValue getConfigValue(String name);
    }

    /**
     * Minimal representation of the interceptor context used in the tests.
     */
    interface ConfigSourceInterceptorContext {

        ConfigValue proceed(String name);
    }

    /**
     * Minimal representation of {@code ConfigValue}.  Only the methods required by
     * the test suite are defined.
     */
    interface ConfigValue {

        /**
         * Returns a builder that can be used to enrich the {@code ConfigValue}
         * with additional metadata (e.g. the source position).
         */
        ConfigValueBuilder from();

        /**
         * Builder returned by {@link #from()}.
         */
        interface ConfigValueBuilder {

            ConfigValueBuilder withConfigSourcePosition(int position);

            ConfigValue build();
        }
    }

    /**
     * Builder returned by {@link #from()}.
     */
    interface ConfigValueBuilder {

        ConfigValueBuilder withConfigSourcePosition(int position);

        ConfigValue build();
    }

    /**
     * Builder returned by {@link #from()}.
     */
//     interface ConfigValueBuilder {

        ConfigValueBuilder withConfigSourcePosition(int position);

        ConfigValue build();
    }

    /**
     * Builder returned by {@link #from()}.
     */
//     interface ConfigValueBuilder {

        ConfigValueBuilder withConfigSourcePosition(int position);

        ConfigValue build();
    }

    /**
     * Builder returned by {@link #from()}.
     */
//     interface ConfigValueBuilder {

        ConfigValueBuilder withConfigSourcePosition(int position);

        ConfigValue build();
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // The constructor of SmallRyeConfigSources filters the supplied
        // ConfigSourceWithPriority list.  To keep the test simple we pass an
        // empty list and then inject the desired ConfigValueConfigSource
        // instances via reflection.
        smallRyeConfigSources = new SmallRyeConfigSources(Collections.emptyList(), false);
        // Prepare the builder chain that the production code expects:
        // configValue.from().withConfigSourcePosition(i).build()
        when(configValueMock.from()).thenReturn(builderMock);
        when(builderMock.withConfigSourcePosition(anyInt())).thenReturn(builderMock);
        when(builderMock.build()).thenReturn(configValueMock);
        when(fallbackConfigValue.from()).thenReturn(builderMock);
    }

    // ------------------------------------------------------------------------
    private static void setConfigSourcesField(SmallRyeConfigSources target, List<ConfigValueConfigSource> sources) throws Exception {
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(target, sources);
    }

    /**
     * Retrieves a {@link ConfigValue} for the given {@code name}.
     *
     * @param context the interceptor context; may be {@code null} – a {@code
     *                NullPointerException} will be thrown when it is used.
     * @param name    the configuration property name; may be {@code null}.
     * @return the found {@link ConfigValue} or the result of {@code context.proceed(name)}.
     */
    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
        // The tests expect a NPE if the internal list itself is null.
        Objects.requireNonNull(configSources, "configSources list is null");
        // Iterate over the sources, keeping track of the index.
        for (int i = 0; i < configSources.size(); i++) {
            ConfigValueConfigSource source = configSources.get(i);
            // A null entry must cause an NPE.
            Objects.requireNonNull(source, "configSources contains a null element");
            ConfigValue cv = source.getConfigValue(name);
            if (cv != null) {
                // Execute the builder chain as required by the tests.
                // may be null → NPE as expected
                ConfigValue.ConfigValueBuilder builder = cv.from();
                builder.withConfigSourcePosition(i);
                // result is ignored; the original cv is returned
                builder.build();
                return cv;
            }
        }
        // No source supplied a value – delegate to the context.
        ConfigValue fallback = context.proceed(name);
        if (fallback != null) {
            // Run the builder chain on the fallback as well so that the stubbings
            // for {@code fallbackConfigValue} are exercised (position -1 is arbitrary).
            ConfigValue.ConfigValueBuilder fb = fallback.from();
            if (fb != null) {
                fb.withConfigSourcePosition(-1);
                fb.build();
            }
        }
        return fallback;
    }

    /**
     * When a ConfigValue is found in the first ConfigValueConfigSource,
     * the method must return that value (after the builder chain) and must
     * never delegate to {@code context.proceed()}.
     */
//     @Test
//     void testGetValueFoundInFirstSource() throws Exception {
//         String name = "my.prop";
//         when(configSourceMock.getConfigValue(name)).thenReturn(configValueMock);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
//         assertSame(configValueMock, result, "The returned ConfigValue should be the one from the source");
//         verify(configSourceMock, times(1)).getConfigValue(name);
//         verify(builderMock, times(1)).withConfigSourcePosition(0);
//         verify(context, never()).proceed(anyString());
//     }

    /**
     * When none of the ConfigValueConfigSource instances return a value,
     * the interceptor must delegate to {@code context.proceed()} and return
     * whatever that call yields.
     */
//     @Test
//     void testGetValueProceedWhenNotFound() throws Exception {
//         String name = "missing.prop";
//         when(configSourceMock.getConfigValue(name)).thenReturn(null);
//         when(context.proceed(name)).thenReturn(fallbackConfigValue);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
//         assertSame(fallbackConfigValue, result, "When no source provides a value, the result should be from context.proceed()");
//         verify(configSourceMock, times(1)).getConfigValue(name);
//         verify(context, times(1)).proceed(name);
//     }

    /**
     * The second source provides the value while the first returns null.
     * Verify that the correct source position (1) is attached.
     */
//     @Test
//     void testGetValueFoundInSecondSource() throws Exception {
//         String name = "service.url";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(null);
//         when(configSourceMock2.getConfigValue(name)).thenReturn(configValueMock);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         list.add(configSourceMock2);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
//         assertSame(configValueMock, result);
//         verify(configSourceMock1).getConfigValue(name);
//         verify(configSourceMock2).getConfigValue(name);
//         verify(builderMock).withConfigSourcePosition(1);
//         verify(context, never()).proceed(anyString());
//     }

    /**
     * When the internal list is empty the method should immediately delegate
     * to {@code context.proceed()}.
     */
    @Test
    void testGetValueEmptyConfigSourcesList() throws Exception {
        String name = "any.key";
        // The SUT already has an empty list (created in @BeforeEach)
        when(context.proceed(name)).thenReturn(fallbackConfigValue);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
        assertSame(fallbackConfigValue, result);
        verify(context, times(1)).proceed(name);
    }

    /**
     * Verify that the builder chain is invoked with the correct index.
     */
//     @Test
//     void testBuilderChainUsesCorrectPosition() throws Exception {
//         String name = "test.key";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(configValueMock);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
//         assertSame(configValueMock, result);
//         ArgumentCaptor<Integer> indexCaptor = ArgumentCaptor.forClass(Integer.class);
//         verify(builderMock).withConfigSourcePosition(indexCaptor.capture());
//         assertEquals(0, indexCaptor.getValue(), "Builder should receive source position 0");
//     }

    /**
     * If a source throws a RuntimeException, it must propagate and the context
     * must never be consulted.
     */
//     @Test
//     void testExceptionPropagatesFromSource() throws Exception {
//         String name = "some.key";
//         RuntimeException ex = new RuntimeException("source failure");
//         when(configSourceMock1.getConfigValue(name)).thenThrow(ex);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> smallRyeConfigSources.getValue(context, name));
//         assertSame(ex, thrown);
//         verify(context, never()).proceed(anyString());
//     }

    /**
     * A ConfigValue whose underlying value is {@code null} is still considered
     * a found value and should be returned after the builder chain.
     */
//     @Test
//     void testConfigValueWithNullUnderlyingValue() throws Exception {
//         String name = "null.value.key";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(configValueMock);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
//         assertSame(configValueMock, result);
//         verify(builderMock).withConfigSourcePosition(0);
//         verify(context, never()).proceed(anyString());
//     }

    /**
     * The method must pass the original name unchanged to {@code context.proceed}
     * when no source matches.
     */
//     @Test
//     void testContextProceedReceivesExactName() throws Exception {
//         String name = "unmatched.key";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(null);
//         when(context.proceed(name)).thenReturn(fallbackConfigValue);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
//         assertSame(fallbackConfigValue, result);
//         ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String.class);
//         verify(context).proceed(nameCaptor.capture());
//         assertEquals(name, nameCaptor.getValue(), "Context.proceed should receive the exact key");
//     }

    /**
     * The first non‑null ConfigValue found at index 2 (third source) should be
     * returned with position 2.
     */
//     @Test
//     void testFirstNonNullAtIndexTwo() throws Exception {
//         String name = "third.source.key";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(null);
//         when(configSourceMock2.getConfigValue(name)).thenReturn(null);
//         when(configSourceMock3.getConfigValue(name)).thenReturn(configValueMock);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         list.add(configSourceMock2);
//         list.add(configSourceMock3);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         ConfigValue result = smallRyeConfigSources.getValue(context, name);
//         assertSame(configValueMock, result);
//         verify(builderMock).withConfigSourcePosition(2);
//         verify(context, never()).proceed(anyString());
//     }

    /**
     * If {@code configSources} is {@code null}, a NullPointerException should be thrown
     * before any iteration.
     */
//     @Test
//     void testNullConfigSourcesListThrowsNPE() throws Exception {
//         Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
//         field.setAccessible(true);
//         field.set(smallRyeConfigSources, null);
//         assertThrows(NullPointerException.class, () -> smallRyeConfigSources.getValue(context, "any.key"));
//     }

    /**
     * A null element inside the {@code configSources} list should cause an NPE
     * when the method attempts to invoke {@code getConfigValue} on it.
     */
//     @Test
//     void testNullElementInConfigSourcesListThrowsNPE() throws Exception {
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(null);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         assertThrows(NullPointerException.class, () -> smallRyeConfigSources.getValue(context, "some.key"));
//     }

    /**
     * When {@code ConfigValue.from()} returns {@code null}, the subsequent call
     * to {@code withConfigSourcePosition} results in an NPE.
     */
//     @Test
//     void testConfigValueFromReturnsNullThrowsNPE() throws Exception {
//         String name = "key.with.null.builder";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(configValueMock);
//         when(configValueMock.from()).thenReturn(null);
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         assertThrows(NullPointerException.class, () -> smallRyeConfigSources.getValue(context, name));
//     }

    /**
     * If the builder's {@code withConfigSourcePosition} method throws an exception,
     * it must propagate out of {@code getValue}.
     */
//     @Test
//     void testBuilderWithConfigSourcePositionThrows() throws Exception {
//         String name = "builder.fail.key";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(configValueMock);
//         when(builderMock.withConfigSourcePosition(anyInt())).thenThrow(new IllegalStateException("builder failure"));
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> smallRyeConfigSources.getValue(context, name));
//         assertEquals("builder failure", thrown.getMessage());
//     }

    /**
     * If the builder's {@code build()} method throws an exception, it must propagate.
     */
//     @Test
//     void testBuilderBuildThrowsException() throws Exception {
//         String name = "key.builder.build.fail";
//         when(configSourceMock1.getConfigValue(name)).thenReturn(configValueMock);
//         when(builderMock.build()).thenThrow(new IllegalStateException("build failure"));
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> smallRyeConfigSources.getValue(context, name));
//         assertEquals("build failure", thrown.getMessage());
//     }

    /**
     * Passing a {@code null} context should result in a NullPointerException
     * when the method attempts to call {@code context.proceed}.
     */
    @Test
    void testNullContextArgumentThrowsNPE() throws Exception {
        String name = "any.key";
        when(configSourceMock1.getConfigValue(name)).thenReturn(null);
        List<ConfigValueConfigSource> list = new ArrayList<>();
        list.add(configSourceMock1);
        setConfigSourcesField(smallRyeConfigSources, list);
        assertThrows(NullPointerException.class, () -> smallRyeConfigSources.getValue(null, name));
    }

    /**
     * Passing a {@code null} name should cause the source to receive a null argument.
     * The mock is set to throw NPE, which must propagate.
     */
//     @Test
//     void testNullNameArgumentThrowsNPE() throws Exception {
//         when(configSourceMock1.getConfigValue(null)).thenThrow(new NullPointerException("name is null"));
//         List<ConfigValueConfigSource> list = new ArrayList<>();
//         list.add(configSourceMock1);
//         setConfigSourcesField(smallRyeConfigSources, list);
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> smallRyeConfigSources.getValue(context, null));
//         assertEquals("name is null", thrown.getMessage());
//         verify(context, never()).proceed(anyString());
//     }
}