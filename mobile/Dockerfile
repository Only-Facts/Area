FROM node:24-bookworm-slim AS node

FROM eclipse-temurin:21-jdk-noble AS build
ENV ANDROID_HOME=/opt/android-sdk \
  EXPO_NO_TELEMETRY=1 \
  NODE_ENV=production
ENV PATH=/usr/local/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH
COPY --from=node /usr/local /usr/local
RUN apt-get update && apt-get install -y --no-install-recommends unzip && rm -rf /var/lib/apt/lists/* \
  && curl -fsSL -o /tmp/tools.zip https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip \
  && mkdir -p $ANDROID_HOME/cmdline-tools && unzip -q /tmp/tools.zip -d /tmp/tools \
  && mv /tmp/tools/cmdline-tools $ANDROID_HOME/cmdline-tools/latest && rm -rf /tmp/tools /tmp/tools.zip \
  && yes | sdkmanager --licenses > /dev/null \
  && sdkmanager "platform-tools" "platforms;android-36" "build-tools;35.0.0" "build-tools;36.0.0" \
    "ndk;27.1.12297006" "cmake;3.22.1" > /dev/null
WORKDIR /workspace
COPY package.json package-lock.json ./
RUN npm ci --include=dev
COPY . .
ARG EXPO_PUBLIC_BACKEND_URL
ARG EXPO_PUBLIC_ALLOW_HTTP=false
ENV EXPO_PUBLIC_BACKEND_URL=$EXPO_PUBLIC_BACKEND_URL \
  EXPO_PUBLIC_ALLOW_HTTP=$EXPO_PUBLIC_ALLOW_HTTP
RUN npx expo prebuild --platform android --no-install \
  && cd android && ./gradlew :app:assembleRelease --no-daemon --max-workers=2 \
    -Dorg.gradle.jvmargs="-Xmx3g -XX:MaxMetaspaceSize=512m" \
    -Dkotlin.daemon.jvm.options="-Xmx1g" \
    -PreactNativeArchitectures=arm64-v8a,x86_64

FROM busybox:1.37
COPY --from=build /workspace/android/app/build/outputs/apk/release/app-release.apk /client.apk
CMD ["sh", "-c", "cp /client.apk /apk/client.apk"]
