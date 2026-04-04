FROM maven:amazoncorretto AS builder
WORKDIR /build
COPY . .
RUN mvn run clean package

FROM eclipse-temurin:25-jre

LABEL AUTHORS="rudeus"
LABEL VERSION="1.0"
LABEL COMPANY="gogatherly"

WORKDIR /app

ENV EMAIL_PASSWORD=khysecmodfjztqvf
ENV EMAIL_USERNAME=afisfisabilillah21@gmail.com
ENV KAFKA_BOOTSTRAP_SERVERS=localhost:9092
ENV KAFKA_TOPIC_EMAIL_VERIFICATION=email-verification
ENV KAFKA_TOPIC_EMAIL_TICKET=email-ticket
ENV KAFKA_GROUP_EMAIL_VERIFICATION=email-verification-group
ENV KAFKA_GROUP_EMAIL_TICKET=email-ticket-group

COPY --from=builder /app/target/*.jar app.jar

ENTRYPOINT ["java", "-jar"]
CMD ["app.jar"]
