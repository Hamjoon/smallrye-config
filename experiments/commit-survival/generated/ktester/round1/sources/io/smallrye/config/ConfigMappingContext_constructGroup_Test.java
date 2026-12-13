package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructGroup_Test {

    /**
     * Mocks and test fixtures **
     */
    @Mock
    SmallRyeConfig // dependency of ConfigMappingContext
    mockConfig;

    // the real instance we will spy
    ConfigMappingContext realContext;

    // spy to stub applyNamingStrategy
    ConfigMappingContext spyContext;

    // Holds the MockedStatic for ConfigMappingLoader so we can close it after each test
    MockedStatic<ConfigMappingLoader> loaderMockedStatic;

    /**
     * Dummy interface used as the “group” type for the test **
     */
    interface DummyGroup {
        // no methods – just a marker interface
    }

    interface MyConfig {
    }

    interface AnotherConfig {
    }

    interface InvalidConfig {
    }

    interface RuntimeFailConfig {
    }

    interface OrderedConfig {
    }

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------------
        // 1️⃣  Build a minimal ConfigMappingContext (the constructor needs three args)
        // --------------------------------------------------------------------
        Map<String, List<Class<?>>> roots = new HashMap<>();
        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        realContext = new ConfigMappingContext(mockConfig, roots, names);
        // --------------------------------------------------------------------
        // 2️⃣  Spy the context so we can control applyNamingStrategy (the method is
        //     package‑private, not final – Mockito can spy it)
        // --------------------------------------------------------------------
        spyContext = spy(realContext);
        // By default we just return the same namingStrategy that was passed in.
        // This keeps the behaviour simple and lets us verify the call.
        // Mark the stubbing as lenient so it does not trigger UnnecessaryStubbingException
        // in tests that replace it with a more specific stub.
//         lenient().when(spyContext).applyNamingStrategy(any()).thenAnswer(invocation -> invocation.getArgument(0));
        // --------------------------------------------------------------------
        // 3️⃣  Mock the static ConfigMappingLoader method that constructGroup delegates to
        // --------------------------------------------------------------------
        loaderMockedStatic = mockStatic(ConfigMappingLoader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leakage between tests
        if (loaderMockedStatic != null) {
            loaderMockedStatic.close();
        }
    }

    /* --------------------------------------------------------------
     * Helper methods to read/write the private namingStrategy field via reflection
     * -------------------------------------------------------------- */
    private static void setNamingStrategy(ConfigMappingContext ctx, NamingStrategy ns) throws Exception {
        Field f = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        f.setAccessible(true);
        f.set(ctx, ns);
    }

    private static NamingStrategy getNamingStrategy(ConfigMappingContext ctx) throws Exception {
        Field f = ConfigMappingContext.class.getDeclaredField("namingStrategy");
        f.setAccessible(true);
        return (NamingStrategy) f.get(ctx);
    }

    /* --------------------------------------------------------------
     * Test case: constructGroup should return the object produced by
     * ConfigMappingLoader.configMappingObject and must invoke
     * applyNamingStrategy with the current namingStrategy.
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_returnsMappingObject_andAppliesNamingStrategy() {
        // ----------------------------------------------------------------
        // GIVEN – a dummy mapping object that the static loader will return
        // ----------------------------------------------------------------
        DummyGroup expectedInstance = mock(DummyGroup.class);
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(DummyGroup.class, spyContext)).thenReturn(expectedInstance);
        // ----------------------------------------------------------------
        // WHEN – the method under test is invoked
        // ----------------------------------------------------------------
        DummyGroup actual = spyContext.constructGroup(DummyGroup.class);
        // ----------------------------------------------------------------
        // THEN – the returned object is exactly the one supplied by the loader
        // ----------------------------------------------------------------
        assertSame(expectedInstance, actual, "constructGroup should return the object supplied by ConfigMappingLoader");
        // ----------------------------------------------------------------
        // AND – applyNamingStrategy must have been called once with the
        //       namingStrategy that was stored before the call (null in this
        //       minimal setup)
        // ----------------------------------------------------------------
        verify(spyContext, times(1)).applyNamingStrategy(isNull());
        // ----------------------------------------------------------------
        // AND – the static loader must have been called with the exact
        //       arguments we expect
        // ----------------------------------------------------------------
        loaderMockedStatic.verify(() -> ConfigMappingLoader.configMappingObject(DummyGroup.class, spyContext), times(1));
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - normal flow (non‑null namingStrategy)
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_normalFlow_withNonNullNamingStrategy() throws Exception {
        // set a non‑null namingStrategy into the context
        NamingStrategy original = mock(NamingStrategy.class);
        setNamingStrategy(spyContext, original);
        // stub applyNamingStrategy to return a *different* instance
        NamingStrategy newStrategy = mock(NamingStrategy.class);
        doReturn(newStrategy).when(spyContext).applyNamingStrategy(original);
        // stub loader to return a mock MyConfig instance
        MyConfig mockMapping = mock(MyConfig.class);
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(MyConfig.class, spyContext)).thenReturn(mockMapping);
        MyConfig result = spyContext.constructGroup(MyConfig.class);
        assertSame(mockMapping, result, "Should return the mapping object from the loader");
        // verify that the namingStrategy field was replaced
        assertSame(newStrategy, getNamingStrategy(spyContext), "NamingStrategy field must be updated with the value returned by applyNamingStrategy");
        verify(spyContext, times(1)).applyNamingStrategy(original);
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - normal flow (null namingStrategy)
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_normalFlow_withNullNamingStrategy() throws Exception {
        // ensure namingStrategy is null
        setNamingStrategy(spyContext, null);
        // stub applyNamingStrategy(null) to return a default strategy
        NamingStrategy defaultStrategy = mock(NamingStrategy.class);
        doReturn(defaultStrategy).when(spyContext).applyNamingStrategy(isNull());
        // stub loader to return a mock AnotherConfig instance
        AnotherConfig mockMapping = mock(AnotherConfig.class);
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(AnotherConfig.class, spyContext)).thenReturn(mockMapping);
        AnotherConfig result = spyContext.constructGroup(AnotherConfig.class);
        assertSame(mockMapping, result);
        assertSame(defaultStrategy, getNamingStrategy(spyContext), "NamingStrategy field must be set to the value returned by applyNamingStrategy(null)");
        verify(spyContext, times(1)).applyNamingStrategy(isNull());
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - null interfaceType
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_nullInterfaceType_throwsNPE() {
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(null, spyContext)).thenThrow(new NullPointerException("interfaceType is null"));
        assertThrows(NullPointerException.class, () -> spyContext.constructGroup(null), "Passing null as interfaceType should result in NullPointerException");
        // applyNamingStrategy must never be called
        verify(spyContext, never()).applyNamingStrategy(any());
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - interfaceType not an interface
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_nonInterface_throwsIllegalArgumentException() {
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(String.class, spyContext)).thenThrow(new IllegalArgumentException("Not an interface"));
        assertThrows(IllegalArgumentException.class, () -> spyContext.constructGroup(String.class), "Passing a non‑interface class should propagate IllegalArgumentException");
        verify(spyContext, never()).applyNamingStrategy(any());
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - ConfigMappingLoader throws ConfigValidationException
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_loaderThrowsConfigValidationException_propagates() {
        // The constructor of ConfigValidationException expects an array of its Problem type.
        ConfigValidationException cve = new ConfigValidationException(new ConfigValidationException.Problem[0]);
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(InvalidConfig.class, spyContext)).thenThrow(cve);
        ConfigValidationException thrown = assertThrows(ConfigValidationException.class, () -> spyContext.constructGroup(InvalidConfig.class));
        assertSame(cve, thrown, "The ConfigValidationException must propagate unchanged");
        verify(spyContext, never()).applyNamingStrategy(any());
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - ConfigMappingLoader throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_loaderThrowsRuntimeException_propagates() {
        RuntimeException runtime = new RuntimeException("boom");
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(RuntimeFailConfig.class, spyContext)).thenThrow(runtime);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyContext.constructGroup(RuntimeFailConfig.class));
        assertSame(runtime, thrown);
        verify(spyContext, never()).applyNamingStrategy(any());
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - applyNamingStrategy returns same instance
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_applyNamingStrategyReturnsSameInstance_namingStrategyUnchanged() throws Exception {
        NamingStrategy original = mock(NamingStrategy.class);
        setNamingStrategy(spyContext, original);
        // stub applyNamingStrategy to return the exact same instance
        doReturn(original).when(spyContext).applyNamingStrategy(original);
        MyConfig mockMapping = mock(MyConfig.class);
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(MyConfig.class, spyContext)).thenReturn(mockMapping);
        MyConfig result = spyContext.constructGroup(MyConfig.class);
        assertSame(mockMapping, result);
        assertSame(original, getNamingStrategy(spyContext), "NamingStrategy field must remain the same instance");
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - applyNamingStrategy returns null
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_applyNamingStrategyReturnsNull_namingStrategyBecomesNull() throws Exception {
        setNamingStrategy(spyContext, null);
        doReturn(null).when(spyContext).applyNamingStrategy(isNull());
        AnotherConfig mockMapping = mock(AnotherConfig.class);
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(AnotherConfig.class, spyContext)).thenReturn(mockMapping);
        AnotherConfig result = spyContext.constructGroup(AnotherConfig.class);
        assertSame(mockMapping, result);
        assertNull(getNamingStrategy(spyContext), "NamingStrategy field should be set to null");
    }

    /* --------------------------------------------------------------
     * Group: constructGroup - verify ordering of side‑effects
     * -------------------------------------------------------------- */
    @Test
    void constructGroup_ordering_loaderBeforeApplyNamingStrategy() throws Exception {
        List<String> callOrder = new ArrayList<>();
        // loader stub records its invocation
        loaderMockedStatic.when(() -> ConfigMappingLoader.configMappingObject(OrderedConfig.class, spyContext)).thenAnswer(invocation -> {
            callOrder.add("loader");
            return mock(OrderedConfig.class);
        });
        // applyNamingStrategy stub records its invocation
        doAnswer(invocation -> {
            callOrder.add("apply");
            return invocation.getArgument(0);
        }).when(spyContext).applyNamingStrategy(any());
        spyContext.constructGroup(OrderedConfig.class);
        assertEquals(List.of("loader", "apply"), callOrder, "ConfigMappingLoader must be invoked before applyNamingStrategy");
    }
}