(function () {
  'use strict';

  var messageEl = document.getElementById('message');
  var profileForm = document.getElementById('profileForm');
  var passwordForm = document.getElementById('passwordForm');
  var nameEl = document.getElementById('name');
  var registerTimeEl = document.getElementById('registerTime');
  var backBtn = document.getElementById('backBtn');
  var logoutBtn = document.getElementById('logoutBtn');

  function field(form, name) {
    return form.querySelector('[name="' + name + '"]');
  }

  function showMessage(text, type) {
    messageEl.textContent = text;
    messageEl.className = 'message ' + (type || 'error');
    messageEl.hidden = false;
  }

  function load() {
    api.request('/api/user/me').then(function (me) {
      nameEl.value = me.name || '';
      registerTimeEl.value = me.registerTime
        ? String(me.registerTime).replace('T', ' ').slice(0, 16)
        : '';
      field(profileForm, 'email').value = me.email || '';
    }).catch(function (err) {
      showMessage(err.message);
    });
  }

  profileForm.addEventListener('submit', function (e) {
    e.preventDefault();
    messageEl.hidden = true;
    api.request('/api/user/me', {
      method: 'PUT',
      body: { email: field(profileForm, 'email').value.trim() || null }
    }).then(function () {
      showMessage('资料已保存', 'success');
    }).catch(function (err) {
      showMessage(err.message);
    });
  });

  passwordForm.addEventListener('submit', function (e) {
    e.preventDefault();
    messageEl.hidden = true;
    var oldPassword = field(passwordForm, 'oldPassword').value;
    var newPassword = field(passwordForm, 'newPassword').value;
    var confirm = field(passwordForm, 'confirm').value;

    if (newPassword !== confirm) {
      showMessage('两次输入的新密码不一致');
      return;
    }

    api.request('/api/user/me/password', {
      method: 'PUT',
      body: { oldPassword: oldPassword, newPassword: newPassword }
    }).then(function () {
      passwordForm.reset();
      api.auth.clear();
      showMessage('密码已修改，请重新登录', 'success');
      // 后端已经销毁 Session，这里主动跳回登录页；
      // 否则要等下一次请求收到 401 才会跳。
      setTimeout(function () {
        window.location.href = 'index.html?passwordChanged=1';
      }, 1000);
    }).catch(function (err) {
      showMessage(err.message);
    });
  });

  backBtn.addEventListener('click', function () {
    window.location.href = 'todos.html';
  });

  logoutBtn.addEventListener('click', function () {
    api.request('/api/auth/logout', { method: 'POST' })
      .catch(function () { /* 已经过期也无所谓 */ })
      .then(function () {
        api.auth.clear();
        window.location.href = 'index.html';
      });
  });

  load();
})();
