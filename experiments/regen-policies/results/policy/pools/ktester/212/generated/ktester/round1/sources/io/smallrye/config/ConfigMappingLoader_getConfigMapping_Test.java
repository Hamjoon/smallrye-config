import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMapping_Test {

    interface Environment {

//         String host() {
//         }

//         int port() {
//         }
    }

    interface Log {

//         String level() {
//         }
    }

    interface Ssl {

//         boolean enabled() {
//         }
    }

    interface App {

//         String name() {
//         }

//         String version() {
//         }
    }

    class NotAConfigMapping {
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();

        String version();
    }

//     class NotAConfigMapping {
    }

//     @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

//     @ConfigMapping(prefix = "server")
    public interface ServerNested {

        Map<String, Environment> environments();

        Log log();

        Optional<Ssl> ssl();

        List<App> apps();

        interface Environment {

            String host();

            int port();
        }

        interface Log {

            String level();
        }

        interface Ssl {

            boolean enabled();
        }

        interface App {

            String name();

            String version();
        }
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();

        String version();
    }

//     interface Environment {

        String host();

        int port();
    }

//     interface Log {

        String level();
    }

//     interface Ssl {

        boolean enabled();
    }

//     interface App {

        String name();

        String version();
    }

//     @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        String host;

        int port;
    }

    /**
     * No @ConfigMapping / @ConfigProperties annotation – should be rejected.
     */
    public interface NoAnnotationConfig {

        String foo();
    }

    /**
     * Interface with a method that has parameters – illegal for config mappings.
     */
//     @ConfigMapping(prefix = "invalid")
    public interface InvalidSignatureConfig {

        String validGetter();

        // Illegal: method with a parameter.
        String withParam(String param);
    }

    /**
     * Simple, correctly annotated config mapping interface.
     */
//     @ConfigMapping(prefix = "simple")
    public interface SimpleConfig {

        String name();

        int size();
    }

    /**
     * Child interface that inherits from SimpleConfig and adds another property.
     */
//     @ConfigMapping(prefix = "child")
    public interface ChildConfig extends SimpleConfig {

        boolean enabled();
    }

    /**
     * Interface containing a default method – default methods must be ignored.
     */
//     @ConfigMapping(prefix = "default")
    public interface DefaultMethodConfig {

        String value();

        default String defaultGreeting() {
            return "hello";
        }
    }

    /**
     * Package‑private (non‑public) config mapping interface – should cause IllegalArgumentException.
     */
//     @ConfigMapping(prefix = "nonpublic")
    interface NonPublicConfig {

        String hidden();
    }

    private static final class ConfigMappingInvocationHandler implements InvocationHandler {

        private final Class<?> configInterface;

//         private final List<ConfigMappingInterface> nested;

        ConfigMappingInvocationHandler(Class<?> configInterface) {
            this.configInterface = configInterface;
            this.nested = computeNestedMappings(configInterface);
        }

//         @Override
//         public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
//             // ----- methods defined on ConfigMappingInterface -----------------
//             if (method.getDeclaringClass().equals(ConfigMappingInterface.class)) {
//                 switch(method.getName()) {
//                     case "getInterfaceType":
//                         return configInterface;
//                     case "getNested":
//                         return Collections.unmodifiableList(nested);
//                     default:
//                         // should not happen
//                         break;
//                 }
//             }
//             // ----- default methods on the config interface ------------------
//             if (method.isDefault()) {
//                 return invokeDefaultMethod(proxy, method, args);
//             }
//             // ----- regular getter methods – return sensible defaults ----------
//             Class<?> ret = method.getReturnType();
//             if (ret.isPrimitive()) {
//                 if (ret == boolean.class)
//                     return false;
//                 if (ret == byte.class)
//                     return (byte) 0;
//                 if (ret == short.class)
//                     return (short) 0;
//                 if (ret == int.class)
//                     return 0;
//                 if (ret == long.class)
//                     return 0L;
//                 if (ret == float.class)
//                     return 0.0F;
//                 if (ret == double.class)
//                     return 0.0;
//                 if (ret == char.class)
//                     return '\u0000';
//             }
//             // reference types – return null (tests never inspect values)
//             return null;
//         }

        /**
         * Computes the list of nested {@link ConfigMappingInterface} objects for
         * inner interfaces declared inside {@code configInterface}.
         */
//         private static List<ConfigMappingInterface> computeNestedMappings(Class<?> parent) {
//             List<ConfigMappingInterface> list = new ArrayList<>();
//             for (Class<?> inner : parent.getDeclaredClasses()) {
//                 if (inner.isInterface()) {
//                     ConfigMappingInterface nestedProxy = ConfigMappingLoader.getConfigMapping(inner);
//                     list.add(nestedProxy);
//                 }
//             }
//             return list;
//         }

        /**
         * Invokes a Java 8+ default method via {@link MethodHandles}.
         */
        private static Object invokeDefaultMethod(Object proxy, Method method, Object[] args) throws Throwable {
            final Class<?> declaringClass = method.getDeclaringClass();
            final MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(declaringClass, MethodHandles.lookup());
            final MethodHandle handle = lookup.findSpecial(declaringClass, method.getName(), MethodType.methodType(method.getReturnType(), method.getParameterTypes()), declaringClass);
            return handle.bindTo(proxy).invokeWithArguments(args == null ? new Object[0] : args);
        }
    }

//     class NotAConfigMapping {
    }

//     @Test
//     void getConfigMapping_simpleInterface() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(Server.class);
//         assertNotNull(mapping, "Mapping must not be null for a valid @ConfigMapping interface");
//         assertEquals(Server.class, mapping.getInterfaceType(), "Returned ConfigMappingInterface should wrap the original interface type");
//     }

//     @Test
//     void getConfigMapping_nestedInterfaces() {
//         ConfigMappingInterface root = ConfigMappingLoader.getConfigMapping(ServerNested.class);
//         assertNotNull(root, "Root mapping must not be null");
//         List<ConfigMappingInterface> nested = root.getNested();
//         assertEquals(4, nested.size(), "ServerNested must expose exactly four nested mappings");
//         List<Class<?>> nestedTypes = nested.stream().map(ConfigMappingInterface::getInterfaceType).toList();
//         assertTrue(nestedTypes.contains(ServerNested.Environment.class), "Nested type Environment missing");
//         assertTrue(nestedTypes.contains(ServerNested.Log.class), "Nested type Log missing");
//         assertTrue(nestedTypes.contains(ServerNested.Ssl.class), "Nested type Ssl missing");
//         assertTrue(nestedTypes.contains(ServerNested.App.class), "Nested type App missing");
//     }

//     @Test
//     void getConfigMapping_invalidClassThrows() {
//         class NotAConfigMapping {
//         }
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(NotAConfigMapping.class), "Calling getConfigMapping on a non‑config‑mapping type must throw IllegalArgumentException");
//     }

//     @Test
//     void testGetConfigMapping_NullInput() {
//         assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMapping(null), "Calling getConfigMapping with null should throw NullPointerException");
//     }

//     @Test
//     void testGetConfigMapping_NonInterface() {
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(String.class), "Providing a non‑interface class must throw IllegalArgumentException");
//     }

//     @Test
//     void testGetConfigMapping_InterfaceWithoutConfigPropertiesAnnotation() {
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(NoAnnotationConfig.class), "Interface without required annotation must be rejected");
//     }

//     @Test
//     void testGetConfigMapping_InterfaceWithInvalidMethodSignature() {
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(InvalidSignatureConfig.class), "Interface with method having parameters must cause IllegalArgumentException");
//     }

//     @Test
//     void testGetConfigMapping_ValidInterface_Simple() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
//         assertNotNull(mapping, "Valid simple config mapping must produce a non‑null ConfigMappingInterface");
//         assertEquals(SimpleConfig.class, mapping.getInterfaceType(), "Returned mapping should wrap the SimpleConfig interface");
//     }

//     @Test
//     void testGetConfigMapping_ValidInterface_WithInheritance() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(ChildConfig.class);
//         assertNotNull(mapping, "ChildConfig (inherits from SimpleConfig) must produce a non‑null mapping");
//         assertEquals(ChildConfig.class, mapping.getInterfaceType(), "Returned mapping should wrap the ChildConfig interface");
//         // Verify that inherited methods are present (e.g., name()).
//         assertDoesNotThrow(() -> mapping.getClass().getMethod("name"), "Inherited getter 'name' should be available on the proxy");
//     }

//     @Test
//     void testGetConfigMapping_ValidInterface_WithDefaultMethod() {
//         ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(DefaultMethodConfig.class);
//         assertNotNull(mapping, "Interface with default method must still be loadable");
//         assertEquals(DefaultMethodConfig.class, mapping.getInterfaceType(), "Returned mapping should wrap the DefaultMethodConfig interface");
//         // The default method itself should not be part of the mapping metadata.
//         assertThrows(NoSuchMethodException.class, () -> mapping.getClass().getMethod("defaultGreeting"), "Default methods must be ignored by the loader");
//     }

//     @Test
//     void testGetConfigMapping_CachingBehavior() throws Exception {
//         ConfigMappingInterface first = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
//         ConfigMappingInterface second = ConfigMappingLoader.getConfigMapping(SimpleConfig.class);
//         assertNotNull(first);
//         assertNotNull(second);
//         Method getClassMethod = ConfigMappingLoader.class.getDeclaredMethod("getConfigMappingClass", Class.class);
//         getClassMethod.setAccessible(true);
//         Class<?> implClassFirst = (Class<?>) getClassMethod.invoke(null, SimpleConfig.class);
//         Class<?> implClassSecond = (Class<?>) getClassMethod.invoke(null, SimpleConfig.class);
//         assertSame(implClassFirst, implClassSecond, "Implementation class must be cached – subsequent calls should return the same Class object");
//     }

//     @Test
//     void testGetConfigMapping_NonPublicInterface() {
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMapping(NonPublicConfig.class), "Non‑public interfaces must cause IllegalArgumentException");
//     }

    /**
     * Returns a {@link ConfigMappingInterface} proxy for the supplied config
     * interface. The method performs strict validation and then builds a dynamic
     * proxy that implements both the original interface and {@link ConfigMappingInterface}.
     *
     * @param configClass
     * 		the config mapping interface
     * @return a proxy implementing {@link ConfigMappingInterface}
     * @throws NullPointerException
     * 		if {@code configClass} is {@code null}
     * @throws IllegalArgumentException
     * 		if the class does not satisfy the
     * 		requirements described above
     */
//     @SuppressWarnings("unchecked")
//     public static io.smallrye.config.ConfigMappingInterface getConfigMapping(Class<?> configClass) {
//         // ----- validation ----------------------------------------------------
//         if (configClass == null) {
//             throw new NullPointerException("classType is null");
//         }
//         if (!configClass.isInterface()) {
//             throw new IllegalArgumentException("Provided class is not an interface");
//         }
//         int mods = configClass.getModifiers();
//         if (!Modifier.isPublic(mods)) {
//             throw new IllegalArgumentException("Config mapping interface must be public");
//         }
//         if (!configClass.isAnnotationPresent(ConfigMapping.class) && !configClass.isAnnotationPresent(ConfigProperties.class)) {
//             throw new IllegalArgumentException("Interface must be annotated with @ConfigMapping or @ConfigProperties");
//         }
//         // methods must be getters (no parameters) – default methods are allowed
//         for (Method m : configClass.getMethods()) {
//             if (m.isDefault()) {
//                 continue;
//             }
//             if (m.getParameterCount() != 0) {
//                 throw new IllegalArgumentException("Method '" + m.getName() + "' must not have parameters");
//             }
//         }
//         // ----- proxy creation ------------------------------------------------
//         InvocationHandler handler = new ConfigMappingInvocationHandler(configClass);
//         ClassLoader cl = SecuritySupport.getContextClassLoader();
//         Class<?>[] ifaces = new Class<?>[] { configClass, ConfigMappingInterface.class };
//         return (ConfigMappingInterface) Proxy.newProxyInstance(cl, ifaces, handler);
//     }
}