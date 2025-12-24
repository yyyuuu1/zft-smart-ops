<template>
  <div class="login">
    <!-- 粒子背景画布 -->
    <canvas id="particles-canvas" class="particles-canvas"></canvas>

    <!-- 登录内容区域 -->
    <div class="login-content">
      <!-- 登录表单 -->
      <div class="login-container">
        <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
          <div class="login-header">
            <div class="logo-container">
              <div class="logo-circle">
                <svg class="logo-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linejoin="round" />
                  <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linejoin="round" />
                  <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linejoin="round" />
                </svg>
              </div>
            </div>
            <h3 class="title">ZFT智能运维平台</h3>
            <p class="subtitle">ZFT Smart Operations Platform</p>
          </div>

          <div class="input-group">
            <div class="input-label">账号</div>
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" type="text" size="large" auto-complete="off" placeholder="请输入账号"
                clearable class="refined-input" @focus="onInputFocus" @blur="onInputBlur">
                <template #prefix>
                  <el-icon class="el-input__icon">
                    <User />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
          </div>

          <div class="input-group">
            <div class="input-label">密码</div>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" size="large" auto-complete="off"
                placeholder="请输入密码" show-password @keyup.enter="handleLogin" class="refined-input" @focus="onInputFocus"
                @blur="onInputBlur">
                <template #prefix>
                  <el-icon class="el-input__icon">
                    <Lock />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
          </div>

          <el-form-item prop="code" v-if="captchaEnabled">
            <div class="input-group">
              <div class="input-label">验证码</div>
              <div class="captcha-container">
                <el-input v-model="loginForm.code" size="large" auto-complete="off" placeholder="请输入验证码"
                  @keyup.enter="handleLogin" class="refined-input" @focus="onInputFocus" @blur="onInputBlur">
                  <template #prefix>
                    <el-icon class="el-input__icon">
                      <Position />
                    </el-icon>
                  </template>
                </el-input>
                <div class="login-code">
                  <img :src="codeUrl" @click="getCode" class="login-code-img" alt="验证码" />
                </div>
              </div>
            </div>
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="loginForm.rememberMe" class="remember-me">记住密码</el-checkbox>
            <a href="javascript:;" class="forgot-password" @click="handleForgotPassword">忘记密码?</a>
          </div>

          <el-form-item class="login-button-container">
            <el-button :loading="loading" size="large" type="primary" class="login-button" @click.prevent="handleLogin">
              <template #loading>
                <span class="loading-text">登录中</span>
              </template>
              <span v-if="!loading">立即登录</span>
              <!--            <span v-else>登录中...</span>-->
            </el-button>
          </el-form-item>

          <div class="register-link" v-if="register">
            <router-link class="link-type" :to="'/register'">立即注册</router-link>
          </div>
        </el-form>
      </div>
    </div>

    <!-- 装饰元素 -->
    <div class="decoration-circle circle-1"></div>
    <div class="decoration-circle circle-2"></div>
    <div class="decoration-circle circle-3"></div>

    <!-- 光效层 -->
    <div class="glow-layer"></div>

    <!-- 底部 -->
    <div class="el-login-footer">
      <span>© 2025 ZFT智能运维平台</span>
    </div>
  </div>
</template>

<script setup>
import { getCodeImg } from "@/api/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from "@/utils/jsencrypt";
import useUserStore from '@/store/modules/user'
import { initParticles } from '@/utils/particles'
import { User, Lock, Position } from '@element-plus/icons-vue'

const userStore = useUserStore()
const route = useRoute();
const router = useRouter();
const { proxy } = getCurrentInstance();

const loginForm = ref({
  username: "admin",
  password: "admin123",
  rememberMe: false,
  code: "",
  uuid: ""
});

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
};

const codeUrl = ref("");
const loading = ref(false);
// 验证码开关
const captchaEnabled = ref(true);
// 注册开关
const register = ref(false);
const redirect = ref(undefined);

watch(route, (newRoute) => {
  redirect.value = newRoute.query && newRoute.query.redirect;
}, { immediate: true });

// 初始化粒子背景
onMounted(() => {
  const canvas = document.getElementById('particles-canvas');
  const ctx = canvas.getContext('2d');

  // 设置画布尺寸
  function resizeCanvas() {
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;
  }

  resizeCanvas();
  window.addEventListener('resize', resizeCanvas);

  // 初始化粒子效果
  initParticles(canvas, ctx, canvas.width, canvas.height);
});

// 输入框聚焦事件
function onInputFocus(event) {
  // 使用setTimeout确保在下一个事件循环中处理，避免影响输入
  setTimeout(() => {
    const wrapper = event.target.closest('.el-input__wrapper');
    if (wrapper) {
      wrapper.style.boxShadow = '0 0 25px rgba(102, 126, 234, 0.6)';
      wrapper.style.transform = 'scale(1.02)';
      wrapper.style.border = '1px solid rgba(102, 126, 234, 0.6)';
      wrapper.style.transition = 'all 0.3s ease';
      wrapper.style.zIndex = '10';

      // 添加类名以确保CSS样式生效
      wrapper.classList.add('focused-input');
    }
  }, 0);
}

// 输入框失焦事件
function onInputBlur(event) {
  // 使用setTimeout确保在下一个事件循环中处理，避免影响输入
  setTimeout(() => {
    const wrapper = event.target.closest('.el-input__wrapper');
    if (wrapper) {
      wrapper.style.boxShadow = '';
      wrapper.style.transform = 'scale(1)';
      wrapper.style.border = '1px solid rgba(255, 255, 255, 0.2)';
      wrapper.style.zIndex = '1';

      // 移除类名
      wrapper.classList.remove('focused-input');
    }
  }, 0);
}

function handleLogin() {
  proxy.$refs.loginRef.validate(valid => {
    if (valid) {
      loading.value = true;
      // 勾选了需要记住密码设置在 cookie 中设置记住用户名和密码
      if (loginForm.value.rememberMe) {
        Cookies.set("username", loginForm.value.username, { expires: 30 });
        Cookies.set("password", encrypt(loginForm.value.password), { expires: 30 });
        Cookies.set("rememberMe", loginForm.value.rememberMe, { expires: 30 });
      } else {
        // 否则移除
        Cookies.remove("username");
        Cookies.remove("password");
        Cookies.remove("rememberMe");
      }
      // 调用action的登录方法
      userStore.login(loginForm.value).then(() => {
        const query = route.query;
        const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
          if (cur !== "redirect") {
            acc[cur] = query[cur];
          }
          return acc;
        }, {});
        router.push({ path: redirect.value || "/", query: otherQueryParams });
      }).catch(() => {
        loading.value = false;
        // 重新获取验证码
        if (captchaEnabled.value) {
          getCode();
        }
      });
    }
  });
}

function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img;
      loginForm.value.uuid = res.uuid;
    }
  });
}

function getCookie() {
  const username = Cookies.get("username");
  const password = Cookies.get("password");
  const rememberMe = Cookies.get("rememberMe");
  loginForm.value = {
    username: username === undefined ? loginForm.value.username : username,
    password: password === undefined ? loginForm.value.password : decrypt(password),
    rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
  };
}

function handleForgotPassword() {
  // 暂时显示提示，后续将调用实际的忘记密码接口
  ElMessage.info('忘记密码功能将在后续版本中实现');
}

getCode();
getCookie();
</script>

<style lang='scss' scoped>
.login {
  min-height: 100vh;
  position: relative;
  overflow: auto;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  background-attachment: fixed;
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;

  &::before {
    content: '';
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: inherit;
    animation: inherit;
    z-index: -2;
  }
}

.login-content {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 20px;
  width: 100%;
}

.particles-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

.glow-layer {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  background: radial-gradient(circle at center, rgba(102, 126, 234, 0.15) 0%, transparent 70%);
  animation: glow-pulse 4s infinite alternate;
}

.decoration-circle {
  position: fixed;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  z-index: 1;
  border: 1px solid rgba(255, 255, 255, 0.1);

  &.circle-1 {
    width: 300px;
    height: 300px;
    top: 10%;
    left: 5%;
    animation: float 8s infinite ease-in-out;
  }

  &.circle-2 {
    width: 200px;
    height: 200px;
    bottom: 15%;
    right: 10%;
    animation: float 10s infinite ease-in-out;
    animation-delay: 1s;
  }

  &.circle-3 {
    width: 150px;
    height: 150px;
    top: 40%;
    right: 20%;
    animation: float 12s infinite ease-in-out;
    animation-delay: 2s;
  }
}

.login-container {
  position: relative;
  z-index: 3;
  width: 100%;
  max-width: 420px;
  padding: 0 20px;
  margin: 20px 0;
  margin-top: 0;
}

.login-form {
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 45px 35px;
  box-shadow:
    0 15px 35px rgba(0, 0, 0, 0.2),
    inset 0 0 15px rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  animation: slideUp 0.8s cubic-bezier(0.22, 0.61, 0.36, 1);
  position: relative;
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;

  &:hover {
    transform: translateY(-5px);
    box-shadow:
      0 20px 40px rgba(0, 0, 0, 0.3),
      inset 0 0 20px rgba(255, 255, 255, 0.15);
  }

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    left: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
    z-index: -1;
    animation: rotate 20s linear infinite;
  }

  .login-header {
    text-align: center;
    margin-bottom: 35px;

    .logo-container {
      margin-bottom: 15px;

      .logo-circle {
        width: 70px;
        height: 70px;
        margin: 0 auto 15px;
        background: linear-gradient(45deg, #667eea, #764ba2);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 10px 25px rgba(102, 126, 234, 0.3);
        animation: pulse 2s infinite;
        position: relative;
        overflow: hidden;

        &::before {
          content: '';
          position: absolute;
          top: -50%;
          left: -50%;
          width: 200%;
          height: 200%;
          background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.3), transparent);
          transform: rotate(45deg);
          animation: shine 3s infinite;
        }

        .logo-icon {
          width: 32px;
          height: 32px;
          color: white;
          position: relative;
          z-index: 1;
        }
      }
    }

    .title {
      margin: 0 0 8px 0;
      font-size: 24px;
      font-weight: 700;
      color: white;
      text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
      letter-spacing: 1px;
      background: linear-gradient(45deg, #ffffff, #e0e0ff);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      position: relative;
      display: inline-block;

      &::after {
        content: '';
        position: absolute;
        bottom: -5px;
        left: 0;
        width: 100%;
        height: 2px;
        background: linear-gradient(90deg, transparent, #ffffff, transparent);
        animation: title-glow 2s infinite alternate;
      }
    }

    .subtitle {
      margin: 0;
      color: rgba(255, 255, 255, 0.8);
      font-size: 14px;
      font-weight: 300;
    }
  }

  .input-group {
    margin-bottom: 25px;
    position: relative;
    z-index: 5; // 确保输入框在正确的层级
  }

  .input-label {
    color: rgba(255, 255, 255, 0.9);
    font-size: 14px;
    margin-bottom: 8px;
    font-weight: 600;
    display: flex;
    align-items: center;
    position: relative;

    &::before {
      content: '';
      display: inline-block;
      width: 4px;
      height: 16px;
      background: linear-gradient(to bottom, #667eea, #764ba2);
      border-radius: 2px;
      margin-right: 8px;
      box-shadow: 0 0 8px rgba(102, 126, 234, 0.5);
    }
  }

  .refined-input {
    height: 50px;
    background: rgba(255, 255, 255, 0.15);
    border-radius: 12px;
    transition: all 0.3s;
    position: relative;
    overflow: visible;
    border: 1px solid rgba(255, 255, 255, 0.15);
    cursor: text;
    z-index: 5; // 确保在正确的层级

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      border-radius: 12px;
      background: linear-gradient(45deg, rgba(255, 255, 255, 0.1), transparent, rgba(255, 255, 255, 0.1));
      z-index: 1;
      opacity: 0;
      transition: opacity 0.3s;
      pointer-events: none; // 确保不会阻止输入框的交互
    }

    &:hover {
      background: rgba(255, 255, 255, 0.2);
      border-color: rgba(255, 255, 255, 0.3);

      &::before {
        opacity: 0.5;
      }
    }

    &.is-focused {
      background: rgba(255, 255, 255, 0.25);
      border-color: rgba(102, 126, 234, 0.6);
      box-shadow: 0 0 25px rgba(102, 126, 234, 0.3);
      transform: scale(1.02);

      &::before {
        opacity: 0.7;
      }
    }

    input {
      height: 50px;
      background: transparent;
      border: none;
      color: white;
      font-size: 15px;
      padding-left: 45px;
      position: relative;
      z-index: 2;
      transition: all 0.3s;
      cursor: text;
      box-sizing: border-box; // 确保盒子模型正确

      &:focus {
        outline: none;
      }

      &::placeholder {
        color: rgba(255, 255, 255, 0.6);
        transition: all 0.3s;
      }

      &:focus {
        background: transparent;

        &::placeholder {
          color: rgba(255, 255, 255, 0.3);
        }
      }
    }

    .el-input__wrapper {
      background: transparent;
      box-shadow: none;
      border-radius: 12px;
      border: none;
      transition: all 0.3s;
      position: relative;
      z-index: 2;
      min-height: auto;
      height: 50px;
      cursor: text; // 确保光标样式正确
    }

    .el-input__wrapper.focused-input {
      box-shadow: 0 0 25px rgba(102, 126, 234, 0.6) !important;
      transform: scale(1.02) !important;
      border: 1px solid rgba(102, 126, 234, 0.6) !important;
      z-index: 10 !important;
    }

    .el-input__prefix {
      display: flex;
      align-items: center;
      padding-left: 15px;
      position: relative;
      z-index: 2;

      .el-input__icon {
        color: rgba(255, 255, 255, 0.8);
        font-size: 18px;
        width: auto;
        transition: all 0.3s;
      }
    }
  }

  .captcha-container {
    display: flex;
    gap: 12px;
    margin-bottom: 22px;
    position: relative;
    z-index: 5; // 确保验证码容器在正确的层级

    .refined-input {
      flex: 1;
      margin-bottom: 0;

      input {
        padding-left: 45px;
        box-sizing: border-box; // 确保盒子模型正确
      }
    }
  }

  .login-code {
    width: 100px;
    height: 50px;

    .login-code-img {
      width: 100%;
      height: 100%;
      border-radius: 8px;
      cursor: pointer;
      object-fit: cover;
      border: none;
      background: rgba(255, 255, 255, 0.2);
      transition: all 0.3s;

      &:hover {
        transform: scale(1.02);
        box-shadow: 0 0 15px rgba(102, 126, 234, 0.3);
      }
    }
  }

  .form-options {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;

    .remember-me {
      color: rgba(255, 255, 255, 0.8);
      margin: 0;

      :deep(.el-checkbox__label) {
        color: rgba(255, 255, 255, 0.8);
      }
    }

    .forgot-password {
      color: rgba(255, 255, 255, 0.8);
      text-decoration: none;
      font-size: 13px;
      transition: color 0.3s;
      position: relative;

      &::after {
        content: '';
        position: absolute;
        bottom: -2px;
        left: 0;
        width: 0;
        height: 1px;
        background: linear-gradient(90deg, transparent, white, transparent);
        transition: width 0.3s;
      }

      &:hover {
        color: white;
        text-decoration: none;

        &::after {
          width: 100%;
        }
      }
    }
  }

  .login-button-container {
    margin-bottom: 25px;

    .login-button {
      width: 100%;
      height: 50px;
      border-radius: 12px;
      font-size: 16px;
      font-weight: 600;
      background: linear-gradient(45deg, #667eea, #764ba2);
      border: none;
      color: white;
      transition: all 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
      box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
      position: relative;
      overflow: hidden;
      letter-spacing: 1px;

      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: -100%;
        width: 100%;
        height: 100%;
        background: linear-gradient(90deg,
            transparent,
            rgba(255, 255, 255, 0.2),
            transparent);
        transition: 0.5s;
      }

      &:hover {
        transform: translateY(-3px);
        box-shadow: 0 12px 25px rgba(102, 126, 234, 0.5);

        &::before {
          left: 100%;
        }
      }

      &:active {
        transform: translateY(0);
      }

      &:focus {
        background: linear-gradient(45deg, #667eea, #764ba2);
        box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
      }

      .loading-text {
        display: flex;
        align-items: center;
        justify-content: center;

        &::after {
          content: '';
          display: inline-block;
          width: 8px;
          height: 8px;
          margin-left: 8px;
          border-radius: 50%;
          background: white;
          animation: loading-dots 1s infinite alternate;
        }
      }
    }
  }
}

.register-link {
  text-align: center;

  .link-type {
    color: rgba(255, 255, 255, 0.8);
    text-decoration: none;
    font-size: 14px;
    transition: color 0.3s;
    position: relative;

    &::after {
      content: '';
      position: absolute;
      bottom: -2px;
      left: 0;
      width: 0;
      height: 1px;
      background: linear-gradient(90deg, transparent, white, transparent);
      transition: width 0.3s;
    }

    &:hover {
      color: white;
      text-decoration: none;

      &::after {
        width: 100%;
      }
    }
  }
}

.el-login-footer {
  position: relative;
  margin-top: 20px;
  width: 100%;
  text-align: center;
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
  z-index: 3;
}

@keyframes slideUp {
  0% {
    opacity: 0;
    transform: translateY(40px) scale(0.95);
  }

  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@keyframes float {
  0% {
    transform: translateY(0px) rotate(0deg);
  }

  50% {
    transform: translateY(-20px) rotate(180deg);
  }

  100% {
    transform: translateY(0px) rotate(360deg);
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(102, 126, 234, 0.4);
  }

  70% {
    transform: scale(1.05);
    box-shadow: 0 0 0 15px rgba(102, 126, 234, 0);
  }

  100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(102, 126, 234, 0);
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}

@keyframes loading-dots {
  0% {
    opacity: 0.4;
  }

  100% {
    opacity: 1;
  }
}

@keyframes glow-pulse {
  0% {
    opacity: 0.3;
  }

  100% {
    opacity: 0.6;
  }
}

@keyframes title-glow {
  0% {
    opacity: 0.3;
  }

  100% {
    opacity: 1;
  }
}

@keyframes shine {
  0% {
    transform: rotate(45deg) translateX(-100%);
  }

  100% {
    transform: rotate(45deg) translateX(100%);
  }
}

@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }

  50% {
    background-position: 100% 50%;
  }

  100% {
    background-position: 0% 50%;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .login {
    .login-container {
      padding: 0 15px;
    }

    .login-form {
      padding: 35px 25px;
    }

    .captcha-container {
      flex-direction: column;

      .login-code {
        width: 100%;
        height: 120px;
      }
    }

    .form-options {
      flex-direction: column;
      gap: 10px;
      align-items: flex-start;
    }
  }

  .login-content {
    padding: 40px 15px;
  }
}
</style>