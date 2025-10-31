# Use Eclipse Temurin as base image (Java 21 for compatibility)
FROM eclipse-temurin:21-jre-alpine

# Add non-root user for security
RUN addgroup -S -g 1001 appgroup && \
    adduser -S -u 1001 -G appgroup appuser

# Set working directory
WORKDIR /app

# Copy compiled classes
COPY target/classes/ classes/

# Copy dependencies
COPY lib/ lib/

# Copy migrations and config
COPY migrations/ migrations/
COPY config.properties .

# Create images directory with proper ownership
RUN mkdir -p images && \
    chown -R appuser:appgroup /app

# Update system packages to fix known vulnerabilities
RUN apk update && \
    apk upgrade && \
    rm -rf /var/cache/apk/*

# Change ownership of all files to non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 7000

# Run the application
ENTRYPOINT ["java", "-cp", "classes:lib/*", "com.foundit.backend.Main"]