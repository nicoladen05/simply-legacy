import org.objectweb.asm.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Lets Legacy4J run next to Carpet on a server.
 *
 * Legacy4J's mixin plugin calls FactoryAPI, which loads Minecraft's CustomPacketPayload before Carpet's mixin for it is
 * prepared, so the game stops. This makes those early calls go straight to Fabric Loader, which is all FactoryAPI does.
 * Usage: PatchLegacy4J Legacy4J.jar out.jar
 */
public class PatchLegacy4J {
    static final String LOADER = "net/fabricmc/loader/api/FabricLoader", ENV = "net/fabricmc/api/EnvType";
    /** The classes that run before mixins are prepared, and the calls to replace in each. */
    static final Map<String, Integer> CLASSES = Map.of(
        "wily/legacy/mixin/LegacyMixinPlugin.class", 7,
        "wily/factoryapi/base/config/FactoryMixinToggle$Storage.class", 1);
    static final Set<String> patched = new HashSet<>();

    static byte[] patchClass(String name, byte[] bytes) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        int[] count = {0};
        new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String method, String desc, String signature, String[] exceptions) {
                return new MethodVisitor(Opcodes.ASM9, super.visitMethod(access, method, desc, signature, exceptions)) {
                    void loader() {
                        super.visitMethodInsn(Opcodes.INVOKESTATIC, LOADER, "getInstance", "()L" + LOADER + ";", true);
                    }

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean isInterface) {
                        if (!owner.equals("wily/factoryapi/FactoryAPI")) {
                            super.visitMethodInsn(opcode, owner, name, desc, isInterface);
                            return;
                        }
                        count[0]++;
                        switch (name) {
                            case "getConfigDirectory" -> {
                                loader();
                                super.visitMethodInsn(Opcodes.INVOKEINTERFACE, LOADER, "getConfigDir", "()Ljava/nio/file/Path;", true);
                            }
                            case "isLoadingMod" -> {
                                loader();
                                super.visitInsn(Opcodes.SWAP);
                                super.visitMethodInsn(Opcodes.INVOKEINTERFACE, LOADER, "isModLoaded", "(Ljava/lang/String;)Z", true);
                            }
                            case "isClient" -> {
                                super.visitFieldInsn(Opcodes.GETSTATIC, ENV, "CLIENT", "L" + ENV + ";");
                                loader();
                                super.visitMethodInsn(Opcodes.INVOKEINTERFACE, LOADER, "getEnvironmentType", "()L" + ENV + ";", true);
                                super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "java/lang/Object", "equals", "(Ljava/lang/Object;)Z", false);
                            }
                            default -> throw new IllegalStateException("Unexpected call to FactoryAPI." + name);
                        }
                    }
                };
            }
        }, 0);
        if (count[0] != CLASSES.get(name)) throw new IllegalStateException(name + " has " + count[0] + " calls to patch, expected " + CLASSES.get(name));
        patched.add(name);
        return writer.toByteArray();
    }

    static byte[] patchJar(byte[] jar) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(jar)); ZipOutputStream out = new ZipOutputStream(bytes)) {
            for (ZipEntry entry; (entry = in.getNextEntry()) != null; ) {
                String name = entry.getName();
                byte[] content = in.readAllBytes();
                if (name.startsWith("META-INF/jars/factory_api")) content = patchJar(content);
                else if (CLASSES.containsKey(name)) content = patchClass(name, content);
                out.putNextEntry(new ZipEntry(name));
                out.write(content);
                out.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    public static void main(String[] args) throws IOException {
        byte[] jar = patchJar(Files.readAllBytes(Path.of(args[0])));
        if (!patched.equals(CLASSES.keySet())) throw new IllegalStateException("Only found " + patched + ", Legacy4J has changed");
        Files.write(Path.of(args[1]), jar);
    }
}
