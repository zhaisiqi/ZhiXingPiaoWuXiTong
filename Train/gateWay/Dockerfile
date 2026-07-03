#gateway/Dockerfile
FROM eclipse-temurin:17-jre

# 安装 curl（用于 HEALTHCHECK）并清理缓存，设置时区
RUN apt-get update \
  && apt-get install -y --no-install-recommends curl ca-certificates tzdata \
  && ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
  && echo 'Asia/Shanghai' > /etc/timezone \
  && apt-get purge -y --auto-remove && rm -rf /var/lib/apt/lists/*

#设置非root用户
RUN groupadd -r appuser && useradd -r -g appuser appuser

#工作目录
WORKDIR /app

#设置元数据
LABEL maintainer="zhaisiqi@qq.com"
LABEL service="gateway"
LABEL version="1.0.0"
LABEL description="API Gateway Service"

# 创建 Nacos 目录并设置权限（在切换用户之前）
RUN mkdir -p /home/appuser/nacos/naming /home/appuser/nacos/config \
  && chown -R appuser:appuser /home/appuser \
  && chmod -R 755 /home/appuser

#复制文件
COPY target/gateWay-*.jar app.jar

#权限设置
RUN chown -R appuser:appuser /app

#切换用户
USER appuser

#暴露端口
EXPOSE 8000

#健康检查（如果 /actuator/health 不存在，可以使用其他检查）
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
  CMD curl -fsS http://localhost:8000/ || exit 1

#启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]