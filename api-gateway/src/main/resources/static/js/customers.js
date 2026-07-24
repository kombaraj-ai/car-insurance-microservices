const alertBox = document.getElementById('alert');
const rowsBody = document.getElementById('rows');
const countLabel = document.getElementById('count');

async function loadCustomers() {
  try {
    const customers = await apiGet('/customers/policyholders');
    countLabel.textContent = `${customers.length} total`;
    if (!customers.length) {
      rowsBody.innerHTML = '<tr><td colspan="7" class="muted">No customers yet.</td></tr>';
      return;
    }
    rowsBody.innerHTML = customers.map((c) => `
      <tr>
        <td>${c.id}</td>
        <td><a href="customer-detail.html?id=${c.id}">${escapeHtml(c.firstName)} ${escapeHtml(c.lastName)}</a></td>
        <td>${escapeHtml(c.city || '')}${c.city && c.state ? ', ' : ''}${escapeHtml(c.state || '')}</td>
        <td>${escapeHtml(c.phone || '—')}</td>
        <td>${escapeHtml(c.email || '—')}</td>
        <td>${(c.vehicles || []).length}</td>
        <td>
          <a class="btn btn-sm" href="customer-detail.html?id=${c.id}">View</a>
          <button class="btn btn-sm btn-danger" data-delete="${c.id}">Delete</button>
        </td>
      </tr>
    `).join('');
  } catch (err) {
    showAlert(alertBox, err.message);
  }
}

rowsBody.addEventListener('click', async (e) => {
  const id = e.target.dataset.delete;
  if (!id) return;
  if (!confirm('Delete this customer? This cannot be undone.')) return;
  try {
    await apiDelete(`/customers/policyholders/${id}`);
    await loadCustomers();
  } catch (err) {
    showAlert(alertBox, err.message);
  }
});

document.getElementById('add-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  clearAlert(alertBox);
  const form = e.target;
  const data = Object.fromEntries(new FormData(form).entries());
  Object.keys(data).forEach((k) => { if (data[k] === '') delete data[k]; });
  try {
    await apiPost('/customers/policyholders', data);
    form.reset();
    await loadCustomers();
  } catch (err) {
    showAlert(alertBox, err.message);
  }
});

loadCustomers();
