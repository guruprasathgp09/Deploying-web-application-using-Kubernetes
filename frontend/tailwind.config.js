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
        brand: {
          DEFAULT: '#7257E8',
          hover: '#6045D5',
          subtle: '#F3F0FF',
        },
        surface: {
          bg: '#FAFAFC',
          card: '#FFFFFF',
          border: '#ECECF1',
          darkBg: '#0F1014',
          darkCard: '#16171D',
          darkBorder: '#262833',
        },
        ink: {
          primary: '#17171D',
          secondary: '#858595',
          darkPrimary: '#F3F4F6',
          darkSecondary: '#9496A4',
        },
        status: {
          success: '#16A36A',
          error: '#DC5555',
        },
      },
      fontFamily: {
        sans: ['Geist', 'Inter', '-apple-system', 'BlinkMacSystemFont', 'system-ui', 'sans-serif'],
        display: ['Geist', 'Inter', '-apple-system', 'BlinkMacSystemFont', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
