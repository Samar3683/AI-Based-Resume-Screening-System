package com.recruitment.factory;

import com.recruitment.factory.parsers.ResumeParser;

/**
 * Abstract Factory for creating resume parsers
 * Implements Abstract Factory pattern for parser creation
 */
public interface ParserFactory {
    
    /**
     * Create resume parser for specific file type
     * @return ResumeParser instance
     */
    ResumeParser createParser();
    
    /**
     * Get supported file extension
     * @return File extension (e.g., ".pdf", ".docx")
     */
    String getSupportedExtension();
    
    /**
     * Check if factory supports given file extension
     * @param extension File extension to check
     * @return true if supported
     */
    boolean supports(String extension);
}