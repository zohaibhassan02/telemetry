/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        // Status palette reused across dashboard badges and charts.
        status: {
          active: '#16a34a',
          inactive: '#6b7280',
          fault: '#dc2626',
        },
      },
    },
  },
  plugins: [],
};
