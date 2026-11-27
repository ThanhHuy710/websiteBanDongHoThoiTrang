/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#0f172a',
          hover: '#1e293b',
        },
        gold: {
          DEFAULT: '#d4af37',
          light: '#fef08a',
        },
        danger: {
          DEFAULT: '#dc2626',
          hover: '#b91c1c',
        },
      },
      fontFamily: {
        sans: ['Roboto', 'sans-serif'],
      },
      borderRadius: {
        luxury: 'var(--radius-ui, 8px)',
        btn: 'var(--radius-btn, 8px)',
      },
      boxShadow: {
        card: '0 12px 28px -12px rgba(15, 23, 42, 0.20), 0 3px 8px -3px rgba(15, 23, 42, 0.10)',
        'card-hover': '0 22px 42px -16px rgba(15, 23, 42, 0.28), 0 8px 18px -8px rgba(15, 23, 42, 0.16)',
      },
    },
  },
  plugins: [],
}
