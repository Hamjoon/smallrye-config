package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_getValue_Test {

    /* ---------- Mocks used in every test ---------- */
    @Mock
    ConfigSourceInterceptorContext context;

    @Mock
//     ConfigSourceWithPriority cswp1;

    @Mock
//     ConfigSourceWithPriority cswp2;

    @Mock
    ConfigSource configSource1;

    @Mock
    ConfigSource configSource2;

    @Mock
    ConfigValueConfigSource cvcs1;

    @Mock
    ConfigValueConfigSource cvcs2;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    ConfigValue // deep‑stub to allow configValue.from().withConfigSourcePosition(...).build()
    configValue;

    /* ---------- Helper for static mocking ---------- */
//     private MockedStatic<ConfigValueConfigSourceWrapper> wrapperMock;

    // -----------------------------------------------------------------
    private static abstract class UnsafeAllocator {

        static UnsafeAllocator create() {
            try {
                final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                final java.lang.reflect.Field f = unsafeClass.getDeclaredField("theUnsafe");
                f.setAccessible(true);
                final Object unsafe = f.get(null);
                final java.lang.reflect.Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
                return new UnsafeAllocator() {

                    @Override
                    Object newInstance(Class<?> c) throws Exception {
                        return allocateInstance.invoke(unsafe, c);
                    }
                };
            } catch (Exception e) {
                throw new RuntimeException("Unable to create UnsafeAllocator", e);
            }
        }

        abstract Object newInstance(Class<?> c) throws Exception;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mock the static wrapper method – it will be used by the constructor of SmallRyeConfigSources.
        wrapperMock = mockStatic(ConfigValueConfigSource.class);
        // The wrapper simply returns the pre‑created ConfigValueConfigSource mocks.
        wrapperMock.when(() -> ConfigValueConfigSource.wrap(configSource1)).thenReturn(cvcs1);
        wrapperMock.when(() -> ConfigValueConfigSource.wrap(configSource2)).thenReturn(cvcs2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock after each test.
        if (wrapperMock != null) {
            wrapperMock.close();
        }
    }

    /**
     * When the first config source returns a non‑null {@link ConfigValue},
     * the method must return the built value and must set the position to 0.
     */
    @Test
    void getValue_firstSourceProvidesValue() {
        // -----------------------------------------------------------------
        // given
        // -----------------------------------------------------------------
        // ConfigSourceWithPriority -> ConfigSource
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cswp2.getSource()).thenReturn(configSource2);
        // First source returns a ConfigValue, second source is never consulted.
        when(cvcs1.getConfigValue("my.prop")).thenReturn(configValue);
        when(cvcs2.getConfigValue(anyString())).thenReturn(null);
        // Builder chain: configValue.from().withConfigSourcePosition(0).build() → configValue
        when(configValue.from().withConfigSourcePosition(eq(0)).build()).thenReturn(configValue);
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        list.add(cswp2);
        // -----------------------------------------------------------------
        // when
        // -----------------------------------------------------------------
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        ConfigValue result = sources.getValue(context, "my.prop");
        // -----------------------------------------------------------------
        // then
        // -----------------------------------------------------------------
        assertSame(configValue, result, "The returned ConfigValue should be the one supplied by the first source");
        // verify interactions
        verify(cvcs1).getConfigValue("my.prop");
        verify(cvcs2, never()).getConfigValue(anyString());
        // verify that the builder was asked for the correct position (0)
        verify(configValue.from()).withConfigSourcePosition(eq(0));
        verify(configValue.from().withConfigSourcePosition(eq(0))).build();
    }

    /**
     * When the first config source returns {@code null} and the second one returns a value,
     * the method must return the value built from the second source and set the position to 1.
     */
    @Test
    void getValue_secondSourceProvidesValue() {
        // -----------------------------------------------------------------
        // given
        // -----------------------------------------------------------------
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cswp2.getSource()).thenReturn(configSource2);
        // First source yields null, second yields a ConfigValue.
        when(cvcs1.getConfigValue("my.prop")).thenReturn(null);
        when(cvcs2.getConfigValue("my.prop")).thenReturn(configValue);
        // Builder chain for the second source (position = 1)
        when(configValue.from().withConfigSourcePosition(eq(1)).build()).thenReturn(configValue);
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        list.add(cswp2);
        // -----------------------------------------------------------------
        // when
        // -----------------------------------------------------------------
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        ConfigValue result = sources.getValue(context, "my.prop");
        // -----------------------------------------------------------------
        // then
        // -----------------------------------------------------------------
        assertSame(configValue, result, "The returned ConfigValue should be the one supplied by the second source");
        // verify interactions
        verify(cvcs1).getConfigValue("my.prop");
        verify(cvcs2).getConfigValue("my.prop");
        // verify that the builder was asked for the correct position (1)
        verify(configValue.from()).withConfigSourcePosition(eq(1));
        verify(configValue.from().withConfigSourcePosition(eq(1))).build();
    }

    /**
     * When none of the config sources provide a value, the method must return {@code null}.
     */
    @Test
    void getValue_noSourceProvidesValue() {
        // given
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cswp2.getSource()).thenReturn(configSource2);
        when(cvcs1.getConfigValue("missing.prop")).thenReturn(null);
        when(cvcs2.getConfigValue("missing.prop")).thenReturn(null);
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        list.add(cswp2);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when
        ConfigValue result = sources.getValue(context, "missing.prop");
        // then
        assertNull(result, "When no source returns a ConfigValue the result must be null");
        verify(cvcs1).getConfigValue("missing.prop");
        verify(cvcs2).getConfigValue("missing.prop");
    }

    /**
     * An empty {@code configSources} list should cause an immediate {@code null} result.
     */
    @Test
    void getValue_emptyConfigSourcesList() {
        // given
        SmallRyeConfigSources sources = new SmallRyeConfigSources(Collections.emptyList());
        // when
        ConfigValue result = sources.getValue(context, "any.prop");
        // then
        assertNull(result, "With an empty configSources list the method must return null");
    }

    /**
     * Passing a {@code null} {@code ConfigSourceInterceptorContext} must not affect the outcome.
     */
    @Test
    void getValue_nullContextParameter() {
        // given
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cvcs1.getConfigValue("my.prop")).thenReturn(configValue);
        when(configValue.from().withConfigSourcePosition(eq(0)).build()).thenReturn(configValue);
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when
        ConfigValue result = sources.getValue(null, "my.prop");
        // then
        assertSame(configValue, result, "Null context should be ignored; first source still returns the value");
        verify(cvcs1).getConfigValue("my.prop");
    }

    /**
     * A {@code null} property name leads to a {@code null} result because all sources return null for it.
     */
    @Test
    void getValue_nullNameParameter() {
        // given
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cvcs1.getConfigValue(isNull())).thenReturn(null);
        when(cswp2.getSource()).thenReturn(configSource2);
        when(cvcs2.getConfigValue(isNull())).thenReturn(null);
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        list.add(cswp2);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when
        ConfigValue result = sources.getValue(context, null);
        // then
        assertNull(result, "Null property name should result in null because sources return null");
        verify(cvcs1).getConfigValue(isNull());
        verify(cvcs2).getConfigValue(isNull());
    }

    /**
     * Verify that after a value is found in the first source, later sources are not consulted.
     */
    @Test
    void getValue_firstSourceWins_noFurtherCalls() {
        // given
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cswp2.getSource()).thenReturn(configSource2);
        when(cvcs1.getConfigValue("my.prop")).thenReturn(configValue);
        when(configValue.from().withConfigSourcePosition(eq(0)).build()).thenReturn(configValue);
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        list.add(cswp2);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when
        ConfigValue result = sources.getValue(context, "my.prop");
        // then
        assertSame(configValue, result);
        verify(cvcs1).getConfigValue("my.prop");
        verify(cvcs2, never()).getConfigValue(anyString());
    }

    /**
     * Simulate a {@code null} internal {@code configSources} field (e.g., via reflection).
     * The method should throw {@link NullPointerException}.
     */
    @Test
    void getValue_nullConfigSourcesField_throwsNPE() throws Exception {
        // given: create instance without calling the constructor
        SmallRyeConfigSources sources = (SmallRyeConfigSources) UnsafeAllocator.create().newInstance(SmallRyeConfigSources.class);
        // set the private field to null
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sources, null);
        // when / then
        assertThrows(NullPointerException.class, () -> sources.getValue(context, "any.prop"), "When configSources is null the method must throw NPE");
    }

    /**
     * Simulate a {@code null} element inside the {@code configSources} list.
     * Expect a {@link NullPointerException} when the loop reaches the null entry.
     */
    @Test
    void getValue_nullElementInConfigSourcesList_throwsNPE() throws Exception {
        // given: normal construction with a list containing a null entry
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        // first element is null
        list.add(null);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when / then
        assertThrows(NullPointerException.class, () -> sources.getValue(context, "any.prop"), "Accessing a null ConfigValueConfigSource should cause NPE");
    }

    /**
     * If a config source throws an exception while retrieving a value,
     * the exception must propagate unchanged.
     */
    @Test
    void getValue_configSourceThrowsException_propagates() {
        // given
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cvcs1.getConfigValue("faulty.prop")).thenThrow(new IllegalArgumentException("bad prop"));
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sources.getValue(context, "faulty.prop"));
        assertEquals("bad prop", ex.getMessage());
        verify(cvcs1).getConfigValue("faulty.prop");
    }

    /**
     * When {@code ConfigValue.from()} returns {@code null}, the subsequent call
     * to {@code withConfigSourcePosition} should trigger a {@link NullPointerException}.
     */
    @Test
    void getValue_configValueFromReturnsNull_throwsNPE() {
        // given
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cvcs1.getConfigValue("my.prop")).thenReturn(configValue);
        // simulate null builder
        when(configValue.from()).thenReturn(null);
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when / then
        assertThrows(NullPointerException.class, () -> sources.getValue(context, "my.prop"), "Null builder from ConfigValue.from() should cause NPE");
    }

    /**
     * If {@code withConfigSourcePosition} throws an exception, it must propagate.
     */
    @Test
    void getValue_withConfigSourcePositionThrowsException_propagates() {
        // given
        ConfigValue builderMock = mock(ConfigValue.class);
        when(cswp1.getSource()).thenReturn(configSource1);
        when(cvcs1.getConfigValue("my.prop")).thenReturn(configValue);
        when(configValue.from()).thenReturn(builderMock);
        when(builderMock.withConfigSourcePosition(anyInt())).thenThrow(new UnsupportedOperationException("unsupported"));
        List<ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(cswp1);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> sources.getValue(context, "my.prop"));
        assertEquals("unsupported", ex.getMessage());
    }
}