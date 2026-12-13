import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Opcodes;
// import org.objectweb.asm.util.Textifier;

@ExtendWith(MockitoExtension.class)
class ConfigMappingGenerator_generate_2_Test {

    class NoPublicFields {

        private boolean flag = true;
    }

    class NoDefaultConstructor {

        private final String value;

        NoDefaultConstructor(String value) {
            this.value = value;
        }
    }

//     class NoPublicFields {

        private boolean flag = true;
    }

//     class NoDefaultConstructor {

        private final String value;

        NoDefaultConstructor(String value) {
            this.value = value;
        }
    }

    public static class ClassWithWithNameAndWithDefault {

//         @WithName("custom")
//         @WithDefault("default-value")
        String customField;
    }

    public static class ClassWithConfigPropertyNameAndDefault {

        @ConfigProperty(name = "my.prop", defaultValue = "42")
        String prop;
    }

    public static class ClassWithConfigPropertyOnlyName {

        @ConfigProperty(name = "my.prop")
        String prop;
    }

    public static class ClassWithInitializedField {

        int initialized = 123;
    }

    public static class ClassWithNullObjectField {

        Object obj = null;
    }

    public static class ClassWithVariousModifiers {

        public String publicField = "pub";

        static String STATIC_FIELD = "static";

        volatile int VOLATILE_FIELD = 1;

        final double FINAL_FIELD = 2.0;
    }

    public static class ClassWithPrivateField {

        private String privateField = "secret";
    }

    public static class ClassWithPrimitiveFields {

        boolean b;

        byte by;

        char c;

        short s;

        int i;

        float f;

        long l;

        double d;
    }

    @ConfigProperties(prefix = "my.prefix")
    public static class ClassAnnotatedWithConfigProperties {

        public String foo;
    }

    public static class ClassWithoutConfigProperties {

        public String foo;
    }

    public static class ClassWithoutNoArgConstructor {

        ClassWithoutNoArgConstructor(String s) {
        }
    }

    public static class ClassWithThrowingConstructor {

        public ClassWithThrowingConstructor() {
            throw new RuntimeException("boom");
        }
    }

    public abstract static class AbstractConfigClass {

        public String foo;
    }

    public static class ClassWithPublicField {

        public String foo;
    }

    /**
     * A minimal configuration class used as the source for byte‑code generation.
     * It contains a public field (so the generator will emit a simple getter) and
     * a private field (to exercise the reflective field‑setting path).
     */
    public static class SimpleConfig {

        public String publicField = "defaultPublic";

        private int privateField = 42;
    }

//     class NoPublicFields {

        private boolean flag = true;
    }

//     class NoDefaultConstructor {

        private final String value;

        NoDefaultConstructor(String value) {
            this.value = value;
        }
    }

    /**
     * Returns {@code true} if the generated class contains a method with the given
     * name that is annotated with the supplied annotation descriptor.
     *
     * @param classBytes
     * 		generated class bytes
     * @param methodName
     * 		name of the method to look for
     * @param annotationDesc
     * 		descriptor of the annotation (e.g. "Lio/smallrye/config/WithName;")
     * @return {@code true} if the annotation is present on the method
     */
    private static boolean methodHasAnnotation(byte[] classBytes, String methodName, String annotationDesc) {
        final boolean[] found = new boolean[] { false };
        ClassReader cr = new ClassReader(classBytes);
        cr.accept(new ClassVisitor(Opcodes.ASM9) {

            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                if (!name.equals(methodName)) {
                    return super.visitMethod(access, name, descriptor, signature, exceptions);
                }
                return new MethodVisitor(Opcodes.ASM9) {

                    @Override
                    public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                        if (desc.equals(annotationDesc)) {
                            found[0] = true;
                        }
                        return super.visitAnnotation(desc, visible);
                    }
                };
            }
        }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return found[0];
    }

    /**
     * Returns the raw byte‑code of the generated method named {@code methodName}
     * as a {@link String}. The string is built from the textual representation of
     * the method's byte‑code instructions (using ASM's {@link Textifier}).
     *
     * @param classBytes
     * 		generated class bytes
     * @param methodName
     * 		name of the method to extract
     * @return textual representation of the method's byte‑code
     * @throws IOException
     * 		if ASM fails to read the class
     */
//     private static String getMethodBytecodeAsString(byte[] classBytes, String methodName) throws IOException {
//         StringBuilder sb = new StringBuilder();
//         ClassReader cr = new ClassReader(classBytes);
//         cr.accept(new ClassVisitor(Opcodes.ASM9) {
// 
//             @Override
//             public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
//                 if (!name.equals(methodName)) {
//                     return super.visitMethod(access, name, descriptor, signature, exceptions);
//                 }
//                 return new MethodVisitor(Opcodes.ASM9) {
// 
//                     final Textifier textifier = new Textifier();
// 
//                     @Override
//                     public void visitInsn(int opcode) {
//                         textifier.visitInsn(opcode);
//                     }
// 
//                     @Override
//                     public void visitIntInsn(int opcode, int operand) {
//                         textifier.visitIntInsn(opcode, operand);
//                     }
// 
//                     @Override
//                     public void visitVarInsn(int opcode, int var) {
//                         textifier.visitVarInsn(opcode, var);
//                     }
// 
//                     @Override
//                     public void visitTypeInsn(int opcode, String type) {
//                         textifier.visitTypeInsn(opcode, type);
//                     }
// 
//                     @Override
//                     public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
//                         textifier.visitFieldInsn(opcode, owner, name, descriptor);
//                     }
// 
//                     @Override
//                     public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
//                         textifier.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
//                     }
// 
//                     @Override
//                     public void visitEnd() {
//                         textifier.visitEnd();
//                         StringWriter sw = new StringWriter();
//                         PrintWriter pw = new PrintWriter(sw);
//                         textifier.print(pw);
//                         pw.flush();
//                         sb.append(sw.toString());
//                     }
//                 };
//             }
//         }, ClassReader.SKIP_DEBUG);
//         return sb.toString();
//     }

    /**
     * Checks whether the generated class's {@code map()} method contains a given
     * substring (used for simple opcode/constant checks).
     *
     * @param classBytes
     * 		generated class bytes
     * @param needle
     * 		substring to look for
     * @return {@code true} if the substring is present
     */
    private static boolean mapMethodContains(byte[] classBytes, String needle) throws IOException {
        String mapCode = getMethodBytecodeAsString(classBytes, "map");
        return mapCode.contains(needle);
    }

//     @Test
//     void generate_shouldReturnNonEmptyByteArray_forSimpleConfigClass() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.SimpleConfig.class;
//         String interfaceName = "io.smallrye.config.GeneratedSimpleConfig";
//         // when
//         byte[] result = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         assertNotNull(result, "Generated byte array must not be null");
//         assertTrue(result.length > 0, "Generated byte array must contain data");
//     }

//     @Test
//     void generate_shouldHandleClassWithoutPublicFields() {
//         // given
//         class NoPublicFields {
// 
//             private boolean flag = true;
//         }
//         Class<?> classType = NoPublicFields.class;
//         String interfaceName = "io.smallrye.config.GeneratedNoPublicFields";
//         // when
//         byte[] result = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         assertNotNull(result, "Generated byte array must not be null even when no public fields exist");
//         assertTrue(result.length > 0, "Generated byte array must contain data");
//     }

//     @Test
//     void generate_shouldThrowIllegalStateException_whenClassCannotBeInstantiated() {
//         // given
//         class NoDefaultConstructor {
// 
//             private final String value;
// 
//             NoDefaultConstructor(String value) {
//                 this.value = value;
//             }
//         }
//         Class<?> classType = NoDefaultConstructor.class;
//         String interfaceName = "io.smallrye.config.GeneratedNoDefaultConstructor";
//         // when / then
//         IllegalStateException exception = assertThrows(IllegalStateException.class, () -> ConfigMappingGenerator.generate(classType, interfaceName));
//         assertNotNull(exception.getCause(), "The cause of the IllegalStateException should be the original reflection exception");
//     }

//     @Test
//     void generate_ShouldAdd_WithName_And_WithDefault_Annotations() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithWithNameAndWithDefault.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         assertNotNull(bytes);
//         // Method name equals field name
//         assertTrue(methodHasAnnotation(bytes, "customField", "Lio/smallrye/config/WithName;"), "Method should be annotated with @WithName");
//         assertTrue(methodHasAnnotation(bytes, "customField", "Lio/smallrye/config/WithDefault;"), "Method should be annotated with @WithDefault");
//     }

//     @Test
//     void generate_ShouldTranslate_ConfigProperty_To_WithName_And_WithDefault() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithConfigPropertyNameAndDefault.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         assertTrue(methodHasAnnotation(bytes, "prop", "Lio/smallrye/config/WithName;"), "Method should have @WithName derived from ConfigProperty.name");
//         assertTrue(methodHasAnnotation(bytes, "prop", "Lio/smallrye/config/WithDefault;"), "Method should have @WithDefault derived from ConfigProperty.defaultValue");
//     }

//     @Test
//     void generate_ShouldOnlyAdd_WithName_When_ConfigPropertyHasNoDefault() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithConfigPropertyOnlyName.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         assertTrue(methodHasAnnotation(bytes, "prop", "Lio/smallrye/config/WithName;"), "Method should have @WithName");
//         assertFalse(methodHasAnnotation(bytes, "prop", "Lio/smallrye/config/WithDefault;"), "Method should NOT have @WithDefault when ConfigProperty.defaultValue is UNCONFIGURED_VALUE");
//     }

//     @Test
//     void generate_ShouldInfer_WithDefault_From_Initialized_Primitive_Field() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithInitializedField.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         assertTrue(methodHasAnnotation(bytes, "initialized", "Lio/smallrye/config/WithDefault;"), "Method should be annotated with @WithDefault('123') inferred from field initializer");
//     }

//     @Test
//     void generate_ShouldNotAdd_WithDefault_For_Null_Object_Field() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithNullObjectField.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         assertFalse(methodHasAnnotation(bytes, "obj", "Lio/smallrye/config/WithDefault;"), "Method should NOT be annotated with @WithDefault for a null object field");
//     }

//     @Test
//     void generate_ShouldIgnore_Static_Volatile_Final_In_Constructor() throws IOException {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithVariousModifiers.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         // The constructor (method "map") must NOT contain any reference to the ignored fields.
//         assertFalse(mapMethodContains(bytes, "STATIC_FIELD"), "Constructor should not reference static field");
//         assertFalse(mapMethodContains(bytes, "VOLATILE_FIELD"), "Constructor should not reference volatile field");
//         assertFalse(mapMethodContains(bytes, "FINAL_FIELD"), "Constructor should not reference final field");
//         // Public field should be assigned via PUTFIELD (no reflection)
//         assertTrue(mapMethodContains(bytes, "PUTFIELD"), "Constructor should contain PUTFIELD for the public field");
//     }

//     @Test
//     void generate_ShouldUse_Reflection_For_Private_Field() throws IOException {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithPrivateField.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then
//         // The constructor should contain reflective calls:
//         // - Class.getDeclaredField
//         // - Field.setAccessible
//         // - Field.set
//         assertTrue(mapMethodContains(bytes, "getDeclaredField"), "Constructor should call getDeclaredField for private field");
//         assertTrue(mapMethodContains(bytes, "setAccessible"), "Constructor should call setAccessible(true) for private field");
//         assertTrue(mapMethodContains(bytes, "set"), "Constructor should call Field.set for private field");
//     }

//     @Test
//     void generate_ShouldBox_Primitive_Values_In_Reflection_Path() throws IOException {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithPrimitiveFields.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then – verify each wrapper's valueOf method appears in the constructor byte‑code
//         assertTrue(mapMethodContains(bytes, "java/lang/Boolean.valueOf"), "Boolean boxing should be present");
//         assertTrue(mapMethodContains(bytes, "java/lang/Byte.valueOf"), "Byte boxing should be present");
//         assertTrue(mapMethodContains(bytes, "java/lang/Character.valueOf"), "Character boxing should be present");
//         assertTrue(mapMethodContains(bytes, "java/lang/Short.valueOf"), "Short boxing should be present");
//         assertTrue(mapMethodContains(bytes, "java/lang/Integer.valueOf"), "Integer boxing should be present");
//         assertTrue(mapMethodContains(bytes, "java/lang/Float.valueOf"), "Float boxing should be present");
//         assertTrue(mapMethodContains(bytes, "java/lang/Long.valueOf"), "Long boxing should be present");
//         assertTrue(mapMethodContains(bytes, "java/lang/Double.valueOf"), "Double boxing should be present");
//     }

//     @Test
//     void generate_ShouldCopy_Prefix_From_ConfigProperties_To_ConfigMapping() throws IOException {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassAnnotatedWithConfigProperties.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then – the generated interface annotation should contain the prefix value.
//         String classString = new String(bytes);
//         assertTrue(classString.contains("Lio/smallrye/config/ConfigMapping;"), "Generated class should be annotated with @ConfigMapping");
//         assertTrue(classString.contains("prefix"), "Generated @ConfigMapping should contain a 'prefix' element");
//         assertTrue(classString.contains("my.prefix"), "Generated @ConfigMapping prefix value should match the source class");
//     }

//     @Test
//     void generate_ShouldNotContain_Prefix_When_No_ConfigProperties() throws IOException {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithoutConfigProperties.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when
//         byte[] bytes = ConfigMappingGenerator.generate(classType, interfaceName);
//         // then – the generated annotation must not have a 'prefix' element.
//         String classString = new String(bytes);
//         assertTrue(classString.contains("Lio/smallrye/config/ConfigMapping;"), "Generated class should still be annotated with @ConfigMapping");
//         assertFalse(classString.contains("prefix"), "Generated @ConfigMapping should NOT contain a 'prefix' element when source lacks @ConfigProperties");
//     }

//     @Test
//     void generate_ShouldThrow_When_No_NoArgConstructor() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithoutNoArgConstructor.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when / then
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> ConfigMappingGenerator.generate(classType, interfaceName));
//         assertNotNull(ise.getCause(), "Cause should be the reflection exception");
//     }

//     @Test
//     void generate_ShouldWrap_ConstructorException_In_IllegalStateException() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithThrowingConstructor.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when / then
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> ConfigMappingGenerator.generate(classType, interfaceName));
//         assertNotNull(ise.getCause(), "Cause should be the original exception from the constructor");
//     }

//     @Test
//     void generate_ShouldFail_For_AbstractClass() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.AbstractConfigClass.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when / then
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> ConfigMappingGenerator.generate(classType, interfaceName));
//         assertNotNull(ise.getCause(), "Cause should indicate that the class cannot be instantiated");
//     }

//     @Test
//     void generate_ShouldFail_For_PrimitiveType() {
//         // given
//         Class<?> classType = int.class;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when / then
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> ConfigMappingGenerator.generate(classType, interfaceName));
//         assertNotNull(ise.getCause(), "Cause should indicate that a primitive type cannot be instantiated");
//     }

//     @Test
//     void generate_ShouldThrow_NullPointerException_When_ClassTypeIsNull() {
//         // given
//         Class<?> classType = null;
//         String interfaceName = "com.example.GeneratedInterface";
//         // when / then
//         assertThrows(NullPointerException.class, () -> ConfigMappingGenerator.generate(classType, interfaceName));
//     }

//     @Test
//     void generate_ShouldThrow_NullPointerException_When_InterfaceNameIsNull() {
//         // given
//         Class<?> classType = ConfigMappingGenerator_generate_2_Test.ClassWithPublicField.class;
//         String interfaceName = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> ConfigMappingGenerator.generate(classType, interfaceName));
//     }
}