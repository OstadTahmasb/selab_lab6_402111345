import js from '@eslint/js';

export default [{
  ...js.configs.recommended,
  files: ['frontend/src/**/*.js'],
  languageOptions: { globals: {
    window: 'readonly', document: 'readonly', Node: 'readonly',
    fetch: 'readonly', console: 'readonly', FormData: 'readonly'
  } }
}];
