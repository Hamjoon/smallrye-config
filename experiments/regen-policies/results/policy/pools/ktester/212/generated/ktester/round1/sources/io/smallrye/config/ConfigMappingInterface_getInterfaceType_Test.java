package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Proxy;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getInterfaceType_Test {

    private ConfigMappingInterface mappingInstance;

    /**
     * Empty arrays used when no super‑types or properties are required.
     */
    public static final ConfigMappingInterface[] NO_TYPES = new ConfigMappingInterface[0];

    public static final Property[] NO_PROPERTIES = new Property[0];

    /**
     * The configuration interface type supplied at construction time.
     */
    private Class<?> interfaceType;

    /**
     * Simple placeholder for a configuration property – not used in the tests.
     */
    public static final class Property {
        // No behaviour needed for the current test suite.
    }

    interface DummyConfigA {
    }

    interface DummyConfigB {
    }

    interface MyConfig {
    }

    /**
     * Simple placeholder interfaces used by the tests.
     */
//     interface DummyConfigA {
    }

//     interface DummyConfigB {
    }

//     interface MyConfig {
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Constructor signature: (Class<?>, ConfigMappingInterface[], Property[])
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        // Empty super‑type and property arrays – they are not needed for the getInterfaceType() test.
        mappingInstance = ctor.newInstance(DummyConfigA.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
    }

    @AfterEach
    void teardownAfterEach() {
        mappingInstance = null;
    }

    /**
     * Helper that forces the private final {@code interfaceType} field to a new value.
     * This is used only for tests that need to simulate illegal or mutated state.
     */
    private static void setInterfaceType(ConfigMappingInterface instance, Class<?> newValue) throws Exception {
        Field field = ConfigMappingInterface.class.getDeclaredField("interfaceType");
        field.setAccessible(true);
        field.set(instance, newValue);
    }

    /**
     * Public factory used by the tests.
     */
//     public static ConfigMappingInterface getConfigurationInterface(Class<?> iface) {
//         return new ConfigMappingInterface(iface, NO_TYPES, NO_PROPERTIES);
//     }

    /**
     * Returns the stored configuration interface type (may be {@code null}).
     */
    public Class<?> getInterfaceType() {
        return interfaceType;
    }

    /**
     * Helper used only by the original library – retained for compatibility.
     */
    private static String getImplementationClassName(Class<?> type) {
        // Guard against a null argument to avoid NPEs in the test suite.
        return (type != null) ? type.getName() : null;
    }

    @Test
    void getInterfaceType_returnsConstructorProvidedClass() {
        Class<?> result = mappingInstance.getInterfaceType();
        assertNotNull(result, "Returned interface type must not be null");
        assertEquals(DummyConfigA.class, result, "The interface type should be the one supplied to the constructor");
    }

    @Test
    void getInterfaceType_isIndependentBetweenInstances() throws Exception {
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        ConfigMappingInterface otherInstance = ctor.newInstance(DummyConfigB.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertEquals(DummyConfigA.class, mappingInstance.getInterfaceType(), "First instance should retain its original interface type");
        assertEquals(DummyConfigB.class, otherInstance.getInterfaceType(), "Second instance should retain its own distinct interface type");
    }

    @Test
    void getInterfaceType_isConsistentAfterRepeatedCalls() {
        Class<?> firstCall = mappingInstance.getInterfaceType();
        Class<?> secondCall = mappingInstance.getInterfaceType();
        assertSame(firstCall, secondCall, "Repeated calls must return the same Class object");
    }

    @Test
    void getInterfaceType_handlesNullInterfaceTypeGracefully() throws Exception {
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        ConfigMappingInterface nullInstance = ctor.newInstance(null, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertNull(nullInstance.getInterfaceType(), "When constructed with a null interface type, getInterfaceType() should return null");
    }

    @Test
    void getInterfaceType_viaFactory_returnsSuppliedInterface() {
        ConfigMappingInterface fromFactory = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertNotNull(fromFactory, "Factory should never return null");
        assertEquals(MyConfig.class, fromFactory.getInterfaceType(), "Factory‑created instance must return the exact interface class supplied");
    }

    @Test
    void getInterfaceType_reflectionWithNullField_returnsNull() throws Exception {
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        ConfigMappingInterface instance = ctor.newInstance(MyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        setInterfaceType(instance, null);
        assertNull(instance.getInterfaceType(), "After setting the private field to null, getter should return null");
    }

    @Test
    void getInterfaceType_factoryReferenceEquality() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Class<?> first = cfg.getInterfaceType();
        Class<?> second = cfg.getInterfaceType();
        assertSame(first, second, "Two successive calls must return the same Class reference");
    }

    @Test
    void getInterfaceType_reflectionWithConcreteClass_returnsThatClass() throws Exception {
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        ConfigMappingInterface instance = ctor.newInstance(MyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        setInterfaceType(instance, String.class);
        assertEquals(String.class, instance.getInterfaceType(), "Getter should return the concrete class stored in the field without validation");
    }

    @Test
    void getInterfaceType_modifiedViaReflection_reflectsNewValue() throws Exception {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        assertEquals(MyConfig.class, cfg.getInterfaceType(), "Pre‑condition: factory should have set MyConfig.class");
        setInterfaceType(cfg, Integer.class);
        assertEquals(Integer.class, cfg.getInterfaceType(), "After reflection‑based mutation, getter must return the new Class object");
    }

    @Test
    void getInterfaceType_multipleCallsAlwaysReturnSameClass() {
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(MyConfig.class);
        Class<?> first = cfg.getInterfaceType();
        Class<?> second = cfg.getInterfaceType();
        Class<?> third = cfg.getInterfaceType();
        assertSame(first, second, "First and second calls must be the same reference");
        assertSame(second, third, "Second and third calls must be the same reference");
    }

    @Test
    void getInterfaceType_syntheticClassReturnedCorrectly() throws Exception {
        // Create a synthetic class via java.lang.reflect.Proxy.
        MyConfig proxyInstance = (MyConfig) Proxy.newProxyInstance(ConfigMappingInterface_getInterfaceType_Test.class.getClassLoader(), new Class<?>[] { MyConfig.class }, (proxy, method, args) -> null);
        Class<?> syntheticClass = proxyInstance.getClass();
        // Proxy classes are synthetic.
        assertTrue(syntheticClass.isSynthetic(), "The class generated for the proxy implementation must be synthetic");
        // Build a ConfigMappingInterface via reflection and inject the synthetic class.
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);
        ConfigMappingInterface cfg = ctor.newInstance(MyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        setInterfaceType(cfg, syntheticClass);
        assertEquals(syntheticClass, cfg.getInterfaceType(), "Getter should return the synthetic class that was injected via reflection");
    }
}