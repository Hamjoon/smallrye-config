package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_iterateNames_Test {

    private SmallRyeConfigSources underTest;

    private MockedStatic<ConfigValueConfigSourceWrapper> wrapperMock;

    class ConfigValueConfigSourceWrapper {

        private ConfigValueConfigSourceWrapper() {
        }

        public static ConfigValueConfigSource wrap(ConfigSource source) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapperMock = Mockito.mockStatic(ConfigValueConfigSourceWrapper.class);
    }

    @AfterEach
    void teardownAfterEach() {
        wrapperMock.close();
    }

    private static void setConfigSources(SmallRyeConfigSources target, List<ConfigValueConfigSource> sources) {
        try {
            Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
            f.setAccessible(true);
            f.set(target, sources);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static ConfigValueConfigSource mockSource(Set<String> propertyNames) {
        ConfigValueConfigSource src = mock(ConfigValueConfigSource.class);
        when(src.getPropertyNames()).thenReturn(propertyNames);
        return src;
    }

    private void initUnderTest(List<ConfigValueConfigSource> sources) {
        underTest = new SmallRyeConfigSources(Collections.emptyList(), false);
        setConfigSources(underTest, sources);
    }

    static ConfigValueConfigSource wrap(ConfigSource source) {
        // The body will never be executed because the method is mocked in the tests.
        return null;
    }

//     @Test
//     void iterateNames_combinesContextAndConfigSources() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         Iterator<String> ctxIter = List.of("ctxProp1", "ctxProp2").iterator();
//         when(ctx.iterateNames()).thenReturn(ctxIter);
//         ConfigSource configSource = mock(ConfigSource.class);
//         Set<String> sourceNames = new LinkedHashSet<>(List.of("srcPropA", "srcPropB"));
//         when(configSource.getPropertyNames()).thenReturn(sourceNames);
//         ConfigSourceWithPriority priorityWrapper = mock(ConfigSourceWithPriority.class);
//         when(priorityWrapper.priority()).thenReturn(10);
//         when(priorityWrapper.getSource()).thenReturn(configSource);
//         ConfigValueConfigSource wrapped = mock(ConfigValueConfigSource.class);
//         when(wrapped.getPropertyNames()).thenReturn(sourceNames);
//         wrapperMock.when(() -> ConfigValueConfigSourceWrapper.wrap(configSource)).thenReturn(wrapped);
//         underTest = new SmallRyeConfigSources(List.of(priorityWrapper), false);
//         Iterator<String> resultIter = underTest.iterateNames(ctx);
//         List<String> result = new ArrayList<>();
//         resultIter.forEachRemaining(result::add);
//         List<String> expected = List.of("ctxProp1", "ctxProp2", "srcPropA", "srcPropB");
//         assertEquals(expected, result, "Iterator should return context names followed by source names");
//     }

//     @Test
//     void iterateNames_emptyWhenNoNamesProvided() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
//         ConfigSource emptySource = mock(ConfigSource.class);
//         when(emptySource.getPropertyNames()).thenReturn(Collections.emptySet());
//         ConfigSourceWithPriority priorityWrapper = mock(ConfigSourceWithPriority.class);
//         when(priorityWrapper.priority()).thenReturn(5);
//         when(priorityWrapper.getSource()).thenReturn(emptySource);
//         ConfigValueConfigSource wrapped = mock(ConfigValueConfigSource.class);
//         when(wrapped.getPropertyNames()).thenReturn(Collections.emptySet());
//         wrapperMock.when(() -> ConfigValueConfigSourceWrapper.wrap(emptySource)).thenReturn(wrapped);
//         underTest = new SmallRyeConfigSources(List.of(priorityWrapper), false);
//         Iterator<String> resultIter = underTest.iterateNames(ctx);
//         assertFalse(resultIter.hasNext(), "Iterator should be empty when no names are supplied");
//     }

//     @Test
//     void iterateNames_respectsNegativeFlag() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
//         ConfigSource negativeSource = mock(ConfigSource.class);
//         Set<String> negNames = Set.of("negProp");
//         when(negativeSource.getPropertyNames()).thenReturn(negNames);
//         ConfigSourceWithPriority negativeWrapper = mock(ConfigSourceWithPriority.class);
//         when(negativeWrapper.priority()).thenReturn(-1);
//         when(negativeWrapper.getSource()).thenReturn(negativeSource);
//         ConfigValueConfigSource wrappedNeg = mock(ConfigValueConfigSource.class);
//         when(wrappedNeg.getPropertyNames()).thenReturn(negNames);
//         wrapperMock.when(() -> ConfigValueConfigSourceWrapper.wrap(negativeSource)).thenReturn(wrappedNeg);
//         underTest = new SmallRyeConfigSources(List.of(negativeWrapper), true);
//         Iterator<String> resultIter = underTest.iterateNames(ctx);
//         assertTrue(resultIter.hasNext(), "Iterator should contain names from the negative‑priority source");
//         assertEquals("negProp", resultIter.next());
//         assertFalse(resultIter.hasNext());
//     }

    @Test
    void hasNextAndNext_withNonEmptyContextIterator() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(List.of("ctxKey").iterator());
        initUnderTest(Collections.emptyList());
        Iterator<String> it = underTest.iterateNames(ctx);
        assertTrue(it.hasNext(), "hasNext() should be true when context iterator has elements");
        assertEquals("ctxKey", it.next(), "next() should return the context element");
        assertFalse(it.hasNext(), "After consuming the only element, hasNext() must be false");
    }

    @Test
    void hasNextAndNext_contextEmpty_firstSourceProvidesNames() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        ConfigValueConfigSource src = mockSource(new LinkedHashSet<>(List.of("srcKey1", "srcKey2")));
        initUnderTest(List.of(src));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("srcKey1", it.next());
        assertTrue(it.hasNext());
        assertEquals("srcKey2", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void skipEmptySource_thenUseNextNonEmpty() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        ConfigValueConfigSource emptySrc = mockSource(Collections.emptySet());
        ConfigValueConfigSource nonEmptySrc = mockSource(Set.of("srcKey"));
        initUnderTest(List.of(emptySrc, nonEmptySrc));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("srcKey", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void allIteratorsEmpty_hasNextFalse() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        ConfigValueConfigSource emptySrc = mockSource(Collections.emptySet());
        initUnderTest(List.of(emptySrc));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertFalse(it.hasNext(), "Iterator should be empty when both context and source are empty");
    }

    @Test
    void iterationContinuesFromContextToSources() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(List.of("ctxKey1", "ctxKey2").iterator());
        ConfigValueConfigSource src = mockSource(Set.of("srcKey"));
        initUnderTest(List.of(src));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("ctxKey1", it.next());
        assertTrue(it.hasNext());
        assertEquals("ctxKey2", it.next());
        assertTrue(it.hasNext());
        assertEquals("srcKey", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void nullPropertyNamesTreatedAsEmpty() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        ConfigValueConfigSource src = mockSource(null);
        initUnderTest(List.of(src));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertFalse(it.hasNext(), "Null propertyNames should be treated as empty");
    }

    @Test
    void multipleNonEmptySourcesConcatenated() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        ConfigValueConfigSource src1 = mockSource(Set.of("src1"));
        ConfigValueConfigSource src2 = mockSource(Set.of("src2", "src3"));
        initUnderTest(List.of(src1, src2));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("src1", it.next());
        assertTrue(it.hasNext());
        assertEquals("src2", it.next());
        assertTrue(it.hasNext());
        assertEquals("src3", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void hasNextIdempotenceAfterExhaustion() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        initUnderTest(Collections.emptyList());
        Iterator<String> it = underTest.iterateNames(ctx);
        assertFalse(it.hasNext());
        assertFalse(it.hasNext());
        assertFalse(it.hasNext());
    }

    @Test
    void nextWithoutHasNextThrowsNoSuchElementException() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        initUnderTest(Collections.emptyList());
        Iterator<String> it = underTest.iterateNames(ctx);
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator must throw NoSuchElementException");
    }

    @Test
    void duplicateNamesReturnedInOrder() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(List.of("dup").iterator());
        ConfigValueConfigSource src = mockSource(Set.of("dup"));
        initUnderTest(List.of(src));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("dup", it.next());
        assertTrue(it.hasNext());
        assertEquals("dup", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void deepEmptySourceChainThenNonEmpty() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        ConfigValueConfigSource empty1 = mockSource(Collections.emptySet());
        ConfigValueConfigSource empty2 = mockSource(Collections.emptySet());
        ConfigValueConfigSource finalSrc = mockSource(Set.of("finalKey"));
        initUnderTest(List.of(empty1, empty2, finalSrc));
        Iterator<String> it = underTest.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("finalKey", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void nullContextIteratorThrowsNPE() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(null);
        initUnderTest(Collections.emptyList());
        Iterator<String> it = underTest.iterateNames(ctx);
        assertThrows(NullPointerException.class, it::hasNext, "Dereferencing a null iterator from the context must throw NPE");
    }

    @Test
    void nullConfigSourcesListThrowsNPE() throws Exception {
        SmallRyeConfigSources raw = (SmallRyeConfigSources) Class.forName("io.smallrye.config.SmallRyeConfigSources").getDeclaredConstructor().newInstance();
        Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
        f.setAccessible(true);
        f.set(raw, null);
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        Iterator<String> it = raw.iterateNames(ctx);
        assertThrows(NullPointerException.class, it::hasNext, "Iterating when configSources is null must throw NPE");
    }

    @Test
    void nullElementInConfigSourcesListThrowsNPE() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        // Create a configSources list that contains a null element
        List<ConfigValueConfigSource> sourcesWithNull = new ArrayList<>();
        sourcesWithNull.add(null);
        initUnderTest(sourcesWithNull);
        Iterator<String> it = underTest.iterateNames(ctx);
        assertThrows(NullPointerException.class, it::hasNext, "Null element inside configSources list must cause NPE when accessed");
    }
}