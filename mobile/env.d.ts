declare namespace NodeJS {
  interface ProcessEnv {
    readonly EXPO_PUBLIC_BACKEND_URL?: string
    readonly EXPO_PUBLIC_ALLOW_HTTP?: string
  }
}
