# ============================================================
# blog-server 运行时镜像
# 构建产物（blog-server.jar）在本地 mvn package 生成，服务器零构建
# 用法: docker build -t blog-server .
# ============================================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# 只复制可执行 jar（本地构建产物）
COPY target/blog-server.jar app.jar

# 非 root 运行
RUN addgroup -S blog && adduser -S blog -G blog && chown -R blog:blog /app
USER blog

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
