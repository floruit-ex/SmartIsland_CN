(() => {
  'use strict';
  const root = document.documentElement;
  const toggle = document.querySelector('[data-theme-toggle]');
  const systemDark = matchMedia('(prefers-color-scheme: dark)');
  const key = 'smart-island-cn-theme';
  const dark = () => root.dataset.theme ? root.dataset.theme === 'dark' : systemDark.matches;
  function updateLabel() {
    if (!toggle) return;
    const label = dark() ? '切换到浅色模式' : '切换到深色模式';
    toggle.title = label;
    toggle.setAttribute('aria-label', label);
    toggle.textContent = dark() ? '☼' : '☾';
    toggle.hidden = false;
  }
  try {
    const saved = localStorage.getItem(key);
    if (saved === 'dark' || saved === 'light') root.dataset.theme = saved;
  } catch { /* Storage may be disabled. */ }
  updateLabel();
  if (systemDark.addEventListener) systemDark.addEventListener('change', updateLabel);
  else if (systemDark.addListener) systemDark.addListener(updateLabel);
  if (toggle) toggle.addEventListener('click', () => {
    root.dataset.theme = dark() ? 'light' : 'dark';
    try { localStorage.setItem(key, root.dataset.theme); } catch { /* Keep the in-page setting. */ }
    updateLabel();
  });

  const switcher = document.querySelector('.demo .switcher');
  if (!switcher) return;
  const choices = switcher.querySelectorAll('button[aria-controls]');
  for (const choice of choices) {
    choice.addEventListener('click', () => {
      for (const button of choices) {
        const selected = choice === button;
        button.setAttribute('aria-pressed', String(selected));
        document.getElementById(button.getAttribute('aria-controls')).hidden = !selected;
      }
    });
  }
  switcher.hidden = false;
})();
