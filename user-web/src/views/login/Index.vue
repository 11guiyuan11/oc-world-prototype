<template>
  <div class="auth-page">
    <div class="auth-wrap">
      <section class="auth-art">
        <img class="auth-logo" src="/logo-full.png" alt="OCREATE 同人创作平台" />
        <p class="auth-tagline">把角色、关系与时间轴，收进属于你的星河。</p>
        <div class="auth-meta">OC WORLD · CHARACTER · RELATION · TIMELINE</div>
      </section>

      <section class="auth-card">
        <span class="oc-corner tl"></span>
        <span class="oc-corner tr"></span>
        <span class="oc-corner bl"></span>
        <span class="oc-corner br"></span>

        <div class="oc-mini-label">CELESTIAL GATEWAY / 星门</div>
        <h1>叩响星门</h1>
        <p class="lead">登录 OCREATE，回到你正在书写的世界观。</p>

        <el-radio-group v-model="mode" class="mode-switch" @change="onModeChange">
          <el-radio-button value="email">邮箱</el-radio-button>
          <el-radio-button value="phone">手机号</el-radio-button>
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
              placeholder="••••••••"
              autocomplete="current-password"
              @keyup.enter="submit"
            />
          </el-form-item>
          <el-button type="primary" class="submit" :loading="loading" @click="submit">进入星域</el-button>
        </el-form>

        <div class="auth-foot">
          <span>还没有账号？</span>
          <router-link to="/register">以观星者身份注册 →</router-link>
        </div>
      </section>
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
