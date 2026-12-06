# Use a base image with Maven and Java pre-installed
FROM maven:3.9-eclipse-temurin-17

# Set working directory to /app
WORKDIR /app

# Copy the pom.xml and source code
COPY pom.xml .
COPY src ./src

# Build the project using mvn directly (no ./mvnw needed)
RUN mvn clean package -DskipTests

# Expose the application port
EXPOSE 4567

# Run the jar
CMD java -jar target/tictactoe-game-1.0.0.jar