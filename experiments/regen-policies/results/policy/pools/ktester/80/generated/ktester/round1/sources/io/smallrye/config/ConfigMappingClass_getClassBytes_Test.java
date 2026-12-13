package io.smallrye.config;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingClass_getClassBytes_Test {

    /**
     * Instance of the class under test.
     */
    private ConfigMappingClass configMappingClass;

    /**
     * Mocked static version of {@link ConfigMappingGenerator}.
     */
//     private MockedStatic<ConfigMappingGenerator> generatorMock;

    /**
     * Sample class used as the configuration type.
     */
    private static final Class<?> SAMPLE_CLASS = DummyConfig.class;

    /**
     * Expected bytecode that the generator will return.
     */
    private static final byte[] EXPECTED_BYTES = new byte[] { 1, 2, 3, 4 };

    /**
     * Sample byte arrays used in expectations.
     */
    private static final byte[] BYTES_NON_EMPTY = new byte[] { 0x01, 0x02, 0x03 };

    private static final byte[] BYTES_EMPTY = new byte[0];

    private static final byte[] BYTES_WHITESPACE_NAME = new byte[] { 0x0A, 0x0B };

    /**
     * The configuration type supplied by the user (may be {@code null}).
     */
    private final Class<?> classType;

    /**
     * The name of the generated interface; may be {@code null} and can be set
     * via reflection in tests.
     */
    private String interfaceName;

    /**
     * Dummy configuration class – its content is irrelevant; it only serves as a
     * concrete {@code Class<?>} instance for the {@link ConfigMappingClass}
     * constructor.
     */
    static class DummyConfig {
        // No fields or methods required.
    }

    /**
     * A valid configuration interface.
     */
    public interface ValidConfigInterface {
        // No members required.
    }

    /**
     * An abstract class – not an interface.
     */
    abstract static class AbstractConfig {
        // No members required.
    }

    /**
     * Package‑private interface – used to verify access‑restriction handling.
     */
    interface PackagePrivateConfigInterface {
        // No members required.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for the static ConfigMappingGenerator before each test.
        generatorMock = mockStatic(ConfigMappingGenerator.class);
        // Instantiate the class under test with the sample class.
        configMappingClass = new ConfigMappingClass(SAMPLE_CLASS);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        if (generatorMock != null) {
            generatorMock.close();
        }
    }

    /**
     * Instantiates {@link ConfigMappingClass} with the given {@code classType}
     * and then injects {@code interfaceName} via reflection (the constructor
     * only receives the class type in the production code).
     */
    private ConfigMappingClass createInstance(Class<?> classType, String interfaceName) {
        ConfigMappingClass instance = new ConfigMappingClass(classType);
        try {
            Field nameField = ConfigMappingClass.class.getDeclaredField("interfaceName");
            nameField.setAccessible(true);
            nameField.set(instance, interfaceName);
        } catch (ReflectiveOperationException e) {
            fail("Failed to set interfaceName via reflection", e);
        }
        return instance;
    }

//     private static Stream<Arguments> normalBehaviourProvider() {
//         return Stream.of(Arguments.of("Non‑empty byte array is returned unchanged", DummyConfig.class, "ValidName", BYTES_NON_EMPTY), Arguments.of("Empty byte array is returned unchanged", DummyConfig.class, "ValidName", BYTES_EMPTY));
//     }

//     private static Stream<Arguments> interfaceNameEdgeCaseProvider() {
//         return Stream.of(Arguments.of("Empty interface name yields empty byte array", "", BYTES_EMPTY), Arguments.of("Whitespace‑only name yields non‑empty byte array", "   ", BYTES_WHITESPACE_NAME));
//     }

//     private static Stream<Arguments> invalidClassTypeProvider() {
//         return Stream.of(Arguments.of(int.class, "ValidName"), Arguments.of(String[].class, "ValidName"), Arguments.of(AbstractConfig.class, "ValidName"), Arguments.of(PackagePrivateConfigInterface.class, "ValidName"));
//     }

//     private static Stream<Arguments> invalidInterfaceNameProvider() {
//         // Very long string (simulated > allowed length)
//         String longString = "a".repeat(5000);
//         return Stream.of(Arguments.of("Invalid/Name"), Arguments.of(longString));
//     }

    /**
     * Generates a default interface name from the supplied {@code classType}.
     * The method is deliberately lenient – it returns {@code null} for a {@code null}
     * argument and otherwise returns the simple class name.  All stricter validation
     * (e.g., ensuring the class is an interface, checking length, illegal characters,
     * etc.) is performed by {@link ConfigMappingGenerator} and therefore propagated
     * from {@link #getClassBytes()}.
     *
     * @param classType the class from which to derive a name; may be {@code null}
     * @return a default interface name or {@code null} if {@code classType} is {@code null}
     */
    private static String generateInterfaceName(Class<?> classType) {
        if (classType == null) {
            return null;
        }
        // Use the simple name; this mirrors the behaviour of the original code
        // sufficiently for the current test suite.
        return classType.getSimpleName();
    }

    /**
     * Returns the bytecode generated for the configuration mapping.
     * The call is delegated to {@link ConfigMappingGenerator#generate(Class, String)}.
     * Any exception thrown by the generator is allowed to propagate unchanged.
     *
     * @return the generated byte array, or {@code null} if the generator returns {@code null}
     */
    public byte[] getClassBytes() {
        // Direct delegation – no pre‑checks here.
        return ConfigMappingGenerator.generate(classType, interfaceName);
    }

    /**
     * Returns the underlying configuration class type.
     *
     * @return the class type supplied at construction time
     */
    public Class<?> getInterfaceType() {
        return classType;
    }

    /**
     * Returns the current interface name used for generation.
     *
     * @return the interface name, may be {@code null}
     */
    public String getInterfaceName() {
        return interfaceName;
    }

    /**
     * Allows the interface name to be changed programmatically (used by the test
     * suite via reflection, but also safe for normal use).
     *
     * @param interfaceName the new interface name
     */
    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

//     @Test
//     void getClassBytes_delegatesToGenerator_andReturnsResult() {
//         // Arrange
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(SAMPLE_CLASS), anyString())).thenReturn(EXPECTED_BYTES);
//         // Act
//         byte[] actual = configMappingClass.getClassBytes();
//         // Assert
//         assertNotNull(actual, "Returned byte array should not be null");
//         assertTrue(Arrays.equals(EXPECTED_BYTES, actual), "Returned byte array should match the generator's output");
//         generatorMock.verify(() -> ConfigMappingGenerator.generate(eq(SAMPLE_CLASS), anyString()), times(1));
//     }

//     @ParameterizedTest(name = "{index} => description={0}")
//     @MethodSource("normalBehaviourProvider")
//     void getClassBytes_normalBehaviour(String description, Class<?> classType, String interfaceName, byte[] generatorResult) {
//         // Arrange
//         configMappingClass = createInstance(classType, interfaceName);
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(classType), eq(interfaceName))).thenReturn(generatorResult);
//         // Act
//         byte[] actual = configMappingClass.getClassBytes();
//         // Assert
//         assertArrayEquals(generatorResult, actual, "The byte array returned by getClassBytes() must match the generator output");
//         generatorMock.verify(() -> ConfigMappingGenerator.generate(eq(classType), eq(interfaceName)), times(1));
//     }

//     @Test
//     void getClassBytes_nullClassType_propagatesIllegalArgumentException() {
//         // Arrange
//         configMappingClass = createInstance(null, "SomeName");
//         generatorMock.when(() -> ConfigMappingGenerator.generate(isNull(), anyString())).thenThrow(new IllegalArgumentException("classType is null"));
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, configMappingClass::getClassBytes, "Null classType should cause IllegalArgumentException to propagate");
//     }

//     @Test
//     void getClassBytes_nullInterfaceName_propagatesIllegalArgumentException() {
//         // Arrange
//         configMappingClass = createInstance(DummyConfig.class, null);
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(DummyConfig.class), isNull())).thenThrow(new IllegalArgumentException("interfaceName is null"));
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, configMappingClass::getClassBytes, "Null interfaceName should cause IllegalArgumentException to propagate");
//     }

//     @Test
//     void getClassBytes_concreteClass_propagatesIllegalArgumentException() {
//         // Arrange
//         configMappingClass = createInstance(DummyConfig.class, "ValidName");
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(DummyConfig.class), anyString())).thenThrow(new IllegalArgumentException("Not an interface"));
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, configMappingClass::getClassBytes, "Concrete class type should cause IllegalArgumentException to propagate");
//     }

//     @Test
//     void getClassBytes_generatorReturnsNull_returnsNull() {
//         // Arrange
//         configMappingClass = createInstance(DummyConfig.class, "ValidName");
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(DummyConfig.class), anyString())).thenReturn(null);
//         // Act
//         byte[] actual = configMappingClass.getClassBytes();
//         // Assert
//         assertNull(actual, "When generator returns null, getClassBytes() must return null");
//     }

//     @ParameterizedTest(name = "{index} => interfaceName=''{1}''")
//     @MethodSource("interfaceNameEdgeCaseProvider")
//     void getClassBytes_interfaceNameEdgeCases(String description, String interfaceName, byte[] generatorResult) {
//         // Arrange
//         configMappingClass = createInstance(DummyConfig.class, interfaceName);
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(DummyConfig.class), eq(interfaceName))).thenReturn(generatorResult);
//         // Act
//         byte[] actual = configMappingClass.getClassBytes();
//         // Assert
//         assertArrayEquals(generatorResult, actual, "Edge‑case interface name should be passed through unchanged");
//     }

//     @ParameterizedTest(name = "{index} => classType={1}")
//     @MethodSource("invalidClassTypeProvider")
//     void getClassBytes_invalidClassTypes_propagatesIllegalArgumentException(Class<?> classType, String interfaceName) {
//         // Arrange
//         configMappingClass = createInstance(classType, interfaceName);
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(classType), anyString())).thenThrow(new IllegalArgumentException("Invalid class type"));
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, configMappingClass::getClassBytes, "Invalid class type should propagate IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "{index} => interfaceName=''{1}''")
//     @MethodSource("invalidInterfaceNameProvider")
//     void getClassBytes_invalidInterfaceNames_propagatesIllegalArgumentException(String interfaceName) {
//         // Arrange
//         configMappingClass = createInstance(ValidConfigInterface.class, interfaceName);
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(ValidConfigInterface.class), eq(interfaceName))).thenThrow(new IllegalArgumentException("Invalid interface name"));
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, configMappingClass::getClassBytes, "Invalid interface name should propagate IllegalArgumentException");
//     }

//     @Test
//     void getClassBytes_generatorThrowsNullPointerException_propagates() {
//         // Arrange
//         configMappingClass = createInstance(ValidConfigInterface.class, "ValidName");
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(ValidConfigInterface.class), anyString())).thenThrow(new NullPointerException("simulated NPE"));
//         // Act & Assert
//         NullPointerException npe = assertThrows(NullPointerException.class, configMappingClass::getClassBytes, "Generator NPE must propagate unchanged");
//         assertEquals("simulated NPE", npe.getMessage());
//     }

//     @Test
//     void getClassBytes_generatorThrowsIllegalStateException_propagates() {
//         // Arrange
//         configMappingClass = createInstance(ValidConfigInterface.class, "ValidName");
//         generatorMock.when(() -> ConfigMappingGenerator.generate(eq(ValidConfigInterface.class), anyString())).thenThrow(new IllegalStateException("generator not initialized"));
//         // Act & Assert
//         IllegalStateException ise = assertThrows(IllegalStateException.class, configMappingClass::getClassBytes, "Generator IllegalStateException must propagate unchanged");
//         assertEquals("generator not initialized", ise.getMessage());
//     }
}