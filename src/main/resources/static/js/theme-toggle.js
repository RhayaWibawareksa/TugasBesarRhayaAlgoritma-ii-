(function () {
  var storageKey = 'theme';

  function getStoredTheme() {
    try {
      return localStorage.getItem(storageKey) || 'light';
    } catch (e) {
      return 'light';
    }
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    try {
      localStorage.setItem(storageKey, theme);
    } catch (e) {
      // ignore storage errors when privacy mode is enabled
    }
  }

  function toggleTheme() {
    var current = document.documentElement.getAttribute('data-theme');
    applyTheme(current === 'dark' ? 'light' : 'dark');
  }

  function initTheme() {
    applyTheme(getStoredTheme());
    document.querySelectorAll('[data-theme-toggle]').forEach(function (button) {
      button.addEventListener('click', toggleTheme);
    });
  }

  window.toggleTheme = toggleTheme;
  window.applyTheme = applyTheme;
  window.getStoredTheme = getStoredTheme;
  document.addEventListener('DOMContentLoaded', initTheme);
})();
