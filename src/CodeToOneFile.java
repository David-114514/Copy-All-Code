import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CodeToOneFile {

    // ==================== 请修改这几行 ====================
    static String basePath = "E:\\Codes\\chatai\\src\\main";  // 要遍历的源码根目录
    static String outputPath = "E:\\Codes\\临时复制所有代码.txt"; // 输出文件路径，建议用 .txt
    // ====================================================

    // 可选：只导出这些后缀的文件（推荐加上，防止把图片、jar等二进制文件排除）
    static String[] allowedExtensions = {".java", ".xml", ".properties", ".yml", ".yaml",
            ".json", ".js", ".ts", ".vue", ".html", ".htm",
            ".css", ".scss", ".sql", ".md", ".txt", ".gradle", ".xml"};

    public static void main(String[] args) {
        // 删除旧文件，重新生成（如果你想追加就把 delete() 注释掉）
        File outFile = new File(outputPath);
        if (outFile.exists()) {
            outFile.delete();
        }

        List<File> allFileList = new ArrayList<>();
        File dir = new File(basePath);

        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("目录不存在: " + basePath);
            return;
        }

        System.out.println("开始扫描文件...");
        getAllFile(dir, allFileList);

        System.out.println("共找到 " + allFileList.size() + " 个代码文件，开始写入...");

        for (File file : allFileList) {
            // 跳过二进制文件或不需要的文件
            if (!isAllowedFile(file)) {
                continue;
            }

            String header = "\n\n============================================================\n" +
                    "文件路径: " + file.getAbsolutePath() + "\n" +
                    "============================================================\n";
            appendToFile(outputPath, header);

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    appendToFile(outputPath, line);
                }
            } catch (Exception e) {
                appendToFile(outputPath, "【读取失败】" + e.getMessage());
            }
        }

        System.out.println("全部完成！文件已保存到：");
        System.out.println(outputPath);
    }

    // 递归获取所有文件
    public static void getAllFile(File dir, List<File> allFileList) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File f : files) {
            if (f.isDirectory()) {
                // 排除 git、target、build、node_modules 等目录（可选加速）
                String name = f.getName();
                if (name.equals(".git") || name.equals("target") || name.equals("build")
                        || name.equals("node_modules") || name.equals(".idea") || name.equals("dist")) {
                    continue;
                }
                getAllFile(f, allFileList);
            } else {
                allFileList.add(f);
            }
        }
    }

    // 判断是否是我们想要导出的文件类型
    public static boolean isAllowedFile(File file) {
        if (!file.isFile()) return false;
        String name = file.getName().toLowerCase();
        for (String ext : allowedExtensions) {
            if (name.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    // 高效追加写入（自动创建文件 + UTF-8）
    public static void appendToFile(String filePath, String content) {
        try (FileWriter fw = new FileWriter(filePath, StandardCharsets.UTF_8, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(content);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("写入失败: " + e.getMessage());
        }
    }
}