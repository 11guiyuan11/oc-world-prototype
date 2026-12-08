<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="brand">
        <div class="logo">OC</div>
        <div>
          <h1>登录 OCREATE</h1>
          <p>把角色、关系与时间轴，收进一个世界。</p>
        </div>
      </div>

      <el-radio-group v-model="mode" class="mode-switch" @change="onModeChange">
        <el-radio-button value="email">邮箱登录</el-radio-button>
        <el-radio-button value="phone">手机号登录</el-radio-button>
      </el-radio-group>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="submit">
        <el-form-item :label="mode === 'email' ? '邮箱' : '手机号'" prop="account">
          <el-input
            v-model="form.account"
            :placeholder="mode === 'email' ? 'you@example.com' : '请输入 11 位手机号'"
            :maxlength="mode === 'email' ? 128 : 20"
            autocomplete="username"
          />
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
        <el-button type="primary" class="submit" :loading="loading" @click="submit">登录</el-button>
      </el-form>

      <div class="footer">
        还没有账号？
        <router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const formRef = ref()
const loading = ref(false)
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const mode = ref('email')

const form = reactive({ account: '', password: '' })

const rules = computed(() => ({
  account:
    mode.value === 'email'
      ? [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
        ]
      : [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入 11 位有效手机号', trigger: 'blur' }
        ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}))

function onModeChange() {
  form.account = ''
  formRef.value?.clearValidate()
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
    await auth.login({ account: form.account.trim(), password: form.password })
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/')
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(900px 520px at 16% 8%, rgba(124, 58, 237, 0.32), transparent 62%),
    radial-gradient(760px 460px at 86% 88%, rgba(8, 145, 178, 0.26), transparent 60%),
    radial-gradient(1100px 640px at 50% 116%, rgba(99, 102, 241, 0.2), transparent 62%),
    #070b16;
  padding: 24px;
  position: relative;
  overflow: hidden;
}

.auth-page::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  background-image:
    radial-gradient(1.2px 1.2px at 12% 22%, rgba(255, 255, 255, 0.7), transparent),
    radial-gradient(1px 1px at 28% 62%, rgba(255, 255, 255, 0.5), transparent),
    radial-gradient(1.4px 1.4px at 42% 14%, rgba(255, 255, 255, 0.62), transparent),
    radial-gradient(1px 1px at 57% 44%, rgba(255, 255, 255, 0.45), transparent),
    radial-gradient(1.3px 1.3px at 68% 78%, rgba(255, 255, 255, 0.6), transparent),
    radial-gradient(1px 1px at 78% 26%, rgba(255, 255, 255, 0.5), transparent),
    radial-gradient(1.1px 1.1px at 88% 56%, rgba(255, 255, 255, 0.55), transparent),
    radial-gradient(1px 1px at 34% 86%, rgba(255, 255, 255, 0.45), transparent),
    radial-gradient(1.2px 1.2px at 6% 68%, rgba(255, 255, 255, 0.5), transparent),
    radial-gradient(1px 1px at 62% 8%, rgba(255, 255, 255, 0.4), transparent);
  opacity: 0.75;
}

.auth-page::after {
  content: '';
  position: absolute;
  width: 170%;
  height: 52%;
  left: -35%;
  top: 16%;
  background: radial-gradient(
    ellipse at 50% 50%,
    rgba(124, 58, 237, 0.24),
    rgba(8, 145, 178, 0.14) 46%,
    transparent 72%
  );
  filter: blur(30px);
  transform: rotate(-13deg);
  pointer-events: none;
}

.auth-card {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
  border: 1px solid rgba(255, 255, 255, 0.55);
  border-radius: 22px;
  padding: 34px 32px 26px;
  box-shadow: 0 40px 90px rgba(0, 0, 0, 0.45);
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

.mode-switch {
  width: 100%;
  margin-bottom: 14px;
}

.mode-switch :deep(.el-radio-button) {
  flex: 1;
}

.mode-switch :deep(.el-radio-button__inner) {
  width: 100%;
}

.submit {
  width: 100%;
}

.footer {
  margin-top: 18px;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
}

.footer a {
  color: #7c3aed;
  font-weight: 600;
}
</style>
