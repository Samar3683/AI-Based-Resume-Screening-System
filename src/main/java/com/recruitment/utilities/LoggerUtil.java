package com.recruitment.utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Logger Utility class
 * Provides centralized logging configuration
 */
public final class LoggerUtil {
    
    private LoggerUtil() {
        // Prevent instantiation
    }

    /**
     * Get logger for specified class
     * @param clazz Class to get logger for
     * @return Logger instance
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    /**
     * Get logger for specified name
     * @param name Logger name
     * @return Logger instance
     */
    public static Logger getLogger(String name) {
        return LoggerFactory.getLogger(name);
    }
}