import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class JavaFilesMerger {

    public static void main(String[] args) {
        // 要扫描的根目录（请根据实际情况修改）
        Path rootDir = Paths.get("C:\\Users\\12298\\Desktop\\java-project\\java-final-project");

        // 合并后输出的文件（默认放到桌面，你也可以改成其他位置）
        Path outputFile = Paths.get(System.getProperty("user.home"), "Desktop", "所有java源码合集.txt");

        // 用于保存找到的所有 .java 文件路径
        List<Path> javaFiles = new ArrayList<>();

        try {
            // 1. 递归查找所有 .java 文件
            Files.walkFileTree(rootDir, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (file.toString().endsWith(".java")) {
                        javaFiles.add(file);
                        System.out.println("找到: " + file);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    System.err.println("无法访问: " + file + " 原因: " + exc.getMessage());
                    return FileVisitResult.CONTINUE;
                }
            });

            // 2. 把所有 java 文件内容写入目标文件
            try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

                writer.write("==========================================");
                writer.newLine();
                writer.write("   本文件由 JavaFilesMerger 自动生成");
                writer.newLine();
                writer.write("   生成时间: " + java.time.LocalDateTime.now());
                writer.newLine();
                writer.write("   共找到 " + javaFiles.size() + " 个 .java 文件");
                writer.newLine();
                writer.write("==========================================");
                writer.newLine();
                writer.newLine();

                for (Path javaFile : javaFiles) {
                    // 写一个清晰的分隔符和文件路径，方便阅读
                    writer.write(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>");
                    writer.newLine();
                    writer.write("文件路径: " + javaFile.toAbsolutePath());
                    writer.newLine();
                    writer.write("<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<");
                    writer.newLine();
                    writer.newLine();

                    // 写入文件内容
                    List<String> lines = Files.readAllLines(javaFile, StandardCharsets.UTF_8);
                    for (String line : lines) {
                        writer.write(line);
                        writer.newLine();
                    }
                    writer.newLine();
                    writer.newLine(); // 两个空行隔开不同文件
                }

                System.out.println("\n合并完成！共 " + javaFiles.size() + " 个文件");
                System.out.println("输出文件: " + outputFile.toAbsolutePath());

            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}