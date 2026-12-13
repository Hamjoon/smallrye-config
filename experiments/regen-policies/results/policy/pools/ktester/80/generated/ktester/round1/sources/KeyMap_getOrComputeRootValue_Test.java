package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_getOrComputeRootValue_Test {

    private KeyMap<String> map;

    @Mock
    private Supplier<String> supplier;

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    /* --------------------------------------------------------------
     * Helper reflection utilities
     * -------------------------------------------------------------- */
    private static Object getRootValue(KeyMap<?> map) throws Exception {
        Field f = KeyMap.class.getDeclaredField("rootValue");
        f.setAccessible(true);
        return f.get(map);
    }

    private static Object getNoValue() throws Exception {
        Field f = KeyMap.class.getDeclaredField("NO_VALUE");
        f.setAccessible(true);
        return f.get(null);
    }

    @Test
    void shouldComputeRootValueWhenAbsent() {
        // given
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("computed");
        // when
        String result = map.getOrComputeRootValue(supplier);
        // then
        assertEquals("computed", result);
        verify(supplier, times(1)).get();
    }

    @Test
    void shouldNotRecomputeRootValueWhenAlreadySet() {
        // given
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("computed");
        map.getOrComputeRootValue(supplier);
        clearInvocations(supplier);
        // when
        String secondCall = map.getOrComputeRootValue(supplier);
        // then
        assertEquals("computed", secondCall);
        verify(supplier, never()).get();
    }

    @Test
    void eachInstanceHasIndependentRootValue() {
        // given: two independent KeyMap instances with distinct suppliers
        KeyMap<String> otherMap = new KeyMap<>();
        Supplier<String> supplier = mock(Supplier.class);
        when(supplier.get()).thenReturn("computed");
        Supplier<String> otherSupplier = mock(Supplier.class);
        when(otherSupplier.get()).thenReturn("other");
        // when: compute root values on both maps
        String first = map.getOrComputeRootValue(supplier);
        String second = otherMap.getOrComputeRootValue(otherSupplier);
        // then: values are as expected and each supplier called once
        assertEquals("computed", first);
        assertEquals("other", second);
        verify(supplier, times(1)).get();
        verify(otherSupplier, times(1)).get();
        // when: call again on both maps
        clearInvocations(supplier);
        clearInvocations(otherSupplier);
        String firstAgain = map.getOrComputeRootValue(supplier);
        String secondAgain = otherMap.getOrComputeRootValue(otherSupplier);
        // then: values remain the same and no supplier is invoked again
        assertEquals("computed", firstAgain);
        assertEquals("other", secondAgain);
        verify(supplier, never()).get();
        verify(otherSupplier, never()).get();
    }

    @Test
    void subsequentCallsAfterSuccessfulComputation() {
        // First call computes "first"
        Supplier<String> firstSupplier = mock(Supplier.class);
        when(firstSupplier.get()).thenReturn("first");
        Supplier<String> secondSupplier = mock(Supplier.class);
        // secondSupplier is NOT stubbed because it must NOT be called
        // first invocation
        String firstResult = map.getOrComputeRootValue(firstSupplier);
        assertEquals("first", firstResult);
        verify(firstSupplier, times(1)).get();
        // second invocation – supplier must NOT be called
        clearInvocations(firstSupplier);
        String secondResult = map.getOrComputeRootValue(secondSupplier);
        assertEquals("first", secondResult);
        verify(secondSupplier, never()).get();
    }

    @Test
    void nullRootValueHandling() {
        // 1️⃣ Supplier returns null – should store and return null
        Supplier<String> nullSupplier = mock(Supplier.class);
        when(nullSupplier.get()).thenReturn(null);
        String first = map.getOrComputeRootValue(nullSupplier);
        assertNull(first);
        verify(nullSupplier, times(1)).get();
        // 2️⃣ Subsequent supplier returns non‑null but must NOT be invoked
        Supplier<String> nonNullSupplier = mock(Supplier.class);
        // nonNullSupplier is NOT stubbed because it must not be called
        clearInvocations(nullSupplier);
        String second = map.getOrComputeRootValue(nonNullSupplier);
        assertNull(second);
        verify(nonNullSupplier, never()).get();
    }

    @Test
    void supplierExceptionHandling() throws Exception {
        // 1️⃣ Supplier throws RuntimeException – exception propagates, rootValue stays NO_VALUE
        Supplier<String> explodingSupplier = mock(Supplier.class);
        when(explodingSupplier.get()).thenThrow(new RuntimeException("boom"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> map.getOrComputeRootValue(explodingSupplier));
        assertEquals("boom", thrown.getMessage());
        // rootValue must still be the sentinel NO_VALUE
        assertSame(getNoValue(), getRootValue(map));
        // 2️⃣ After failure a valid supplier should compute the value
        Supplier<String> recoverySupplier = mock(Supplier.class);
        when(recoverySupplier.get()).thenReturn("recovered");
        String recovered = map.getOrComputeRootValue(recoverySupplier);
        assertEquals("recovered", recovered);
        verify(recoverySupplier, times(1)).get();
    }

    @Test
    void preExistingRootValue() {
        // Set root value directly
        map.putRootValue("preSet");
        // Supplier should never be invoked
        Supplier<String> supplierMock = mock(Supplier.class);
        // supplierMock is NOT stubbed because it must not be called
        String result = map.getOrComputeRootValue(supplierMock);
        assertEquals("preSet", result);
        verify(supplierMock, never()).get();
    }

    @Test
    void genericTypeInteger() {
        KeyMap<Integer> intMap = new KeyMap<>();
        Supplier<Integer> firstIntSupplier = mock(Supplier.class);
        when(firstIntSupplier.get()).thenReturn(42);
        Supplier<Integer> secondIntSupplier = mock(Supplier.class);
        // secondIntSupplier is NOT stubbed because it must not be called
        // first call stores 42
        Integer first = intMap.getOrComputeRootValue(firstIntSupplier);
        assertEquals(42, first);
        verify(firstIntSupplier, times(1)).get();
        // second call must return cached 42 and not invoke second supplier
        clearInvocations(firstIntSupplier);
        Integer second = intMap.getOrComputeRootValue(secondIntSupplier);
        assertEquals(42, second);
        verify(secondIntSupplier, never()).get();
    }

    @Test
    void supplierSideEffectCounter() {
        AtomicInteger counter = new AtomicInteger(0);
        Supplier<String> countingSupplier1 = () -> {
            counter.incrementAndGet();
            return "first";
        };
        Supplier<String> countingSupplier2 = () -> {
            counter.incrementAndGet();
            return "second";
        };
        // First call – counter becomes 1
        String first = map.getOrComputeRootValue(countingSupplier1);
        assertEquals("first", first);
        assertEquals(1, counter.get());
        // Second call – supplier must NOT be invoked, counter stays 1
        String second = map.getOrComputeRootValue(countingSupplier2);
        assertEquals("first", second);
        assertEquals(1, counter.get());
    }

    @Test
    void nullSupplierWhenRootAbsent() throws Exception {
        // rootValue is still NO_VALUE, passing null should throw NPE
        NullPointerException npe = assertThrows(NullPointerException.class, () -> map.getOrComputeRootValue(null));
        assertNotNull(npe);
        // Verify rootValue is still the sentinel
        assertSame(getNoValue(), getRootValue(map));
    }

    @Test
    void nullSupplierWhenRootPresent() {
        // Pre‑set a root value
        map.putRootValue("preSet");
        // Calling with null supplier must simply return the stored value
        String result = map.getOrComputeRootValue(null);
        assertEquals("preSet", result);
    }
}
