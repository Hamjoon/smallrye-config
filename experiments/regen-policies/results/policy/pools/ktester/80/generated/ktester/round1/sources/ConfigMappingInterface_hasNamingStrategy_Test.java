package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_hasNamingStrategy_Test {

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

    @Test
    void hasNamingStrategy_returnsTrueWhenAnnotationPresent() {
        // Obtain the metadata representation for the annotated interface.
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithNamingStrategy.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertTrue(mapping.hasNamingStrategy(), "hasNamingStrategy() must return true for an interface annotated with @ConfigMapping");
    }

    @Test
    void hasNamingStrategy_returnsFalseWhenAnnotationAbsent() {
        // Obtain the metadata representation for the non‑annotated interface.
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithoutNamingStrategy.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertFalse(mapping.hasNamingStrategy(), "hasNamingStrategy() must return false for an interface without @ConfigMapping");
    }

    @Test
    void hasNamingStrategy_returnsTrueWhenAnnotationPresent_onInterface() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithNamingStrategy.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertTrue(mapping.hasNamingStrategy(), "hasNamingStrategy() must return true for an interface annotated with @ConfigMapping");
    }

    @Test
    void hasNamingStrategy_returnsFalseWhenAnnotationAbsent_onInterface() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithoutNamingStrategy.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertFalse(mapping.hasNamingStrategy(), "hasNamingStrategy() must return false for an interface without @ConfigMapping");
    }

    @Test
    void hasNamingStrategy_returnsFalseWhenAnnotationAbsent_onSubInterface() {
        // The sub‑interface does not carry the annotation itself.
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(SubWithoutAnnotation.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertFalse(mapping.hasNamingStrategy(), "hasNamingStrategy() must return false when the concrete interface lacks @ConfigMapping, even if a super‑interface is annotated");
    }

    @Test
    void hasNamingStrategy_returnsTrueWhenAnnotationPresent_onClass() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(AnnotatedClass.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertTrue(mapping.hasNamingStrategy(), "hasNamingStrategy() must return true for a concrete class annotated with @ConfigMapping");
    }

    @Test
    void hasNamingStrategy_returnsFalseWhenAnnotationAbsent_onClass() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(NonAnnotatedClass.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertFalse(mapping.hasNamingStrategy(), "hasNamingStrategy() must return false for a concrete class without @ConfigMapping");
    }

    @Test
    void hasNamingStrategy_returnsFalseForDynamicProxyImplementingAnnotatedInterface() {
        // Create a JDK dynamic proxy that implements an annotated interface.
        InvocationHandler handler = (proxy, method, args) -> null;
        Object proxyInstance = Proxy.newProxyInstance(ConfigMappingInterface_hasNamingStrategy_Test.class.getClassLoader(), new Class<?>[] { WithNamingStrategy.class }, handler);
        Class<?> proxyClass = proxyInstance.getClass();
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(proxyClass);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertFalse(mapping.hasNamingStrategy(), "hasNamingStrategy() must return false for a proxy class that does not itself carry @ConfigMapping");
    }

    @Test
    void hasNamingStrategy_returnsTrueWhenAnnotationPresent_onChildAnnotatedInterface() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(ChildAnnotated.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertTrue(mapping.hasNamingStrategy(), "hasNamingStrategy() must return true when the concrete interface is annotated, regardless of its super‑interfaces");
    }

    @Test
    void hasNamingStrategy_returnsTrueWhenOtherAnnotationsArePresent() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(AnnotatedInterfaceWithOtherAnnotations.class);
        assertNotNull(mapping, "Mapping instance should not be null");
        assertTrue(mapping.hasNamingStrategy(), "hasNamingStrategy() must ignore unrelated annotations and return true when @ConfigMapping is present");
    }

    @Test
    void hasNamingStrategy_throwsNullPointerExceptionWhenInterfaceIsNull() {
        // The static factory should reject a null argument – we assert the NPE.
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getConfigurationInterface(null), "Calling getConfigurationInterface(null) should throw NullPointerException");
    }
}
