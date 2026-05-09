package com.recruitment.factory.parsers;

import com.recruitment.utilities.LoggerUtil;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;

/**
 * PDF Resume Parser implementation
 * Uses Apache PDFBox for PDF text extraction
 */
public class PDFResumeParser implements ResumeParser {
    private static final Logger logger = LoggerUtil.getLogger(PDFResumeParser.class);

    @Override
    public String parseResume(File file) throws Exception {
        if (!canParse(file)) {
            throw new IllegalArgumentException("Cannot parse file: " + file.getName());
        }

        PDDocument document = null;
        try {
            document = PDDocument.load(file);
            
            if (document.isEncrypted()) {
                logger.warn("PDF is encrypted, attempting to decrypt: {}", file.getName());
                // Try to decrypt with empty password - PDFBox 2.x uses different method
                try {
                    document.setAllSecurityToBeRemoved(true);
                } catch (Exception e) {
                    logger.warn("Could not decrypt PDF: {}", file.getName());
                }
            }

            PDFTextStripper textStripper = new PDFTextStripper();
            textStripper.setStartPage(1);
            textStripper.setEndPage(document.getNumberOfPages());
            
            String extractedText = textStripper.getText(document);
            
            if (extractedText == null || extractedText.trim().isEmpty()) {
                logger.warn("No text extracted from PDF: {}", file.getName());
                return "";
            }

            logger.info("Successfully extracted text from PDF: {} ({} characters)", 
                       file.getName(), extractedText.length());
            
            return cleanExtractedText(extractedText);

        } catch (IOException e) {
            logger.error("Error parsing PDF file: {}", file.getName(), e);
            throw new Exception("Failed to parse PDF: " + e.getMessage(), e);
        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    logger.warn("Error closing PDF document: {}", file.getName(), e);
                }
            }
        }
    }

    @Override
    public String getSupportedType() {
        return "PDF";
    }

    @Override
    public boolean canParse(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }

        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".pdf");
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