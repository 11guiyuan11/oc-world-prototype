<template>
  <div class="public-page">
    <header class="top">
      <div class="brand" @click="$router.push('/')">
        <span class="logo">OC</span>
        <span>OCREATE</span>
      </div>
      <router-link to="/" class="home-link">进入创作平台</router-link>
    </header>

    <main class="main">
      <div v-if="loading" class="loading">加载中…</div>
      <div v-else-if="error" class="error">
        <el-result icon="warning" title="分享不存在" :sub-title="error">
          <template #extra>
            <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
          </template>
        </el-result>
      </div>
      <div v-else-if="share" class="content">
        <p class="world-line">
          {{ share.worldName }}
          <span v-if="share.worldTagline">· {{ share.worldTagline }}</span>
        </p>
        <div class="card-wrap">
          <ShareCardView
            :data="share"
            :fields="share.fields || {}"
            :theme="share.theme"
            :layout="share.layout"
            :watermark="share.watermark"
          />
        </div>
        <div class="meta">
          <span>浏览 {{ share.viewCount }} 次</span>
          <span>·</span>
          <span>由 OCREATE 生成</span>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import ShareCardView from '@/components/ShareCardView.vue'
import { getPublicShare } from '@/api/share'

const route = useRoute()
const loading = ref(true)
const error = ref('')
const share = ref(null)

onMounted(async () => {
  try {
    share.value = await getPublicShare(route.params.slug)
  } catch (e) {
    error.value = e?.response?.data?.message || '链接不存在或已失效'
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.public-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 20% 10%, rgba(124, 58, 237, 0.18), transparent 42%),
    radial-gradient(circle at 80% 80%, rgba(59, 130, 246, 0.12), transparent 42%),
    #0b1020;
  color: #fff;
}

.top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 800;
  letter-spacing: 0.08em;
  cursor: pointer;
}

.logo {
  width: 32px;
  height: 32px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  background: linear-gradient(135deg, #7c3aed, #4f46e5);
}

.home-link {
  font-size: 12px;
  color: #c4b5fd;
}

.main {
  max-width: 620px;
  margin: 0 auto;
  padding: 20px 20px 60px;
}

.loading,
.error {
  min-height: 50vh;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
}

.world-line {
  margin: 0 0 14px;
  font-size: 12px;
  color: #9ca3af;
  letter-spacing: 0.04em;
}

.card-wrap {
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.45);
  border-radius: 20px;
}

.meta {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 18px;
  font-size: 11px;
  color: #6b7280;
}

@media (max-width: 600px) {
  .top {
    padding: 14px 16px;
  }
  .main {
    padding: 10px 12px 40px;
  }
}
</style>
