const id = new URLSearchParams(location.search).get('id');
const alertBox = document.getElementById('alert');
const profileBox = document.getElementById('profile');
const editForm = document.getElementById('edit-form');
const vehicleRows = document.getElementById('vehicle-rows');

document.getElementById('link-policies').href = `policies.html?policyHolderId=${id}`;
document.getElementById('link-claims').href = `claims.html?policyHolderId=${id}`;
document.getElementById('link-assistant').href = `assistant.html?policyHolderId=${id}`;

let current = null;

async function loadCustomer() {
  if (!id) {
    showAlert(alertBox, 'No customer id provided.');
    return;
  }
  try {
    current = await apiGet(`/customers/policyholders/${id}`);
    document.getElementById('title').textContent = `${current.firstName} ${current.lastName}`;
    profileBox.innerHTML = `
      <div class="form-grid">
        <div><strong>Email</strong><br>${escapeHtml(current.email || '—')}</div>
        <div><strong>Phone</strong><br>${escapeHtml(current.phone || '—')}</div>
        <div><strong>Date of birth</strong><br>${escapeHtml(current.dateOfBirth || '—')}</div>
        <div><strong>License #</strong><br>${escapeHtml(current.licenseNumber || '—')}</div>
        <div><strong>Address</strong><br>${escapeHtml(current.address || '—')}</div>
        <div><strong>City / State / ZIP</strong><br>${escapeHtml(current.city || '—')}, ${escapeHtml(current.state || '—')} ${escapeHtml(current.zip || '')}</div>
      </div>
    `;
    for (const [key, value] of Object.entries(current)) {
      if (editForm.elements[key]) editForm.elements[key].value = value ?? '';
    }
    renderVehicles(current.vehicles || []);
  } catch (err) {
    showAlert(alertBox, err.message);
  }
}

function renderVehicles(vehicles) {
  if (!vehicles.length) {
    vehicleRows.innerHTML = '<tr><td colspan="5" class="muted">No vehicles on file.</td></tr>';
    return;
  }
  vehicleRows.innerHTML = vehicles.map((v) => `
    <tr>
      <td>${escapeHtml(v.vin)}</td>
      <td>${escapeHtml(v.make)}</td>
      <td>${escapeHtml(v.model)}</td>
      <td>${escapeHtml(v.year ?? '—')}</td>
      <td>${escapeHtml(v.licensePlate || '—')}</td>
    </tr>
  `).join('');
}

document.getElementById('edit-toggle').addEventListener('click', () => {
  editForm.style.display = editForm.style.display === 'none' ? 'block' : 'none';
});

editForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearAlert(alertBox);
  const data = Object.fromEntries(new FormData(editForm).entries());
  Object.keys(data).forEach((k) => { if (data[k] === '') delete data[k]; });
  try {
    await apiPut(`/customers/policyholders/${id}`, data);
    editForm.style.display = 'none';
    await loadCustomer();
  } catch (err) {
    showAlert(alertBox, err.message);
  }
});

document.getElementById('vehicle-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  clearAlert(alertBox);
  const form = e.target;
  const data = Object.fromEntries(new FormData(form).entries());
  Object.keys(data).forEach((k) => { if (data[k] === '') delete data[k]; });
  if (data.vin) data.vin = data.vin.toUpperCase();
  try {
    await apiPost(`/customers/policyholders/${id}/vehicles`, data);
    form.reset();
    await loadCustomer();
  } catch (err) {
    showAlert(alertBox, err.message);
  }
});

loadCustomer();
