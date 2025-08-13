FROM openjdk:8-jdk-alpine
WORKDIR /app
COPY app.jar /app/app.jar
EXPOSE 9999

# 启动前延迟 10 秒
ENTRYPOINT ["sh", "-c", "sleep 5 && java -jar /app/app.jar"]