(function () {
  'use strict';

  var listEl = document.getElementById('list');
  var emptyEl = document.getElementById('empty');
  var messageEl = document.getElementById('message');
  var createForm = document.getElementById('createForm');
  var editDialog = document.getElementById('editDialog');
  var editForm = document.getElementById('editForm');
  var welcomeEl = document.getElementById('welcome');
  var profileBtn = document.getElementById('profileBtn');
  var logoutBtn = document.getElementById('logoutBtn');
  var filterBar = document.getElementById('filterBar');

  var todos = [];
  var currentFilter = 'all';   // all / incomplete / complete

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

  function fmt(value) {
    if (!value) return '';
    return String(value).replace('T', ' ').slice(0, 16);
  }

  function toInputValue(value) {
    if (!value) return '';
    return String(value).slice(0, 16);
  }

  function openDialog() {
    if (typeof editDialog.showModal === 'function') editDialog.showModal();
    else editDialog.setAttribute('open', '');
  }

  function closeDialog() {
    if (typeof editDialog.close === 'function') editDialog.close();
    else editDialog.removeAttribute('open');
  }

  function loadMe() {
    api.request('/api/user/me').then(function (me) {
      welcomeEl.textContent = me && me.name ? '你好，' + me.name : '';
    }).catch(function () {
      /* 401 会被 api.js 跳回登录页，这里不用处理 */
    });
  }

  function listUrl() {
    if (currentFilter === 'complete') return '/api/todos?isComplete=true';
    if (currentFilter === 'incomplete') return '/api/todos?isComplete=false';
    return '/api/todos';
  }

  function loadTodos() {
    hideMessage();
    api.request(listUrl()).then(function (data) {
      todos = data || [];
      render();
    }).catch(function (err) {
      showMessage(err.message);
    });
  }

  function render() {
    listEl.innerHTML = '';
    emptyEl.textContent = currentFilter === 'all' ? '暂无待办，先添加一条吧' : '当前筛选下暂无待办';
    emptyEl.hidden = todos.length > 0;
    todos.forEach(function (todo) {
      listEl.appendChild(renderItem(todo));
    });
  }

  function renderItem(todo) {
    var li = document.createElement('li');
    li.className = 'todo' + (todo.status === 1 ? ' done' : '');
    li.dataset.id = String(todo.id);

    var toggle = document.createElement('button');
    toggle.type = 'button';
    toggle.className = 'toggle';
    toggle.dataset.action = 'toggle';
    toggle.title = todo.status === 1 ? '标记为未完成' : '标记为完成';
    toggle.textContent = todo.status === 1 ? '✓' : '○';
    li.appendChild(toggle);

    var main = document.createElement('div');
    main.className = 'todo-main';

    var h = document.createElement('h3');
    h.textContent = todo.title;
    main.appendChild(h);

    if (todo.content) {
      var p = document.createElement('p');
      p.textContent = todo.content;
      main.appendChild(p);
    }

    var parts = [];
    if (todo.startTime) parts.push('开始 ' + fmt(todo.startTime));
    if (todo.endTime) parts.push('结束 ' + fmt(todo.endTime));
    if (todo.createTime) parts.push('创建 ' + fmt(todo.createTime));
    if (parts.length) {
      var small = document.createElement('small');
      small.textContent = parts.join(' · ');
      main.appendChild(small);
    }

    li.appendChild(main);

    var actions = document.createElement('div');
    actions.className = 'actions';

    var edit = document.createElement('button');
    edit.type = 'button';
    edit.dataset.action = 'edit';
    edit.textContent = '编辑';

    var del = document.createElement('button');
    del.type = 'button';
    del.dataset.action = 'delete';
    del.textContent = '删除';

    actions.appendChild(edit);
    actions.appendChild(del);
    li.appendChild(actions);

    return li;
  }

  function findTodo(id) {
    for (var i = 0; i < todos.length; i++) {
      if (String(todos[i].id) === String(id)) return todos[i];
    }
    return null;
  }

  function openEdit(todo) {
    field(editForm, 'id').value = todo.id;
    field(editForm, 'title').value = todo.title;
    field(editForm, 'content').value = todo.content || '';
    field(editForm, 'startTime').value = toInputValue(todo.startTime);
    field(editForm, 'endTime').value = toInputValue(todo.endTime);
    openDialog();
  }

  function toggleStatus(todo) {
    var next = todo.status === 1 ? 0 : 1;
    return api.request('/api/todos/' + todo.id + '/status', {
      method: 'PATCH',
      body: { status: next }
    }).then(loadTodos);
  }

  function removeTodo(todo) {
    if (!window.confirm('确定删除「' + todo.title + '」吗？')) return;
    api.request('/api/todos/' + todo.id, { method: 'DELETE' })
      .then(loadTodos)
      .catch(function (err) { showMessage(err.message); });
  }

  listEl.addEventListener('click', function (e) {
    var btn = e.target.closest('button[data-action]');
    if (!btn) return;
    var li = btn.closest('li');
    var todo = findTodo(li.dataset.id);
    if (!todo) return;

    var action = btn.dataset.action;
    if (action === 'toggle') {
      toggleStatus(todo).catch(function (err) { showMessage(err.message); });
    } else if (action === 'edit') {
      openEdit(todo);
    } else if (action === 'delete') {
      removeTodo(todo);
    }
  });

  createForm.addEventListener('submit', function (e) {
    e.preventDefault();
    hideMessage();
    var body = {
      title: field(createForm, 'title').value.trim(),
      content: field(createForm, 'content').value,
      startTime: field(createForm, 'startTime').value || null,
      endTime: field(createForm, 'endTime').value || null
    };
    api.request('/api/todos', { method: 'POST', body: body })
      .then(function () {
        createForm.reset();
        loadTodos();
      })
      .catch(function (err) { showMessage(err.message); });
  });

  editForm.addEventListener('submit', function (e) {
    e.preventDefault();
    hideMessage();
    var id = field(editForm, 'id').value;
    var body = {
      title: field(editForm, 'title').value.trim(),
      content: field(editForm, 'content').value,
      startTime: field(editForm, 'startTime').value || null,
      endTime: field(editForm, 'endTime').value || null
    };
    api.request('/api/todos/' + id, { method: 'PUT', body: body })
      .then(function () {
        closeDialog();
        loadTodos();
      })
      .catch(function (err) { showMessage(err.message); });
  });

  document.getElementById('cancelEdit').addEventListener('click', closeDialog);

  filterBar.addEventListener('click', function (e) {
    var btn = e.target.closest('button[data-filter]');
    if (!btn) return;
    currentFilter = btn.dataset.filter;
    filterBar.querySelectorAll('button[data-filter]').forEach(function (b) {
      b.classList.toggle('active', b === btn);
    });
    loadTodos();
  });

  profileBtn.addEventListener('click', function () {
    window.location.href = 'profile.html';
  });

  logoutBtn.addEventListener('click', function () {
    api.request('/api/auth/logout', { method: 'POST' })
      .catch(function () { /* 已经过期也无所谓 */ })
      .then(function () {
        api.auth.clear();
        window.location.href = 'index.html';
      });
  });

  loadMe();
  loadTodos();
})();
