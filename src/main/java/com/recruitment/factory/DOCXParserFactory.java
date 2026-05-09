package com.recruitment.factory;

import com.recruitment.factory.parsers.DOCXResumeParser;
import com.recruitment.factory.parsers.ResumeParser;

/**
 * DOCX Parser Factory implementation
 * Creates DOCX resume parsers following Abstract Factory pattern
 */
public class DOCXParserFactory implements ParserFactory {
    
    @Override
    public ResumeParser createParser() {
        return new DOCXResumeParser();
    }
    
    @Override
    public String getSupportedExtension() {
        return ".docx";
    }
    
    @Override
    public boolean supports(String extension) {
        return extension != null && extension.toLowerCase().equals(".docx");
    }
}