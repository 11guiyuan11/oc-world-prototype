<template>
  <div class="login-page">
    <div class="login-card">
      <div class="brand">
        <div class="logo">OC</div>
        <div>
          <h1>OCREATE 管理端</h1>
          <p>OC 世界观创作平台 · 运营管理</p>
        </div>
      </div>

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

      <div class="footer">
        <router-link to="/login">管理端登录</router-link>
        <span>·</span>
        <span>用户端请访问 :5174</span>
      </div>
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
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at 20% 20%, rgba(124, 58, 237, 0.18), transparent 40%),
    radial-gradient(circle at 80% 80%, rgba(59, 130, 246, 0.14), transparent 40%),
    #0b1020;
  padding: 24px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 18px;
  padding: 34px 32px 26px;
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.35);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.logo {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  color: #fff;
  background: linear-gradient(135deg, #7c3aed, #4f46e5);
}

h1 {
  margin: 0;
  font-size: 20px;
}

.brand p {
  margin: 4px 0 0;
  color: #6b7280;
  font-size: 12px;
}

.hint {
  margin-bottom: 18px;
}

.submit {
  width: 100%;
  margin-top: 6px;
}

.footer {
  margin-top: 18px;
  display: flex;
  gap: 8px;
  justify-content: center;
  font-size: 12px;
  color: #9ca3af;
}
</style>
