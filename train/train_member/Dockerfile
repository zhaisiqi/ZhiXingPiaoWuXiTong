FROM eclipse-temurin:17-jre

RUN apt-get update \
  && apt-get install -y --no-install-recommends curl ca-certificates tzdata \
  && ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
  && echo 'Asia/Shanghai' > /etc/timezone \
  && apt-get purge -y --auto-remove && rm -rf /var/lib/apt/lists/*

RUN groupadd -r appuser && useradd -r -g appuser appuser
WORKDIR /app

# 创建 Nacos 目录
RUN mkdir -p /home/appuser/nacos/naming /home/appuser/nacos/config \
  && chown -R appuser:appuser /home/appuser \
  && chmod -R 755 /home/appuser

LABEL maintainer="zhaisiqi@qq.com"
LABEL service="train_member"
LABEL version="1.0.0"

COPY target/train_member-*.jar app.jar
RUN chown -R appuser:appuser /app
USER appuser
EXPOSE 8001

HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
  CMD curl -fsS http://localhost:8001/ || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]