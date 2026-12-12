# Stage 1: Compile the Java code using the JDK
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY DupFinder.java .
RUN javac DupFinder.java

# Stage 2: Run using only the lightweight JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/DupFinder.class .
ENTRYPOINT ["java", "DupFinder"]