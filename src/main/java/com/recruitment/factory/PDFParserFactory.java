package com.recruitment.factory;

import com.recruitment.factory.parsers.PDFResumeParser;
import com.recruitment.factory.parsers.ResumeParser;

/**
 * PDF Parser Factory implementation
 * Creates PDF resume parsers following Abstract Factory pattern
 */
public class PDFParserFactory implements ParserFactory {
    
    @Override
    public ResumeParser createParser() {
        return new PDFResumeParser();
    }
    
    @Override
    public String getSupportedExtension() {
        return ".pdf";
    }
    
    @Override
    public boolean supports(String extension) {
        return extension != null && extension.toLowerCase().equals(".pdf");
    }
}