/**
 * 认证相关的前端公共逻辑
 * —— 对应教材里的 frontend/request.js，但这里不依赖 axios，用原生 fetch，断网也能跑
 *
 * 前端在认证里只做三件事：
 *   1. 登录：把账号密码发给后端，拿到 token 存起来
 *   2. 请求：每次请求把 token 放进 header
 *   3. 兜底：收到 code=401 就清 token 并跳回登录页
 */

const AUTH = {
  admin: { token: 'admin_token', info: 'admin_info', loginPage: '/admin-login.html' },
  user: { token: 'user_token', info: 'user_info', loginPage: '/user-login.html' }
};

/**
 * 存储包装：某些内嵌预览环境（沙箱 iframe）会禁用 localStorage，
 * 直接调用会抛异常，导致「登录成功却存不下令牌」。这里探测一次，
 * 不可用时退化为内存存储，并提示用户换真实浏览器打开。
 */
const STORE = (function () {
  let ok = true;
  try {
    const probe = '__probe__';
    localStorage.setItem(probe, '1');
    localStorage.removeItem(probe);
  } catch (e) {
    ok = false;
  }
  const mem = new Map();
  return {
    ok,
    get(key) {
      if (ok) {
        try { return localStorage.getItem(key); } catch (e) { /* 走内存兜底 */ }
      }
      return mem.has(key) ? mem.get(key) : null;
    },
    set(key, value) {
      if (ok) {
        try { localStorage.setItem(key, value); return; } catch (e) { /* 走内存兜底 */ }
      }
      mem.set(key, value);
    },
    del(key) {
      if (ok) {
        try { localStorage.removeItem(key); return; } catch (e) { /* 走内存兜底 */ }
      }
      mem.delete(key);
    }
  };
})();

/** 本地存储不可用时，在页面顶部挂一条醒目的提示 */
function warnIfStorageBlocked() {
  if (STORE.ok) return;
  const bar = document.createElement('div');
  bar.className = 'storage-warn';
  bar.innerHTML = '当前页面环境禁用了浏览器本地存储，登录令牌存不下来，会被弹回登录页。'
    + '请改用 Chrome 或 Edge 打开 <b>http://localhost:8090/admin-login.html</b>';
  document.body.appendChild(bar);
}

/** 统一请求：返回后端原始结构 { code, msg, data } */
async function api(path, options = {}) {
  const { method = 'GET', body, token } = options;
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.token = token;   // 后端拦截器读的就是这个 header

  let res;
  try {
    res = await fetch(path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body)
    });
  } catch (e) {
    throw new Error('无法连接后端，请确认服务已启动');
  }

  let json;
  try {
    json = await res.json();
  } catch (e) {
    throw new Error('服务返回异常（HTTP ' + res.status + '），请确认访问的是 http://localhost:8090');
  }
  return json;
}

/** 取令牌 */
function getToken(side) {
  return STORE.get(AUTH[side].token);
}

/** 存令牌 + 登录人信息 */
function saveLogin(side, token, info) {
  STORE.set(AUTH[side].token, token);
  STORE.set(AUTH[side].info, JSON.stringify(info));
}

/** 清除登录态 */
function clearLogin(side) {
  STORE.del(AUTH[side].token);
  STORE.del(AUTH[side].info);
}

/** 页面顶部提示条（type: error / success / info） */
function toast(message, type = 'error', duration = 3200) {
  let box = document.getElementById('toast');
  if (!box) {
    box = document.createElement('div');
    box.id = 'toast';
    document.body.appendChild(box);
  }
  box.className = 'toast toast-' + type + ' show';
  box.textContent = message;
  clearTimeout(box._timer);
  box._timer = setTimeout(() => { box.className = 'toast toast-' + type; }, duration);
}

/** 按钮 loading 状态切换 */
function setLoading(btn, loading, loadingText = '处理中…') {
  if (loading) {
    btn.dataset.text = btn.textContent;
    btn.textContent = loadingText;
    btn.disabled = true;
  } else {
    btn.textContent = btn.dataset.text || btn.textContent;
    btn.disabled = false;
  }
}
