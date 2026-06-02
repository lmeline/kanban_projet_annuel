module.exports = {
  darkMode: 'class',
  content: [
    "./src/main/webapp/WEB-INF/templates/**/*.html",
    "./src/main/frontend/js/**/*.js"
  ],
  theme: {
    extend: {
      fontFamily: {
        // 'sans' remplace la police par défaut de tout ton projet par Raleway
        sans: ['Zain', 'Raleway', 'sans-serif'],

        // 'title' te crée la classe personnalisée font title pour utiliser Zain
        title: ['Zain', 'sans-serif'],
      },
      colors: {
        // Mode Clair
        'zen-light-bg': '#F2EFEC',
        'zen-light-card': '#F6F3ED',
        'zen-light-text': '#47413D',
        'zen-light-btn': '#A87F5B',

        // Mode Sombre
        'zen-dark-bg': '#34302C',
        'zen-dark-card': '#48423D',
        'zen-dark-text': '#F6F3ED',
        'zen-dark-btn': '#A87F5B',
        'zen-dark-column': '#96908C',

        // Sidebar
        'zen-sidebar': '#202925',
      },
    },
  },
  plugins: [],
};