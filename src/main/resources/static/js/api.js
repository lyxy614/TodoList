/* 极简 fetch 封装：
 * - 自动 JSON
 * - 同域自动带 Cookie（Session 方案）
 * - 如果登录响应里给了 token，就自动存 localStorage，并在后续请求带 Authorization（Token 方案）
 * - 401 统一清凭据并跳回登录页（登录页本身不跳）
 */
(function () {
  'use strict';

  var TOKEN_KEY = 'todo_token';

  // 自动取当前页面的上下文路径：
  //   /todolist/            → /todolist
  //   /todolist/index.html  → /todolist
  //   /index.html           → ''（没有 context-path 时）
  // 页面里仍然写 '/api/...'，这里统一拼上上下文。
  function apiBase() {
    var path = window.location.pathname.replace(/\/[^\/]*\.html$/, '');
    if (path.length > 1 && path.charAt(path.length - 1) === '/') {
      path = path.slice(0, -1);
    }
    return path === '/' ? '' : path;
  }
  var API_BASE = apiBase();

  function isLoginPage() {
    var p = window.location.pathname;
    return p === '/' || p.charAt(p.length - 1) === '/' || /\/index\.html$/.test(p);
  }

  var auth = {
    getToken: function () { return window.localStorage.getItem(TOKEN_KEY) || ''; },
    setToken: function (t) { if (t) window.localStorage.setItem(TOKEN_KEY, t); },
    clear: function () { window.localStorage.removeItem(TOKEN_KEY); }
  };

  function ApiError(status, code, message) {
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
    this.message = message;
  }
  ApiError.prototype = Object.create(Error.prototype);
  ApiError.prototype.constructor = ApiError;

  function request(path, options) {
    options = options || {};
    var method = options.method || 'GET';
    var redirectOn401 = options.redirectOn401 !== false;
    var headers = {};
    var payload;

    if (options.body !== undefined && options.body !== null) {
      headers['Content-Type'] = 'application/json';
      payload = JSON.stringify(options.body);
    }

    var token = auth.getToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;

    return fetch(API_BASE + path, {
      method: method,
      headers: headers,
      body: payload,
      credentials: 'include'
    }).catch(function () {
      throw new ApiError(0, 'NETWORK', '网络错误：后端是否已启动？');
    }).then(function (res) {
      if (res.status === 401) {
        auth.clear();
        // 先读出后端的 message（登录失败时是"账号或密码错误"），再做跳转
        return res.text().then(function (text) {
          var data = null;
          try { data = text ? JSON.parse(text) : null; } catch (e) { data = null; }
          var message = (data && (data.message || data.error)) || '请先登录';
          if (redirectOn401 && !isLoginPage()) {
            window.location.replace('index.html');
          }
          throw new ApiError(401, 'UNAUTHORIZED', message);
        });
      }
      if (res.status === 204) return null;

      return res.text().then(function (text) {
        var data = null;
        if (text) {
          try { data = JSON.parse(text); } catch (e) { data = null; }
        }
        if (!res.ok) {
          var code = (data && (data.code || data.error)) || ('HTTP_' + res.status);
          var message = (data && (data.message || data.error)) || ('请求失败（HTTP ' + res.status + '）');
          throw new ApiError(res.status, code, message);
        }
        // 后端统一响应：{ code, message, data }，这里把 data 拆出来给页面用
        return data ? data.data : null;
      });
    });
  }

  window.api = { request: request, auth: auth, ApiError: ApiError };
})();
