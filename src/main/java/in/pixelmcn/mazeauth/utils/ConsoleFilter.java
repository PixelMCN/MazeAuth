package in.pixelmcn.mazeauth.utils;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.filter.AbstractFilter;

public class ConsoleFilter extends AbstractFilter {

    @Override
    public Result filter(LogEvent event) {
        String msg = event.getMessage().getFormattedMessage();

        // Check if this is a command log
        if (msg.contains("issued server command:")) {
            String lower = msg.toLowerCase();

            // Block sensitive commands and their aliases
            // Note: We check specifically for the command followed by a space to avoid blocking valid text
            if (lower.contains("/register ") || lower.contains("/reg ") ||
                    lower.contains("/login ") || lower.contains("/l ") || lower.contains("/log ") ||
                    lower.contains("/changepassword ") || lower.contains("/cp ") || lower.contains("/passwd ") ||
                    lower.contains("/unregister ") || lower.contains("/unreg ")) {

                return Result.DENY; // Hide from console
            }
        }
        return Result.NEUTRAL; // Allow everything else
    }
}