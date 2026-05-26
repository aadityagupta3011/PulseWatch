/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#111827',
        panel: '#f8fafc',
        accent: '#0f766e',
        warning: '#b45309',
        danger: '#b91c1c'
      }
    }
  },
  plugins: []
};
