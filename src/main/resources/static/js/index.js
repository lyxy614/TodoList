(function () {
  'use strict';

  var messageEl = document.getElementById('message');
  var loginForm = document.getElementById('loginForm');
  var registerForm = document.getElementById('registerForm');
  var tabs = document.querySelectorAll('.tab');

  function field(form, name) {
    return form.querySelector('[name="' + name + '"]');
  }

  function showMessage(text, type) {
    messageEl.textContent = text;
    messageEl.className = 'message ' + (type || 'error');
    messageEl.hidden = false;
  }

  function hideMessage() {
    messageEl.hidden = true;
  }

  // 从改密码页面跳回来时给个提示
  if (new URLSearchParams(window.location.search).get('passwordChanged') === '1') {
    showMessage('密码已修改，请用新密码重新登录', 'success');
  }

  tabs.forEach(function (tab) {
    tab.addEventListener('click', function () {
      tabs.forEach(function (t) { t.classList.toggle('active', t === tab); });
      var isLogin = tab.dataset.tab === 'login';
      loginForm.hidden = !isLogin;
      registerForm.hidden = isLogin;
      hideMessage();
    });
  });

  loginForm.addEventListener('submit', function (e) {
    e.preventDefault();
    hideMessage();
    var body = {
      username: field(loginForm, 'name').value.trim(),
      password: field(loginForm, 'password').value
    };
    api.request('/api/auth/login', { method: 'POST', body: body, redirectOn401: false })
      .then(function (data) {
        if (data && data.token) api.auth.setToken(data.token);
        window.location.href = 'todos.html';
      })
      .catch(function (err) {
        showMessage(err.message);
      });
  });

  registerForm.addEventListener('submit', function (e) {
    e.preventDefault();
    hideMessage();
    var name = field(registerForm, 'name').value.trim();
    var email = field(registerForm, 'email').value.trim();
    var password = field(registerForm, 'password').value;
    var confirm = field(registerForm, 'confirm').value;

    if (password !== confirm) {
      showMessage('两次输入的密码不一致');
      return;
    }

    api.request('/api/auth/register', {
      method: 'POST',
      body: { username: name, email: email || null, password: password },
      redirectOn401: false
    }).then(function () {
      // 先切回登录 Tab（切 Tab 会清空提示），再显示成功信息
      field(loginForm, 'name').value = name;
      document.querySelector('.tab[data-tab="login"]').click();
      showMessage('注册成功，请用刚注册的账号登录', 'success');
      field(loginForm, 'password').focus();
    }).catch(function (err) {
      showMessage(err.message);
    });
  });

  // 已经登录过的话，打开登录页就直接进待办页；
  // 未登录会返回 401，留在登录页即可（redirectOn401: false 防止死循环跳转）。
  api.request('/api/user/me', { redirectOn401: false })
    .then(function () {
      window.location.href = 'todos.html';
    })
    .catch(function () {
      /* 未登录，正常显示登录表单 */
    });
})();
