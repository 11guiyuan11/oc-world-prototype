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
        <div class="oc-page-head">
          <div>
            <div class="oc-mini-label">SHARED TAROT CARD · 星链分享</div>
            <h2>{{ share.worldName || '塔罗展示卡' }}</h2>
            <p v-if="share.worldTagline">{{ share.worldTagline }}</p>
          </div>
        </div>
        <div class="oc-preview-stage card-stage">
          <div class="card-wrap">
            <ShareCardView
              :data="share"
              :fields="share.fields || {}"
              :theme="share.theme"
              :layout="share.layout"
              :watermark="share.watermark"
            />
          </div>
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
  background: transparent;
  color: var(--tx-1);
}

.top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  max-width: 620px;
  margin: 0 auto;
  padding: 20px 20px 0;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--tx-1);
  font-weight: 800;
  letter-spacing: 0.08em;
  cursor: pointer;
}

.logo {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border: 1px solid var(--gold-line);
  border-radius: 9px;
  background: linear-gradient(135deg, var(--gold-2), var(--nebula));
  color: #0a0818;
  font-size: 12px;
  font-weight: 800;
}

.home-link {
  color: var(--gold-2);
  font-size: 12px;
  transition: color 0.2s var(--ease);
}

.home-link:hover {
  color: #fff3d0;
}

.main {
  max-width: 620px;
  margin: 0 auto;
  padding: 26px 20px 60px;
}

.loading,
.error {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
  color: var(--tx-3);
}

.card-stage {
  min-height: 0;
  padding: 36px 20px;
}

.card-wrap {
  display: flex;
  justify-content: center;
  width: 100%;
}

.meta {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 16px;
  color: var(--tx-4);
  font-family: var(--mono);
  font-size: 10px;
}

@media (max-width: 600px) {
  .top {
    padding: 14px 16px 0;
  }

  .main {
    padding: 20px 12px 40px;
  }

  .card-stage {
    padding: 24px 12px;
  }
}
</style>
