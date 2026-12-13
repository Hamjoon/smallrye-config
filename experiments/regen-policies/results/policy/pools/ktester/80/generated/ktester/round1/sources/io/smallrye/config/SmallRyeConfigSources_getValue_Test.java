package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
import org.junit.jupiter.params.provider.Arguments;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_getValue_Test {

    /**
     * Helper to create a SmallRyeConfigSources instance with the given mocked
     *  {@link ConfigSourceWithPriority} objects. The static method
     *  {@link ConfigValueConfigSourceWrapper#wrap(ConfigSource)} is mocked to return
     *  the supplied {@link ConfigValueConfigSource} mock.
     */
//     private SmallRyeConfigSources createConfigSources(List<ConfigSourceWithPriority> withPriorities, List<ConfigValueConfigSource> wrappedSources, boolean negative) {
//         // Mock the static wrapper so that each ConfigSourceWithPriority.getSource()
//         // is mapped to the corresponding ConfigValueConfigSource mock.
//         try (MockedStatic<ConfigValueConfigSourceWrapper> mockedWrapper = mockStatic(ConfigValueConfigSourceWrapper.class)) {
//             for (int i = 0; i < withPriorities.size(); i++) {
//                 ConfigSourceWithPriority cp = withPriorities.get(i);
//                 ConfigValueConfigSource cvs = wrappedSources.get(i);
//                 mockedWrapper.when(() -> ConfigValueConfigSourceWrapper.wrap(cp.getSource())).thenReturn(cvs);
//             }
//             // The constructor builds the internal list based on the “negative” flag.
//             return new SmallRyeConfigSources(withPriorities, negative);
//         }
//     }

    /**
     * Directly sets the private {@code configSources} field via reflection.
     *
     * @param sut   the {@link SmallRyeConfigSources} instance under test
     * @param value the list to inject (may contain {@code null} or be {@code null})
     */
    private void setConfigSourcesField(SmallRyeConfigSources sut, List<?> value) throws Exception {
        Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
        f.setAccessible(true);
        f.set(sut, value);
    }

    /**
     * Parameter provider for later‑iteration scenarios (second & third source).
     */
    private static Stream<Arguments> laterIterationProvider() {
        return Stream.of(Arguments.of(2, "another.prop"), Arguments.of(3, "third.prop"));
    }

    @Test
    void getValue_returnsFirstNonNullConfigValue() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "my.prop";
        // Mock the ConfigValue that a source would return.
        ConfigValue rawConfigValue = mock(ConfigValue.class, RETURNS_DEEP_STUBS);
        ConfigValue finalConfigValue = mock(ConfigValue.class);
        // Simulate the builder chain: rawConfigValue.from().withConfigSourcePosition(0).build()
        when(rawConfigValue.from().withConfigSourcePosition(0).build()).thenReturn(finalConfigValue);
        // Mock a ConfigValueConfigSource that returns the above rawConfigValue.
        ConfigValueConfigSource configSourceMock = mock(ConfigValueConfigSource.class);
        when(configSourceMock.getConfigValue(name)).thenReturn(rawConfigValue);
        // Mock ConfigSourceWithPriority – its priority must satisfy the
        // (priority < 0) == negative condition. Use a positive priority and
        // negative = false.
        ConfigSourceWithPriority cpMock = mock(ConfigSourceWithPriority.class);
        when(cpMock.priority()).thenReturn(100);
        ConfigSource sourceMock = mock(ConfigSource.class);
        when(cpMock.getSource()).thenReturn(sourceMock);
        // Build the SmallRyeConfigSources instance.
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cpMock), Collections.singletonList(configSourceMock), false);
        // Mock the interceptor context – it should never be called in this scenario.
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, name);
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(finalConfigValue, result, "The method should return the built ConfigValue from the first source");
        verify(ctxMock, never()).proceed(anyString());
    }

    @Test
    void getValue_delegatesToContextWhenAllSourcesReturnNull() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "missing.prop";
        // Mock a ConfigValueConfigSource that returns null.
        ConfigValueConfigSource configSourceMock = mock(ConfigValueConfigSource.class);
        when(configSourceMock.getConfigValue(name)).thenReturn(null);
        // Mock ConfigSourceWithPriority – use positive priority, negative = false.
        ConfigSourceWithPriority cpMock = mock(ConfigSourceWithPriority.class);
        when(cpMock.priority()).thenReturn(200);
        ConfigSource sourceMock = mock(ConfigSource.class);
        when(cpMock.getSource()).thenReturn(sourceMock);
        // Build the SmallRyeConfigSources instance with the single (null‑returning) source.
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cpMock), Collections.singletonList(configSourceMock), false);
        // Mock the interceptor context to return a specific ConfigValue.
        ConfigValue fallbackValue = mock(ConfigValue.class);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        when(ctxMock.proceed(name)).thenReturn(fallbackValue);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, name);
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(fallbackValue, result, "When no source provides a value, the context's result should be returned");
        verify(ctxMock, times(1)).proceed(name);
    }

    @ParameterizedTest(name = "value found at index {0} for property \"{1}\"")
    @MethodSource("laterIterationProvider")
    void getValue_returnsValueFromLaterSource(int sourceCount, String name) throws Exception {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        List<ConfigSourceWithPriority> cps = new ArrayList<>();
        List<ConfigValueConfigSource> cvsList = new ArrayList<>();
        // Build (sourceCount-1) sources that return null
        for (int i = 0; i < sourceCount - 1; i++) {
            ConfigSourceWithPriority cp = mock(ConfigSourceWithPriority.class);
            when(cp.priority()).thenReturn(100 + i);
            ConfigSource src = mock(ConfigSource.class);
            when(cp.getSource()).thenReturn(src);
            cps.add(cp);
            ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
            when(cvs.getConfigValue(name)).thenReturn(null);
            cvsList.add(cvs);
        }
        // The winning source
        ConfigSourceWithPriority winningCp = mock(ConfigSourceWithPriority.class);
        when(winningCp.priority()).thenReturn(999);
        ConfigSource winningSrc = mock(ConfigSource.class);
        when(winningCp.getSource()).thenReturn(winningSrc);
        cps.add(winningCp);
        ConfigValue rawWinning = mock(ConfigValue.class, RETURNS_DEEP_STUBS);
        ConfigValue finalWinning = mock(ConfigValue.class);
        // zero‑based index
        int winningIndex = sourceCount - 1;
        when(rawWinning.from().withConfigSourcePosition(winningIndex).build()).thenReturn(finalWinning);
        ConfigValueConfigSource winningCvs = mock(ConfigValueConfigSource.class);
        when(winningCvs.getConfigValue(name)).thenReturn(rawWinning);
        cvsList.add(winningCvs);
        SmallRyeConfigSources sut = createConfigSources(cps, cvsList, false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, name);
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(finalWinning, result, "The method should return the built ConfigValue from source index " + winningIndex);
        verify(ctxMock, never()).proceed(anyString());
    }

    @Test
    void getValue_returnsContextWhenConfigSourcesListIsEmpty() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        SmallRyeConfigSources sut = createConfigSources(Collections.emptyList(), Collections.emptyList(), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(ctxMock.proceed("any.prop")).thenReturn(fallback);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, "any.prop");
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(fallback, result);
        verify(ctxMock, times(1)).proceed("any.prop");
    }

    @Test
    void getValue_handlesNullNameArgument() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        SmallRyeConfigSources sut = createConfigSources(Collections.emptyList(), Collections.emptyList(), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(ctxMock.proceed(null)).thenReturn(fallback);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, null);
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(fallback, result);
        verify(ctxMock, times(1)).proceed(null);
    }

    @Test
    void getValue_propagatesExceptionFromContextProceed() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        SmallRyeConfigSources sut = createConfigSources(Collections.emptyList(), Collections.emptyList(), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        when(ctxMock.proceed("any.prop")).thenThrow(new IllegalStateException("proceed failed"));
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sut.getValue(ctxMock, "any.prop"));
        assertEquals("proceed failed", ex.getMessage());
    }

    @Test
    void getValue_propagatesExceptionFromConfigSource() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        ConfigSourceWithPriority cpMock = mock(ConfigSourceWithPriority.class);
        when(cpMock.priority()).thenReturn(10);
        ConfigSource srcMock = mock(ConfigSource.class);
        when(cpMock.getSource()).thenReturn(srcMock);
        ConfigValueConfigSource cvsMock = mock(ConfigValueConfigSource.class);
        when(cvsMock.getConfigValue("error.prop")).thenThrow(new RuntimeException("source failure"));
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cpMock), Collections.singletonList(cvsMock), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        // context should never be called, but we provide a dummy fallback
        when(ctxMock.proceed(anyString())).thenReturn(mock(ConfigValue.class));
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sut.getValue(ctxMock, "error.prop"));
        assertEquals("source failure", ex.getMessage());
    }

    @Test
    void getValue_handlesEmptyStringPropertyName() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        SmallRyeConfigSources sut = createConfigSources(Collections.emptyList(), Collections.emptyList(), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        ConfigValue fallback = mock(ConfigValue.class);
        when(ctxMock.proceed("")).thenReturn(fallback);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, "");
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(fallback, result);
        verify(ctxMock, times(1)).proceed("");
    }

    @Test
    void getValue_overwritesPreSetConfigSourcePosition() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "override.prop";
        ConfigValue raw = mock(ConfigValue.class, RETURNS_DEEP_STUBS);
        ConfigValue finalValue = mock(ConfigValue.class);
        // Simulate that the original ConfigValue had position 99, but the builder
        // overwrites it with 0 (the index of the source).
        when(raw.from().withConfigSourcePosition(0).build()).thenReturn(finalValue);
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getConfigValue(name)).thenReturn(raw);
        ConfigSourceWithPriority cp = mock(ConfigSourceWithPriority.class);
        when(cp.priority()).thenReturn(5);
        ConfigSource src = mock(ConfigSource.class);
        when(cp.getSource()).thenReturn(src);
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cp), Collections.singletonList(cvs), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, name);
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(finalValue, result);
        verify(ctxMock, never()).proceed(anyString());
    }

    @Test
    void getValue_firstSourceWinsEvenIfLaterSourcesProvideValue() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "duplicate.prop";
        ConfigValue rawFirst = mock(ConfigValue.class, RETURNS_DEEP_STUBS);
        ConfigValue finalFirst = mock(ConfigValue.class);
        when(rawFirst.from().withConfigSourcePosition(0).build()).thenReturn(finalFirst);
        ConfigValue rawSecond = mock(ConfigValue.class, RETURNS_DEEP_STUBS);
        ConfigValue finalSecond = mock(ConfigValue.class);
        when(rawSecond.from().withConfigSourcePosition(1).build()).thenReturn(finalSecond);
        ConfigValueConfigSource firstCvs = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource secondCvs = mock(ConfigValueConfigSource.class);
        when(firstCvs.getConfigValue(name)).thenReturn(rawFirst);
        when(secondCvs.getConfigValue(name)).thenReturn(rawSecond);
        ConfigSourceWithPriority cp1 = mock(ConfigSourceWithPriority.class);
        when(cp1.priority()).thenReturn(1);
        ConfigSource src1 = mock(ConfigSource.class);
        when(cp1.getSource()).thenReturn(src1);
        ConfigSourceWithPriority cp2 = mock(ConfigSourceWithPriority.class);
        when(cp2.priority()).thenReturn(2);
        ConfigSource src2 = mock(ConfigSource.class);
        when(cp2.getSource()).thenReturn(src2);
        SmallRyeConfigSources sut = createConfigSources(Arrays.asList(cp1, cp2), Arrays.asList(firstCvs, secondCvs), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, name);
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(finalFirst, result, "The value from the first source must be returned");
        // second source never queried
        verify(secondCvs, never()).getConfigValue(anyString());
        verify(ctxMock, never()).proceed(anyString());
    }

    @Test
    void getValue_throwsNullPointerExceptionWhenContextIsNull() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        SmallRyeConfigSources sut = createConfigSources(Collections.emptyList(), Collections.emptyList(), false);
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> sut.getValue(null, "any.prop"));
    }

    @Test
    void getValue_returnsConfigValueWithNullInnerValue() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "nullValue.prop";
        ConfigValue raw = mock(ConfigValue.class, RETURNS_DEEP_STUBS);
        ConfigValue finalValue = mock(ConfigValue.class);
        // Builder returns a ConfigValue whose inner value is null (simulated by the mock itself)
        when(raw.from().withConfigSourcePosition(0).build()).thenReturn(finalValue);
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getConfigValue(name)).thenReturn(raw);
        ConfigSourceWithPriority cp = mock(ConfigSourceWithPriority.class);
        when(cp.priority()).thenReturn(10);
        ConfigSource src = mock(ConfigSource.class);
        when(cp.getSource()).thenReturn(src);
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cp), Collections.singletonList(cvs), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        // --------------------------------------------------------------------
        // when
        // --------------------------------------------------------------------
        ConfigValue result = sut.getValue(ctxMock, name);
        // --------------------------------------------------------------------
        // then
        // --------------------------------------------------------------------
        assertSame(finalValue, result);
        verify(ctxMock, never()).proceed(anyString());
    }

    @Test
    void getValue_throwsNullPointerExceptionWhenConfigSourcesContainsNullElement() throws Exception {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        SmallRyeConfigSources sut = createConfigSources(Collections.emptyList(), Collections.emptyList(), false);
        // Inject a list with a null entry.
        List<ConfigValueConfigSource> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        setConfigSourcesField(sut, listWithNull);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        when(ctxMock.proceed("nullElement.prop")).thenReturn(mock(ConfigValue.class));
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> sut.getValue(ctxMock, "nullElement.prop"));
    }

    @Test
    void getValue_throwsNullPointerExceptionWhenConfigSourcesFieldIsNull() throws Exception {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        SmallRyeConfigSources sut = createConfigSources(Collections.emptyList(), Collections.emptyList(), false);
        // Nullify the internal list.
        setConfigSourcesField(sut, null);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        when(ctxMock.proceed("any.prop")).thenReturn(mock(ConfigValue.class));
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> sut.getValue(ctxMock, "any.prop"));
    }

    @Test
    void getValue_throwsNullPointerExceptionWhenConfigValueFromReturnsNull() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "nullFrom.prop";
        ConfigValue raw = mock(ConfigValue.class);
        // from() returns null, causing NPE on the subsequent call chain.
        when(raw.from()).thenReturn(null);
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getConfigValue(name)).thenReturn(raw);
        ConfigSourceWithPriority cp = mock(ConfigSourceWithPriority.class);
        when(cp.priority()).thenReturn(1);
        ConfigSource src = mock(ConfigSource.class);
        when(cp.getSource()).thenReturn(src);
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cp), Collections.singletonList(cvs), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        when(ctxMock.proceed(name)).thenReturn(mock(ConfigValue.class));
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> sut.getValue(ctxMock, name));
    }

    @Test
    void getValue_propagatesExceptionFromWithConfigSourcePosition() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "builderException.prop";
        ConfigValue raw = mock(ConfigValue.class, RETURNS_DEEP_STUBS);
        // Simulate builder throwing IllegalArgumentException when setting position.
        when(raw.from().withConfigSourcePosition(0)).thenThrow(new IllegalArgumentException("invalid position"));
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getConfigValue(name)).thenReturn(raw);
        ConfigSourceWithPriority cp = mock(ConfigSourceWithPriority.class);
        when(cp.priority()).thenReturn(5);
        ConfigSource src = mock(ConfigSource.class);
        when(cp.getSource()).thenReturn(src);
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cp), Collections.singletonList(cvs), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        when(ctxMock.proceed(name)).thenReturn(mock(ConfigValue.class));
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.getValue(ctxMock, name));
        assertEquals("invalid position", ex.getMessage());
    }

    @Test
    void getValue_propagatesExceptionFromFromMethod() {
        // --------------------------------------------------------------------
        // given
        // --------------------------------------------------------------------
        String name = "fromThrows.prop";
        ConfigValue raw = mock(ConfigValue.class);
        // from() itself throws.
        when(raw.from()).thenThrow(new RuntimeException("from failed"));
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getConfigValue(name)).thenReturn(raw);
        ConfigSourceWithPriority cp = mock(ConfigSourceWithPriority.class);
        when(cp.priority()).thenReturn(7);
        ConfigSource src = mock(ConfigSource.class);
        when(cp.getSource()).thenReturn(src);
        SmallRyeConfigSources sut = createConfigSources(Collections.singletonList(cp), Collections.singletonList(cvs), false);
        ConfigSourceInterceptorContext ctxMock = mock(ConfigSourceInterceptorContext.class);
        when(ctxMock.proceed(name)).thenReturn(mock(ConfigValue.class));
        // --------------------------------------------------------------------
        // when / then
        // --------------------------------------------------------------------
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sut.getValue(ctxMock, name));
        assertEquals("from failed", ex.getMessage());
    }
}