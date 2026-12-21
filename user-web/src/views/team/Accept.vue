<template>
  <div class="accept-page">
    <el-card class="card" shadow="never">
      <div v-if="loading" class="state">正在接受邀请…</div>
      <el-result
        v-else-if="result"
        icon="success"
        title="已加入团队"
        :sub-title="`${result.workspaceName} · ${roleLabel(result.role)}`"
      >
        <template #extra>
          <el-button type="primary" @click="$router.push('/worlds')">进入我的世界观</el-button>
          <el-button @click="$router.push('/team')">查看团队</el-button>
        </template>
      </el-result>
      <el-result v-else icon="warning" title="邀请不可用" :sub-title="error">
        <template #extra>
          <el-button type="primary" @click="$router.push('/team')">返回团队页</el-button>
        </template>
      </el-result>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { acceptInvitation } from '@/api/team'

const route = useRoute()
const loading = ref(true)
const result = ref(null)
const error = ref('')

function roleLabel(role) {
  return { OWNER: '所有者', ADMIN: '管理员', EDITOR: '编辑', VIEWER: '只读' }[role] || role
}

onMounted(async () => {
  try {
    result.value = await acceptInvitation(route.params.token)
  } catch (e) {
    error.value = e?.response?.data?.message || '邀请链接不存在或已过期'
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.accept-page {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.card {
  width: 100%;
  max-width: 560px;
  border: 1px solid var(--line);
  border-radius: var(--r-l);
}

.state {
  padding: 40px;
  text-align: center;
  color: var(--tx-3);
}
</style>
