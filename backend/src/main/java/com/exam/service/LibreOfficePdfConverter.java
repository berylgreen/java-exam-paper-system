package com.exam.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * 基于 LibreOffice Headless 模式的 DOCX -> PDF 转换器。
 * 支持显式路径配置、跨平台（Windows/macOS/Linux）可执行文件自动探测、
 * 独立 UserInstallation 目录隔离（避免并发锁）及超时/输出捕获。
 */
@Slf4j
@Component
public class LibreOfficePdfConverter {

    private final String configuredPath;
    private final long timeoutSeconds;

    public LibreOfficePdfConverter(
            @Value("${app.export.libreoffice-path:}") String configuredPath,
            @Value("${app.export.pdf-timeout-seconds:60}") long timeoutSeconds) {
        this.configuredPath = configuredPath != null ? configuredPath.trim() : "";
        this.timeoutSeconds = timeoutSeconds > 0 ? timeoutSeconds : 60;
    }

    /**
     * 将 DOCX 字节数组转换为 PDF 字节数组。
     */
    public byte[] convertDocxToPdf(byte[] docxBytes) throws IOException {
        if (docxBytes == null || docxBytes.length == 0) {
            throw new IOException("PDF 转换失败：输入的 Word 文档为空");
        }

        String executable = resolveExecutable();
        Path workDir = Files.createTempDirectory("exam-pdf-");
        Path profileDir = workDir.resolve("lo-profile");
        Path inputDocx = workDir.resolve("exam.docx");
        Path outputPdf = workDir.resolve("exam.pdf");

        try {
            Files.createDirectories(profileDir);
            Files.write(inputDocx, docxBytes);

            String userInstallationArg = "-env:UserInstallation=" + profileDir.toUri();
            List<String> command = List.of(
                    executable,
                    userInstallationArg,
                    "--headless",
                    "--norestore",
                    "--nofirststartwizard",
                    "--convert-to", "pdf",
                    "--outdir", workDir.toAbsolutePath().toString(),
                    inputDocx.toAbsolutePath().toString()
            );

            log.debug("执行 LibreOffice PDF 转换: {}", command);

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
            Thread outputReader = new Thread(() -> {
                try (InputStream is = process.getInputStream()) {
                    is.transferTo(outputBuffer);
                } catch (IOException ignored) {
                }
            }, "libreoffice-output-reader");
            outputReader.setDaemon(true);
            outputReader.start();

            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new IOException("PDF 转换超时（超过 " + timeoutSeconds + " 秒），已终止 LibreOffice 进程");
            }
            outputReader.join(3000);

            String processOutput = outputBuffer.toString(StandardCharsets.UTF_8).trim();
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                throw new IOException("LibreOffice 转换失败（退出码 " + exitCode + "）: " + processOutput);
            }
            if (!Files.exists(outputPdf) || Files.size(outputPdf) == 0) {
                throw new IOException("PDF 转换失败：未生成有效的 PDF 文件" +
                        (processOutput.isEmpty() ? "" : "，输出：" + processOutput));
            }
            return Files.readAllBytes(outputPdf);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("PDF 转换被中断", e);
        } finally {
            deleteRecursively(workDir);
        }
    }

    /**
     * 解析可用的 LibreOffice 可执行文件路径。
     */
    public String resolveExecutable() throws IOException {
        if (!configuredPath.isEmpty()) {
            Path p = Paths.get(configuredPath);
            if (Files.isRegularFile(p)) {
                return p.toAbsolutePath().toString();
            }
            throw new IOException("配置的 LibreOffice 路径不存在: " + configuredPath);
        }

        boolean isWindows = isWindows();
        List<String> pathCommands = isWindows
                ? List.of("soffice.exe", "soffice.com", "libreoffice.exe")
                : List.of("libreoffice", "soffice");

        String fromPath = findInSystemPath(pathCommands);
        if (fromPath != null) {
            return fromPath;
        }

        for (Path candidate : getCandidatePaths(isWindows)) {
            if (candidate != null && Files.isRegularFile(candidate)) {
                return candidate.toAbsolutePath().toString();
            }
        }

        throw new IOException(
                "未检测到 LibreOffice，无法导出 PDF。请安装 LibreOffice（Windows 可执行 winget install TheDocumentFoundation.LibreOffice），" +
                "或通过环境变量 LIBREOFFICE_PATH / 配置项 app.export.libreoffice-path 指定 soffice 可执行文件路径；" +
                "也可在导出弹窗中仅勾选 Word (.docx) 导出。"
        );
    }

    private String findInSystemPath(List<String> commandNames) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null || pathEnv.isBlank()) {
            return null;
        }
        String separator = System.getProperty("path.separator");
        for (String dir : pathEnv.split(java.util.regex.Pattern.quote(separator))) {
            if (dir == null || dir.isBlank()) {
                continue;
            }
            String cleanDir = dir.trim().replace("\"", "");
            for (String cmd : commandNames) {
                try {
                    Path candidate = Paths.get(cleanDir, cmd);
                    if (Files.isRegularFile(candidate)) {
                        return candidate.toAbsolutePath().toString();
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private List<Path> getCandidatePaths(boolean isWindows) {
        List<Path> candidates = new ArrayList<>();
        if (isWindows) {
            addIfNotBlank(candidates, System.getenv("ProgramFiles"), "LibreOffice", "program", "soffice.exe");
            addIfNotBlank(candidates, System.getenv("ProgramFiles(x86)"), "LibreOffice", "program", "soffice.exe");
            addIfNotBlank(candidates, System.getenv("LOCALAPPDATA"), "Programs", "LibreOffice", "program", "soffice.exe");
            addIfNotBlank(candidates, System.getProperty("user.home"), "scoop", "apps", "libreoffice", "current", "LibreOffice", "program", "soffice.exe");
            addIfNotBlank(candidates, System.getProperty("user.home"), "scoop", "shims", "soffice.exe");
            candidates.add(Paths.get("C:\\Program Files\\LibreOffice\\program\\soffice.exe"));
            candidates.add(Paths.get("C:\\Program Files (x86)\\LibreOffice\\program\\soffice.exe"));
        } else if (isMac()) {
            candidates.add(Paths.get("/Applications/LibreOffice.app/Contents/MacOS/soffice"));
            candidates.add(Paths.get("/opt/homebrew/bin/soffice"));
            candidates.add(Paths.get("/usr/local/bin/soffice"));
        } else {
            candidates.add(Paths.get("/usr/bin/libreoffice"));
            candidates.add(Paths.get("/usr/bin/soffice"));
            candidates.add(Paths.get("/usr/local/bin/libreoffice"));
            candidates.add(Paths.get("/usr/local/bin/soffice"));
            candidates.add(Paths.get("/snap/bin/libreoffice"));
        }
        return candidates;
    }

    private void addIfNotBlank(List<Path> list, String base, String... more) {
        if (base != null && !base.isBlank()) {
            try {
                list.add(Paths.get(base, more));
            } catch (Exception ignored) {
            }
        }
    }

    private boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private boolean isMac() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac");
    }

    private void deleteRecursively(Path root) {
        if (root == null || !Files.exists(root)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}

