FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN ./mvnw clean package -DskipTests

EXPOSE 4567

CMD java -jar target/tictactoe-game-1.0.0.jar