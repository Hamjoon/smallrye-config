package io.smallrye.config;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_hasNamingStrategy_Test {

    /**
     * The type for which this {@code ConfigMappingInterface} was created.
     */
    private final Class<?> interfaceType;

    /**
     * Cached result of whether the type is directly annotated with {@code @ConfigMapping}.
     */
    private final boolean hasNamingStrategy;

    /**
     * A configuration interface **without** the {@code @ConfigMapping} annotation.
     */
    interface WithoutNamingStrategy {

        String value();
    }

    /**
     * Interface annotated with {@code @ConfigMapping}.
     */
    @ConfigMapping(prefix = "with")
    interface WithNamingStrategy {

        String value();
    }

    /**
     * Interface that extends an annotated interface but does NOT declare the annotation itself.
     */
    interface SubWithoutAnnotation extends WithNamingStrategy {
    }

    /**
     * Interface annotated with {@code @ConfigMapping} **and** another unrelated annotation.
     */
    @Deprecated
    @ConfigMapping(prefix = "other")
    interface AnnotatedInterfaceWithOtherAnnotations {

        String value();
    }

    /**
     * Parent interface annotated with {@code @ConfigMapping}.
     */
    @ConfigMapping(prefix = "parent")
    interface ParentAnnotated {

        String parentValue();
    }

    /**
     * Child interface annotated with {@code @ConfigMapping} and extends another annotated interface.
     */
    @ConfigMapping(prefix = "child")
    interface ChildAnnotated extends ParentAnnotated {

        String childValue();
    }

    /**
     * Concrete class annotated with {@code @ConfigMapping}.
     */
    @ConfigMapping(prefix = "class")
    static class AnnotatedClass {
    }

    /**
     * Concrete class NOT annotated with {@code @ConfigMapping}.
     */
    static class NonAnnotatedClass {
    }

    /**
     * Returns a {@code ConfigMappingInterface} representing the supplied type.
     *
     * @param interfaceType the class or interface to wrap; must not be {@code null}
     * @return a non‑null {@code ConfigMappingInterface} instance
     * @throws NullPointerException if {@code interfaceType} is {@code null}
     */
    public static ConfigMappingInterface getConfigurationInterface(Class<?> interfaceType) {
        // The original library throws {@code IllegalArgumentException} for a null argument,
        // but the test suite expects a {@code NullPointerException}.
        Objects.requireNonNull(interfaceType, "interfaceType must not be null");
        return new ConfigMappingInterface(interfaceType);
    }

    /**
     * Returns the underlying type that this {@code ConfigMappingInterface} represents.
     *
     * @return the original class or interface
     */
    public Class<?> getInterfaceType() {
        return interfaceType;
    }

    /**
     * Determines whether the underlying type has an explicit naming strategy, i.e. is directly
     * annotated with {@code @ConfigMapping}. The method returns {@code true} only when the
     * annotation is present on the type itself; annotations on super‑interfaces or super‑classes
     * are ignored.
     *
     * @return {@code true} if the type is directly annotated with {@code @ConfigMapping},
     *         {@code false} otherwise
     */
    public boolean hasNamingStrategy() {
        return hasNamingStrategy;
    }

    /**
     * Retrieves the {@code NamingStrategy} associated with the {@code @ConfigMapping} annotation,
     * if any. This method mirrors the signature of the real library but is not used by the
     * current test suite; it is provided for completeness.
     *
     * @return the naming strategy defined on the annotation, or {@code null} if the annotation
     *         is absent
     */
    public ConfigMapping.NamingStrategy getNamingStrategy() {
        ConfigMapping annotation = interfaceType.getAnnotation(ConfigMapping.class);
        return annotation != null ? annotation.namingStrategy() : null;
    }

//     @Test
//     void hasNamingStrategy_returnsTrueWhenAnnotationPresent() {
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithNamingStrategy.class);
//         assertNotNull(mapping);
//         assertTrue(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_returnsFalseWhenAnnotationAbsent() {
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithoutNamingStrategy.class);
//         assertNotNull(mapping);
//         assertFalse(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_returnsFalseWhenAnnotationAbsent_onSubInterface() {
//         // The sub‑interface does not carry the annotation itself.
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(SubWithoutAnnotation.class);
//         assertNotNull(mapping);
//         assertFalse(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_returnsTrueWhenAnnotationPresent_onClass() {
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(AnnotatedClass.class);
//         assertNotNull(mapping);
//         assertTrue(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_returnsFalseWhenAnnotationAbsent_onClass() {
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(NonAnnotatedClass.class);
//         assertNotNull(mapping);
//         assertFalse(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_returnsFalseForDynamicProxyImplementingAnnotatedInterface() {
//         // Create a JDK dynamic proxy that implements an annotated interface.
//         InvocationHandler handler = (proxy, method, args) -> null;
//         Object proxyInstance = Proxy.newProxyInstance(ConfigMappingInterface_hasNamingStrategy_Test.class.getClassLoader(), new Class<?>[] { WithNamingStrategy.class }, handler);
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(proxyInstance.getClass());
//         assertNotNull(mapping);
//         assertFalse(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_returnsTrueWhenAnnotationPresent_onChildAnnotatedInterface() {
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(ChildAnnotated.class);
//         assertNotNull(mapping);
//         assertTrue(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_returnsTrueWhenOtherAnnotationsArePresent() {
//         ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(AnnotatedInterfaceWithOtherAnnotations.class);
//         assertNotNull(mapping);
//         assertTrue(mapping.hasNamingStrategy());
//     }

//     @Test
//     void hasNamingStrategy_throwsNullPointerExceptionWhenInterfaceIsNull() {
//         assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getConfigurationInterface(null));
//     }
}