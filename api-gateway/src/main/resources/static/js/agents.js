const alertBox = document.getElementById('alert');
const rowsBody = document.getElementById('rows');
const filterForm = document.getElementById('filter-form');
const addForm = document.getElementById('add-form');

async function loadAgents(state = '', productLine = '') {
  clearAlert(alertBox);
  const params = new URLSearchParams();
  if (state) params.set('state', state);
  if (productLine) params.set('productLine', productLine);
  const query = params.toString() ? `?${params.toString()}` : '';
  try {
    const agents = await apiGet(`/agents/agents${query}`);
    if (!agents.length) {
      rowsBody.innerHTML = '<tr><td colspan="6" class="muted">No agents match.</td></tr>';
      return;
    }
    rowsBody.innerHTML = agents.map((a) => `
      <tr>
        <td>${a.id}</td>
        <td>${escapeHtml(a.firstName)} ${escapeHtml(a.lastName)}</td>
        <td>${escapeHtml(a.email || '—')}</td>
        <td>${escapeHtml(a.phone || '—')}</td>
        <td>${(a.licensedStates || []).join(', ') || '—'}</td>
        <td>${(a.productLines || []).join(', ') || '—'}</td>
      </tr>
    `).join('');
  } catch (err) {
    showAlert(alertBox, err.message);
  }
}

filterForm.addEventListener('submit', (e) => {
  e.preventDefault();
  loadAgents(filterForm.elements.state.value.trim().toUpperCase(), filterForm.elements.productLine.value);
});

addForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearAlert(alertBox);
  const form = e.target;
  const data = Object.fromEntries(new FormData(form).entries());
  data.productLines = Array.from(form.querySelectorAll('input[name="productLines"]:checked')).map((cb) => cb.value);
  if (data.licensedStates) {
    data.licensedStates = data.licensedStates.split(',').map((s) => s.trim().toUpperCase()).filter(Boolean);
  } else {
    delete data.licensedStates;
  }
  Object.keys(data).forEach((k) => { if (data[k] === '') delete data[k]; });
  try {
    await apiPost('/agents/agents', data);
    form.reset();
    await loadAgents();
  } catch (err) {
    showAlert(alertBox, err.message);
  }
});

loadAgents();
