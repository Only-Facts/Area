import defaultTheme from 'tailwindcss/defaultTheme.js'

export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  future: { hoverOnlyWhenSupported: true },
  theme: {
    extend: {
      fontFamily: { sans: ['Inter', ...defaultTheme.fontFamily.sans] },
      colors: {
        canvas: '#0a0a0a',
        surface: '#121212',
        raised: '#1a1a1a',
        line: '#242424',
        'line-strong': '#363636',
        fg: '#ededed',
        muted: '#a1a1a1',
        subtle: '#7c7c7c',
        accent: '#4ade80',
        danger: '#f87171',
        warning: '#fbbf24',
      },
    },
  },
}
