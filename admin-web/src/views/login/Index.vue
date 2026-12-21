<template>
  <div class="auth-page">
    <div class="auth-wrap">
      <section class="auth-art">
        <img class="auth-logo" src="/logo-full.png" alt="OCREATE 同人创作平台" />
        <p class="auth-tagline">运营管理 · 用户、订单与内容治理。</p>
        <div class="auth-meta">OCREATE · ADMIN CONSOLE</div>
      </section>

      <section class="auth-card">
        <span class="oc-corner tl"></span>
        <span class="oc-corner tr"></span>
        <span class="oc-corner bl"></span>
        <span class="oc-corner br"></span>

        <div class="oc-mini-label">ADMIN GATEWAY / 管理端</div>
        <h1>进入管理端</h1>
        <p class="lead">登录 OCREATE 管理端，处理用户、订单与内容运营。</p>

        <el-alert
          title="初始管理员：admin@ocreate.local / Admin@123456"
          type="info"
          :closable="false"
          show-icon
          class="hint"
        />

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @submit.prevent="submit"
        >
          <el-form-item label="管理员邮箱" prop="email">
            <el-input v-model="form.email" placeholder="admin@ocreate.local" autocomplete="username" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              autocomplete="current-password"
              @keyup.enter="submit"
            />
          </el-form-item>
          <el-button type="primary" class="submit" :loading="loading" @click="submit">
            登录管理端
          </el-button>
        </el-form>

        <div class="auth-foot">
          <span>管理端登录</span>
          <span>用户端请访问 :5174</span>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const formRef = ref()
const loading = ref(false)
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const form = reactive({
  email: 'admin@ocreate.local',
  password: 'Admin@123456'
})

const rules = {
  email: [
    { required: true, message: '请输入管理员邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  if (loading.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await auth.login(form)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/dashboard')
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.hint {
  margin-bottom: 18px;
}
</style>
