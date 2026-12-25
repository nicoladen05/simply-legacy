import org.objectweb.asm.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Applies access wideners to the Minecraft jar so the ports can be compiled with plain javac.
 * Usage: ApplyAccessWidener minecraft.jar out.jar widener...
 */
public class ApplyAccessWidener {
    record Member(String owner, String name, String desc) {}

    static final Set<String> accessibleClasses = new HashSet<>(), extendableClasses = new HashSet<>();
    static final Set<Member> accessibleMethods = new HashSet<>(), extendableMethods = new HashSet<>(), accessibleFields = new HashSet<>(), mutableFields = new HashSet<>();

    static int open(int access) {
        return (access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED)) | Opcodes.ACC_PUBLIC;
    }

    static void read(Path path) throws IOException {
        for (String line : Files.readAllLines(path)) {
            String[] t = line.replaceAll("#.*", "").trim().split("\\s+");
            if (t.length < 3 || t[0].equals("accessWidener") || t[0].equals("classTweaker")) continue;
            String kind = t[0].replace("transitive-", "");
            if (t[1].equals("class")) {
                (kind.equals("extendable") ? extendableClasses : accessibleClasses).add(t[2]);
                continue;
            }
            if (t.length < 5) continue;
            Member member = new Member(t[2], t[3], t[4]);
            if (t[1].equals("method")) (kind.equals("extendable") ? extendableMethods : accessibleMethods).add(member);
            else if (t[1].equals("field")) (kind.equals("mutable") ? mutableFields : accessibleFields).add(member);
            accessibleClasses.add(t[2]);
        }
    }

    static int classAccess(String name, int access) {
        if (accessibleClasses.contains(name) || extendableClasses.contains(name)) access = open(access);
        if (extendableClasses.contains(name)) access &= ~Opcodes.ACC_FINAL;
        return access;
    }

    public static void main(String[] args) throws IOException {
        for (int i = 2; i < args.length; i++) read(Path.of(args[i]));
        try (ZipFile in = new ZipFile(args[0]); ZipOutputStream out = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(args[1])))) {
            out.setLevel(1);
            for (ZipEntry entry : Collections.list(in.entries())) {
                if (!entry.getName().endsWith(".class")) continue;
                byte[] bytes = in.getInputStream(entry).readAllBytes();
                ClassReader reader = new ClassReader(bytes);
                ClassWriter writer = new ClassWriter(0);
                reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
                    String owner;

                    @Override
                    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                        owner = name;
                        super.visit(version, classAccess(name, access), name, signature, superName, interfaces);
                    }

                    @Override
                    public void visitInnerClass(String name, String outerName, String innerName, int access) {
                        super.visitInnerClass(name, outerName, innerName, classAccess(name, access));
                    }

                    @Override
                    public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                        Member member = new Member(owner, name, desc);
                        if (accessibleMethods.contains(member)) access = open(access);
                        if (extendableMethods.contains(member)) access = ((access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL)) | ((access & Opcodes.ACC_PUBLIC) == 0 ? Opcodes.ACC_PROTECTED : 0));
                        return super.visitMethod(access, name, desc, signature, exceptions);
                    }

                    @Override
                    public FieldVisitor visitField(int access, String name, String desc, String signature, Object value) {
                        Member member = new Member(owner, name, desc);
                        if (accessibleFields.contains(member)) access = open(access);
                        if (mutableFields.contains(member)) access &= ~Opcodes.ACC_FINAL;
                        return super.visitField(access, name, desc, signature, value);
                    }
                }, 0);
                out.putNextEntry(new ZipEntry(entry.getName()));
                out.write(writer.toByteArray());
                out.closeEntry();
            }
        }
    }
}
