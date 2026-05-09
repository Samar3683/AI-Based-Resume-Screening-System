package com.recruitment.factory.parsers;

import com.recruitment.utilities.LoggerUtil;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 * DOCX Resume Parser implementation
 * Uses Apache POI for DOCX text extraction
 */
public class DOCXResumeParser implements ResumeParser {
    private static final Logger logger = LoggerUtil.getLogger(DOCXResumeParser.class);

    @Override
    public String parseResume(File file) throws Exception {
        if (!canParse(file)) {
            throw new IllegalArgumentException("Cannot parse file: " + file.getName());
        }

        FileInputStream fis = null;
        XWPFDocument document = null;
        
        try {
            fis = new FileInputStream(file);
            document = new XWPFDocument(fis);
            
            StringBuilder extractedText = new StringBuilder();
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            
            for (XWPFParagraph paragraph : paragraphs) {
                String paragraphText = paragraph.getText();
                if (paragraphText != null && !paragraphText.trim().isEmpty()) {
                    extractedText.append(paragraphText).append("\n");
                }
            }
            
            String result = extractedText.toString();
            
            if (result.trim().isEmpty()) {
                logger.warn("No text extracted from DOCX: {}", file.getName());
                return "";
            }

            logger.info("Successfully extracted text from DOCX: {} ({} characters)", 
                       file.getName(), result.length());
            
            return cleanExtractedText(result);

        } catch (IOException e) {
            logger.error("Error parsing DOCX file: {}", file.getName(), e);
            throw new Exception("Failed to parse DOCX: " + e.getMessage(), e);
        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    logger.warn("Error closing DOCX document: {}", file.getName(), e);
                }
            }
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    logger.warn("Error closing file input stream: {}", file.getName(), e);
                }
            }
        }
    }

    @Override
    public String getSupportedType() {
        return "DOCX";
    }

    @Override
    public boolean canParse(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }

        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".docx");
    }

    /**
     * Clean and normalize extracted text
     * @param rawText Raw extracted text
     * @return Cleaned text
     */
    private String cleanExtractedText(String rawText) {
        if (rawText == null) {
            return "";
        }

        // Remove excessive whitespace and normalize line breaks
        String cleaned = rawText.replaceAll("\\r\\n", "\n")
                               .replaceAll("\\r", "\n")
                               .replaceAll("\\n{3,}", "\n\n")
                               .replaceAll("[ \\t]{2,}", " ")
                               .trim();

        return cleaned;
    }
}