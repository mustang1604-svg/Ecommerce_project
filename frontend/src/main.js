import './style.css';
import { api, getUser, isAdmin, logout, saveAuth } from './api.js';

const state = {
  view: 'catalog',
  products: [],
  cart: null,
  orders: [],
  users: [],
  adminOrders: [],
  stats: null,
  message: '',
  error: ''
};

const app = document.getElementById('app');

function setMessage(text, isError = false) {
  state.message = isError ? '' : text;
  state.error = isError ? text : '';
  render();
}

function money(value) {
  return new Intl.NumberFormat('ru-RU', { style: 'currency', currency: 'USD' }).format(Number(value));
}

function navButton(view, label) {
  const active = state.view === view;
  return `<button data-view="${view}" class="px-3 py-2 rounded-lg text-sm font-medium ${active ? 'bg-brand-600 text-white' : 'text-slate-600 hover:bg-slate-100'}">${label}</button>`;
}

function renderHeader() {
  const user = getUser();
  return `
    <header class="border-b border-slate-200 bg-white">
      <div class="mx-auto max-w-7xl px-4 py-4 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 class="text-xl font-bold text-brand-700">E-Commerce Platform</h1>
          <p class="text-sm text-slate-500">Микросервисная архитектура + Tailwind UI</p>
        </div>
        <nav class="flex flex-wrap gap-2">
          ${navButton('catalog', 'Каталог')}
          ${user ? navButton('cart', 'Корзина') : ''}
          ${user ? navButton('orders', 'Заказы') : ''}
          ${user && isAdmin() ? navButton('admin', 'Админ-панель') : ''}
          ${!user ? navButton('auth', 'Вход') : ''}
        </nav>
        <div class="text-sm">
          ${user ? `<span class="text-slate-600">${user.username} (${user.role})</span> <button id="logout-btn" class="btn-secondary ml-2">Выйти</button>` : ''}
        </div>
      </div>
    </header>
  `;
}

function renderCatalog() {
  const cards = state.products.map(product => `
    <article class="card flex flex-col">
      <div class="mb-3">
        <h3 class="font-semibold text-lg">${product.name}</h3>
        <p class="text-sm text-slate-500 mt-1">${product.description || 'Без описания'}</p>
      </div>
      <div class="mt-auto flex items-center justify-between">
        <div>
          <div class="text-brand-700 font-bold">${money(product.price)}</div>
          <div class="text-xs text-slate-500">В наличии: ${product.stock}</div>
        </div>
        ${getUser() ? `<button data-add="${product.id}" class="btn-primary" ${product.stock <= 0 ? 'disabled' : ''}>В корзину</button>` : ''}
      </div>
    </article>
  `).join('');

  return `
    <section>
      <h2 class="text-2xl font-bold mb-4">Каталог товаров</h2>
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">${cards || '<p class="text-slate-500">Товары не найдены</p>'}</div>
    </section>
  `;
}

function renderCart() {
  if (!state.cart) {
    return '<p class="text-slate-500">Загрузка корзины...</p>';
  }
  const rows = (state.cart.items || []).map(item => `
    <tr class="border-t">
      <td class="py-3">${item.productName}</td>
      <td>${money(item.productPrice)}</td>
      <td>
        <input type="number" min="1" value="${item.quantity}" data-update="${item.id}" class="input w-20" />
      </td>
      <td>${money(item.subtotal)}</td>
      <td><button data-remove="${item.id}" class="btn-danger px-3 py-1">Удалить</button></td>
    </tr>
  `).join('');

  return `
    <section>
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-2xl font-bold">Корзина</h2>
        <div class="text-lg font-semibold">Итого: ${money(state.cart.totalPrice)}</div>
      </div>
      <div class="card overflow-x-auto">
        <table class="min-w-full text-sm">
          <thead class="text-left text-slate-500">
            <tr><th class="pb-2">Товар</th><th>Цена</th><th>Кол-во</th><th>Сумма</th><th></th></tr>
          </thead>
          <tbody>${rows || '<tr><td colspan="5" class="py-4 text-slate-500">Корзина пуста</td></tr>'}</tbody>
        </table>
      </div>
      ${state.cart.items?.length ? '<button id="checkout-btn" class="btn-primary mt-4">Оформить заказ</button>' : ''}
    </section>
  `;
}

function renderOrders() {
  const cards = state.orders.map(order => `
    <article class="card">
      <div class="flex justify-between items-start gap-4">
        <div>
          <h3 class="font-semibold">Заказ #${order.id}</h3>
          <p class="text-sm text-slate-500">${new Date(order.createdAt).toLocaleString('ru-RU')}</p>
        </div>
        <span class="badge bg-blue-100 text-blue-700">${order.status}</span>
      </div>
      <ul class="mt-3 space-y-1 text-sm">
        ${order.items.map(i => `<li>${i.productName} × ${i.quantity} — ${money(i.subtotal)}</li>`).join('')}
      </ul>
      <div class="mt-3 font-semibold">Итого: ${money(order.totalPrice)}</div>
    </article>
  `).join('');

  return `<section><h2 class="text-2xl font-bold mb-4">Мои заказы</h2><div class="space-y-4">${cards || '<p class="text-slate-500">Заказов пока нет</p>'}</div></section>`;
}

function renderAuth() {
  return `
    <section class="max-w-md mx-auto card">
      <h2 class="text-2xl font-bold mb-4">Вход / Регистрация</h2>
      <form id="login-form" class="space-y-3 mb-6">
        <h3 class="font-medium">Вход</h3>
        <input name="username" class="input" placeholder="Логин" required />
        <input name="password" type="password" class="input" placeholder="Пароль" required />
        <button class="btn-primary w-full">Войти</button>
      </form>
      <form id="register-form" class="space-y-3">
        <h3 class="font-medium">Регистрация</h3>
        <input name="username" class="input" placeholder="Логин" required />
        <input name="email" type="email" class="input" placeholder="Email" required />
        <input name="password" type="password" class="input" placeholder="Пароль (мин. 6)" required />
        <button class="btn-secondary w-full">Зарегистрироваться</button>
      </form>
      <p class="text-xs text-slate-500 mt-4">Тест: admin/password или user/password</p>
    </section>
  `;
}

function statCard(title, value, tone = 'brand') {
  const tones = {
    brand: 'bg-brand-50 text-brand-700',
    green: 'bg-emerald-50 text-emerald-700',
    amber: 'bg-amber-50 text-amber-700',
    red: 'bg-red-50 text-red-700'
  };
  return `<div class="card ${tones[tone]}"><div class="text-sm">${title}</div><div class="text-3xl font-bold mt-2">${value ?? 0}</div></div>`;
}

function renderAdmin() {
  const stats = state.stats || {};
  return `
    <section class="space-y-6">
      <div>
        <h2 class="text-2xl font-bold">Админ-панель</h2>
        <p class="text-slate-500">Управление пользователями, товарами и заказами</p>
      </div>

      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        ${statCard('Пользователи', stats.users?.totalUsers, 'brand')}
        ${statCard('Товары', stats.products?.totalProducts, 'green')}
        ${statCard('Заказы', stats.orders?.totalOrders, 'amber')}
        ${statCard('Низкий остаток', stats.products?.lowStockProducts, 'red')}
      </div>

      <div class="card">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-semibold text-lg">Товары</h3>
          <button id="new-product-btn" class="btn-primary">Добавить товар</button>
        </div>
        <div class="overflow-x-auto">
          <table class="min-w-full text-sm">
            <thead class="text-left text-slate-500">
              <tr><th class="pb-2">ID</th><th>Название</th><th>Цена</th><th>Остаток</th><th></th></tr>
            </thead>
            <tbody>
              ${state.products.map(p => `
                <tr class="border-t">
                  <td class="py-2">${p.id}</td>
                  <td>${p.name}</td>
                  <td>${money(p.price)}</td>
                  <td>${p.stock}</td>
                  <td class="space-x-2">
                    <button data-edit-product="${p.id}" class="btn-secondary px-2 py-1">Изменить</button>
                    <button data-delete-product="${p.id}" class="btn-danger px-2 py-1">Удалить</button>
                  </td>
                </tr>`).join('')}
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <h3 class="font-semibold text-lg mb-4">Пользователи</h3>
        <div class="overflow-x-auto">
          <table class="min-w-full text-sm">
            <thead class="text-left text-slate-500">
              <tr><th class="pb-2">ID</th><th>Логин</th><th>Email</th><th>Роль</th><th>Статус</th><th></th></tr>
            </thead>
            <tbody>
              ${state.users.map(u => `
                <tr class="border-t">
                  <td class="py-2">${u.id}</td>
                  <td>${u.username}</td>
                  <td>${u.email}</td>
                  <td>
                    <select data-user-role="${u.id}" class="input w-auto">
                      <option value="USER" ${u.role === 'USER' ? 'selected' : ''}>USER</option>
                      <option value="ADMIN" ${u.role === 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                    </select>
                  </td>
                  <td>${u.enabled ? 'Активен' : 'Отключён'}</td>
                  <td>${u.enabled ? `<button data-disable-user="${u.id}" class="btn-danger px-2 py-1">Отключить</button>` : ''}</td>
                </tr>`).join('')}
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <h3 class="font-semibold text-lg mb-4">Заказы</h3>
        <div class="overflow-x-auto">
          <table class="min-w-full text-sm">
            <thead class="text-left text-slate-500">
              <tr><th class="pb-2">ID</th><th>Пользователь</th><th>Сумма</th><th>Статус</th><th>Дата</th><th></th></tr>
            </thead>
            <tbody>
              ${state.adminOrders.map(o => `
                <tr class="border-t">
                  <td class="py-2">${o.id}</td>
                  <td>${o.username}</td>
                  <td>${money(o.totalPrice)}</td>
                  <td>
                    <select data-order-status="${o.id}" class="input w-auto">
                      ${['PENDING','CONFIRMED','SHIPPED','CANCELLED'].map(s => `<option value="${s}" ${o.status === s ? 'selected' : ''}>${s}</option>`).join('')}
                    </select>
                  </td>
                  <td>${new Date(o.createdAt).toLocaleString('ru-RU')}</td>
                  <td><button data-save-order="${o.id}" class="btn-secondary px-2 py-1">Сохранить</button></td>
                </tr>`).join('')}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  `;
}

function renderContent() {
  switch (state.view) {
    case 'cart': return renderCart();
    case 'orders': return renderOrders();
    case 'auth': return renderAuth();
    case 'admin': return renderAdmin();
    default: return renderCatalog();
  }
}

function render() {
  app.innerHTML = `
    ${renderHeader()}
    <main class="mx-auto max-w-7xl px-4 py-6">
      ${state.error ? `<div class="mb-4 rounded-lg bg-red-50 border border-red-200 px-4 py-3 text-red-700">${state.error}</div>` : ''}
      ${state.message ? `<div class="mb-4 rounded-lg bg-emerald-50 border border-emerald-200 px-4 py-3 text-emerald-700">${state.message}</div>` : ''}
      ${renderContent()}
    </main>
  `;
  bindEvents();
}

async function loadCatalog() {
  const page = await api('/api/products?size=50');
  state.products = page.content || [];
}

async function loadCart() {
  if (!getUser()) return;
  state.cart = await api('/api/cart');
}

async function loadOrders() {
  if (!getUser()) return;
  state.orders = await api('/api/orders');
}

async function loadAdmin() {
  const [users, orders, userStats, productStats, orderStats, products] = await Promise.all([
    api('/api/admin/users'),
    api('/api/admin/orders'),
    api('/api/admin/stats/users'),
    api('/api/admin/stats/products'),
    api('/api/admin/orders/stats'),
    api('/api/products?size=100')
  ]);
  state.users = users;
  state.adminOrders = orders;
  state.stats = { users: userStats, products: productStats, orders: orderStats };
  state.products = products.content || [];
}

async function switchView(view) {
  state.view = view;
  state.message = '';
  state.error = '';
  try {
    if (view === 'catalog') await loadCatalog();
    if (view === 'cart') await loadCart();
    if (view === 'orders') await loadOrders();
    if (view === 'admin') await loadAdmin();
  } catch (e) {
    state.error = e.message;
  }
  render();
}

function bindEvents() {
  document.querySelectorAll('[data-view]').forEach(btn => {
    btn.addEventListener('click', () => switchView(btn.dataset.view));
  });

  document.getElementById('logout-btn')?.addEventListener('click', async () => {
    logout();
    state.cart = null;
    await switchView('catalog');
  });

  document.querySelectorAll('[data-add]').forEach(btn => {
    btn.addEventListener('click', async () => {
      try {
        state.cart = await api(`/api/cart/add/${btn.dataset.add}`, { method: 'POST' });
        setMessage('Товар добавлен в корзину');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });

  document.querySelectorAll('[data-remove]').forEach(btn => {
    btn.addEventListener('click', async () => {
      try {
        state.cart = await api(`/api/cart/remove/${btn.dataset.remove}`, { method: 'DELETE' });
        setMessage('Товар удалён из корзины');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });

  document.querySelectorAll('[data-update]').forEach(input => {
    input.addEventListener('change', async () => {
      try {
        state.cart = await api(`/api/cart/update/${input.dataset.update}`, {
          method: 'PUT',
          body: JSON.stringify({ quantity: Number(input.value) })
        });
        setMessage('Количество обновлено');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });

  document.getElementById('checkout-btn')?.addEventListener('click', async () => {
    try {
      await api('/api/orders', { method: 'POST' });
      await loadCart();
      setMessage('Заказ успешно оформлен');
    } catch (e) {
      setMessage(e.message, true);
    }
  });

  document.getElementById('login-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    try {
      const auth = await api('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username: form.get('username'), password: form.get('password') })
      });
      saveAuth(auth);
      await switchView('catalog');
      setMessage(`Добро пожаловать, ${auth.user.username}!`);
    } catch (err) {
      setMessage(err.message, true);
    }
  });

  document.getElementById('register-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    try {
      const auth = await api('/api/auth/register', {
        method: 'POST',
        body: JSON.stringify({
          username: form.get('username'),
          email: form.get('email'),
          password: form.get('password')
        })
      });
      saveAuth(auth);
      await switchView('catalog');
      setMessage('Регистрация успешна');
    } catch (err) {
      setMessage(err.message, true);
    }
  });

  document.getElementById('new-product-btn')?.addEventListener('click', async () => {
    const name = prompt('Название товара');
    if (!name) return;
    const price = prompt('Цена');
    const stock = prompt('Остаток', '10');
    try {
      await api('/api/products', {
        method: 'POST',
        body: JSON.stringify({ name, description: '', price: Number(price), stock: Number(stock), categoryId: null })
      });
      await loadAdmin();
      setMessage('Товар создан');
    } catch (e) {
      setMessage(e.message, true);
    }
  });

  document.querySelectorAll('[data-edit-product]').forEach(btn => {
    btn.addEventListener('click', async () => {
      const product = state.products.find(p => String(p.id) === btn.dataset.editProduct);
      if (!product) return;
      const name = prompt('Название', product.name);
      const price = prompt('Цена', product.price);
      const stock = prompt('Остаток', product.stock);
      try {
        await api(`/api/products/${product.id}`, {
          method: 'PUT',
          body: JSON.stringify({ name, description: product.description, price: Number(price), stock: Number(stock), categoryId: product.categoryId })
        });
        await loadAdmin();
        setMessage('Товар обновлён');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });

  document.querySelectorAll('[data-delete-product]').forEach(btn => {
    btn.addEventListener('click', async () => {
      if (!confirm('Удалить товар?')) return;
      try {
        await api(`/api/products/${btn.dataset.deleteProduct}`, { method: 'DELETE' });
        await loadAdmin();
        setMessage('Товар удалён');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });

  document.querySelectorAll('[data-user-role]').forEach(select => {
    select.addEventListener('change', async () => {
      try {
        await api(`/api/admin/users/${select.dataset.userRole}/role`, {
          method: 'PUT',
          body: JSON.stringify({ role: select.value })
        });
        setMessage('Роль пользователя обновлена');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });

  document.querySelectorAll('[data-disable-user]').forEach(btn => {
    btn.addEventListener('click', async () => {
      if (!confirm('Отключить пользователя?')) return;
      try {
        await api(`/api/admin/users/${btn.dataset.disableUser}`, { method: 'DELETE' });
        await loadAdmin();
        setMessage('Пользователь отключён');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });

  document.querySelectorAll('[data-save-order]').forEach(btn => {
    btn.addEventListener('click', async () => {
      const select = document.querySelector(`[data-order-status="${btn.dataset.saveOrder}"]`);
      try {
        await api(`/api/admin/orders/${btn.dataset.saveOrder}/status`, {
          method: 'PUT',
          body: JSON.stringify({ status: select.value })
        });
        await loadAdmin();
        setMessage('Статус заказа обновлён');
      } catch (e) {
        setMessage(e.message, true);
      }
    });
  });
}

(async function init() {
  try {
    await loadCatalog();
  } catch (e) {
    state.error = e.message;
  }
  render();
})();
