import type { Config } from 'tailwindcss'

export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: { extend: { colors: { brand: '#e50914', surface: '#1f1f1f' } } },
  plugins: []
} satisfies Config
