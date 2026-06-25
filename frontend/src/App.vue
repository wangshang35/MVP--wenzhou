<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { useTheme } from './theme/index.js'

const { currentTheme } = useTheme()
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  overflow: hidden;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background: #f0f2f5;
  color: #303133;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  font-size: 14px;
  line-height: 1.5;
}

a, button, [role="button"] {
  min-height: 44px;
  min-width: 44px;
}

html {
  scroll-behavior: smooth;
  -webkit-tap-highlight-color: transparent;
}

::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #909399;
}

::-webkit-scrollbar-track {
  background: transparent;
}

.el-table th.el-table__cell {
  background: #f5f7fa !important;
  color: #606266;
  font-weight: 600;
}

.el-card {
  border-radius: 8px !important;
  border: none !important;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06) !important;
}

.el-dialog {
  border-radius: 12px !important;
}

.el-dialog__header {
  border-bottom: 1px solid #eef0f5;
  padding-bottom: 16px !important;
}

.el-dialog__footer {
  border-top: 1px solid #eef0f5;
  padding-top: 16px !important;
}

.el-form-item__label {
  font-weight: 500;
  color: #303133;
}

.el-button--primary {
  background: linear-gradient(135deg, #4a7cf7 0%, #5b9bf7 100%);
  border-color: #4a7cf7;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #5b8cf7 0%, #6cabf7 100%);
  border-color: #5b8cf7;
}

.el-tag {
  border-radius: 4px;
}

.el-descriptions__label {
  font-weight: 500;
  color: #909399;
}
</style>
