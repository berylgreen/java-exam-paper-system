package com.exam.service;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class LibreOfficePdfConverterTest {

    @Test
    public void testResolveExecutable_InvalidConfiguredPath() {
        LibreOfficePdfConverter converter = new LibreOfficePdfConverter("Z:/not-exist/soffice.exe", 30);
        IOException ex = assertThrows(IOException.class, converter::resolveExecutable);
        assertTrue(ex.getMessage().contains("配置的 LibreOffice 路径不存在"));
    }

    @Test
    public void testConvertDocxToPdf_EmptyInput() {
        LibreOfficePdfConverter converter = new LibreOfficePdfConverter("", 30);
        IOException ex = assertThrows(IOException.class, () -> converter.convertDocxToPdf(new byte[0]));
        assertTrue(ex.getMessage().contains("输入的 Word 文档为空"));
    }

    @Test
    public void testConvertDocxToPdf_RealConversionWhenInstalled() throws Exception {
        LibreOfficePdfConverter converter = new LibreOfficePdfConverter("", 60);
        String executable;
        try {
            executable = converter.resolveExecutable();
        } catch (IOException e) {
            Assumptions.assumeTrue(false, "本机未安装 LibreOffice，跳过真实 PDF 转换测试: " + e.getMessage());
            return;
        }
        assertNotNull(executable);

        byte[] docxBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            XWPFParagraph p = doc.createParagraph();
            p.createRun().setText("Java 程序设计基础 试卷 PDF 导出测试");
            doc.write(baos);
            docxBytes = baos.toByteArray();
        }

        byte[] pdfBytes = converter.convertDocxToPdf(docxBytes);
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 100, "生成的 PDF 字节数过小");
        String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
        assertEquals("%PDF-", header, "输出文件应以 %PDF- 开头");
    }
}

