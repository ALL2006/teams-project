<template>
  <div class="not-found-container">
    <div class="content">
      <div class="error-code">404</div>
      <div class="error-message">抱歉，您访问的页面不存在</div>
      <div class="error-description">
        请检查您输入的网址是否正确，或者返回上一页继续浏览
      </div>
      <div class="actions">
        <a-button type="primary" @click="goBack">返回上一页</a-button>
        <a-button @click="goHome">返回首页</a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goBack = () => {
  router.back()
}

const goHome = () => {
  router.push('/')
}
</script>

<style scoped lang="less">
.not-found-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: #f0f2f5;
}

.content {
  text-align: center;

  .error-code {
    font-size: 120px;
    font-weight: bold;
    color: #1890ff;
    line-height: 1.2;
  }

  .error-message {
    font-size: 24px;
    color: #333;
    margin: 24px 0 16px;
  }

  .error-description {
    font-size: 14px;
    color: #999;
    margin-bottom: 32px;
  }

  .actions {
    display: flex;
    justify-content: center;
    gap: 16px;
  }
}
</style>
