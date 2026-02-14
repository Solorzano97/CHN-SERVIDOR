/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        chn: {
          50: '#f0f7ff',
          100: '#e0effe',
          200: '#baddfd',
          300: '#7ec2fc',
          400: '#3aa3f8',
          500: '#1088e9',
          600: '#046bc7',
          700: '#0455a1',
          800: '#084985',
          900: '#0c3d6e',
          950: '#082749',
        }
      },
      fontFamily: {
        sans: ['DM Sans', 'system-ui', 'sans-serif'],
        display: ['Outfit', 'system-ui', 'sans-serif'],
      }
    }
  },
  plugins: []
}
