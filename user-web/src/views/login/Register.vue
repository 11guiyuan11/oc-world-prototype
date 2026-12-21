<template>
  <div class="auth-page">
    <div class="auth-wrap">
      <section class="auth-art">
        <img class="auth-logo" src="/logo-full.png" alt="OCREATE 同人创作平台" />
        <p class="auth-tagline">每一位角色，都是一张尚未翻开的大阿卡纳。</p>
        <div class="auth-meta">CREATE · OC WORLD · SHARE</div>
      </section>

      <section class="auth-card">
        <span class="oc-corner tl"></span>
        <span class="oc-corner tr"></span>
        <span class="oc-corner bl"></span>
        <span class="oc-corner br"></span>

        <div class="oc-mini-label">NEW STARGAZER / 新观星者</div>
        <h1>成为观星者</h1>
        <p class="lead">支持邮箱或手机号注册，注册后自动创建个人工作区。</p>

        <el-radio-group v-model="mode" class="mode-switch" @change="onModeChange">
          <el-radio-button value="email">邮箱注册</el-radio-button>
          <el-radio-button value="phone">手机号注册</el-radio-button>
        </el-radio-group>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="submit">
          <el-form-item v-if="mode === 'email'" label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="you@example.com" autocomplete="username" />
          </el-form-item>
          <el-form-item v-else label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入 11 位手机号" maxlength="11" autocomplete="tel" />
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" placeholder="例如：阿柚" maxlength="32" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="8-32 位" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入密码" />
          </el-form-item>
          <el-button type="primary" class="submit" :loading="loading" @click="submit">注册并进入</el-button>
        </el-form>

        <div class="auth-foot">
          <span>已有账号？</span>
          <router-link to="/login">返回登录 →</router-link>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const formRef = ref()
const loading = ref(false)
const router = useRouter()
const auth = useAuthStore()
const mode = ref('email')

const form = reactive({
  email: '',
  phone: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = computed(() => ({
  ...(mode.value === 'email'
    ? {
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
        ]
      }
    : {
        phone: [
          { required: true, message: '请输入手机号', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入 11 位有效手机号', trigger: 'blur' }
        ]
      }),
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 32, message: '密码长度需为 8-32 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}))

function onModeChange() {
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
    const payload = {
      nickname: form.nickname,
      password: form.password
    }
    if (mode.value === 'email') {
      payload.email = form.email.trim()
    } else {
      payload.phone = form.phone.trim()
    }
    await auth.register(payload)
    ElMessage.success('注册成功，已创建个人工作区')
    router.push('/')
  } catch {
    // 错误提示由 Axios 拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>
