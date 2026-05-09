package com.recruitment.factory.parsers;

import java.io.File;

/**
 * Resume Parser interface
 * Defines contract for parsing different resume formats
 */
public interface ResumeParser {
    
    /**
     * Parse resume file and extract text content
     * @param file Resume file to parse
     * @return Extracted text content
     * @throws Exception if parsing fails
     */
    String parseResume(File file) throws Exception;
    
    /**
     * Get supported file type
     * @return File type identifier
     */
    String getSupportedType();
    
    /**
     * Validate if file can be parsed
     * @param file File to validate
     * @return true if file can be parsed
     */
    boolean canParse(File file);
}