const alertBox = document.getElementById('alert');
const resultsCard = document.getElementById('results-card');
const rowsBody = document.getElementById('rows');
const searchForm = document.getElementById('search-form');
const addForm = document.getElementById('add-form');

const STATUSES = ['ACTIVE', 'LAPSED', 'CANCELLED'];

const prefill = new URLSearchParams(location.search).get('policyHolderId');
if (prefill) {
  searchForm.elements.policyHolderId.value = prefill;
  addForm.elements.policyHolderId.value = prefill;
}

function statusSelectHtml(policyId, current) {
  const options = STATUSES.map((s) => `<option value="${s}" ${s === current ? 'selected' : ''}>${s}</option>`).join('');
  return `
    <select data-status-for="${policyId}">${options}</select>
    <button class="btn btn-sm" data-update="${policyId}">Update</button>
  `;
}

async function search(policyHolderId) {
  clearAlert(alertBox);
  try {
    const policies = await apiGet(`/policies/policies/policyholder/${policyHolderId}`);
    resultsCard.style.display = 'block';
    if (!policies.length) {
      rowsBody.innerHTML = '<tr><td colspan="9" class="muted">No policies for this customer.</td></tr>';
      return;
    }
    rowsBody.innerHTML = policies.map((p) => `
      <tr>
        <td>${p.id}</td>
        <td>${escapeHtml(p.policyNumber || '—')}</td>
        <td>${p.vehicleId}</td>
        <td>${escapeHtml(p.coverageType)}</td>
        <td>${formatMoney(p.premiumAmount)}</td>
        <td>${formatMoney(p.deductible)}</td>
        <td>${escapeHtml(p.effectiveDate || '?')} &rarr; ${escapeHtml(p.expirationDate || '?')}</td>
        <td><span class="badge ${statusBadgeClass(p.status)}">${escapeHtml(p.status)}</span></td>
        <td>
          ${statusSelectHtml(p.id, p.status)}
          <button class="btn btn-sm" data-premium="${p.id}">Premium</button>
        </td>
      </tr>
    `).join('');
  } catch (err) {
    resultsCard.style.display = 'none';
    showAlert(alertBox, err.message);
  }
}

searchForm.addEventListener('submit', (e) => {
  e.preventDefault();
  search(searchForm.elements.policyHolderId.value);
});

rowsBody.addEventListener('click', async (e) => {
  const updateId = e.target.dataset.update;
  const premiumId = e.target.dataset.premium;
  try {
    if (updateId) {
      const select = rowsBody.querySelector(`[data-status-for="${updateId}"]`);
      await apiPatch(`/policies/policies/${updateId}/status`, { status: select.value });
      await search(searchForm.elements.policyHolderId.value);
    } else if (premiumId) {
      const summary = await apiGet(`/policies/policies/${premiumId}/premium`);
      showAlert(alertBox, `Policy #${summary.policyId}: ${summary.coverageType}, premium ${formatMoney(summary.premiumAmount)}, deductible ${formatMoney(summary.deductible)}, status ${summary.status}`, 'info');
    }
  } catch (err) {
    showAlert(alertBox, err.message);
  }
});

addForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearAlert(alertBox);
  const data = Object.fromEntries(new FormData(addForm).entries());
  Object.keys(data).forEach((k) => { if (data[k] === '') delete data[k]; });
  try {
    await apiPost('/policies/policies', data);
    addForm.reset();
    if (prefill) addForm.elements.policyHolderId.value = prefill;
    if (searchForm.elements.policyHolderId.value === data.policyHolderId) {
      await search(data.policyHolderId);
    }
  } catch (err) {
    showAlert(alertBox, err.message);
  }
});

if (prefill) search(prefill);
