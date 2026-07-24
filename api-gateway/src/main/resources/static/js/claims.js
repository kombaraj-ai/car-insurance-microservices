const alertBox = document.getElementById('alert');
const resultsCard = document.getElementById('results-card');
const rowsBody = document.getElementById('rows');
const searchForm = document.getElementById('search-form');
const addForm = document.getElementById('add-form');

const STATUSES = ['FILED', 'UNDER_REVIEW', 'APPROVED', 'DENIED', 'PAID', 'CLOSED'];

const prefill = new URLSearchParams(location.search).get('policyHolderId');
if (prefill) {
  searchForm.elements.policyHolderId.value = prefill;
  addForm.elements.policyHolderId.value = prefill;
}

function statusControlsHtml(claim) {
  const options = STATUSES.map((s) => `<option value="${s}" ${s === claim.status ? 'selected' : ''}>${s}</option>`).join('');
  return `
    <div style="display:flex; flex-direction:column; gap:0.3rem;">
      <span class="badge ${statusBadgeClass(claim.status)}">${escapeHtml(claim.status)}</span>
      <select data-status-for="${claim.id}">${options}</select>
      <input type="number" step="0.01" placeholder="Payout" data-payout-for="${claim.id}" value="${claim.payoutAmount ?? ''}" style="width:100px;">
      <button class="btn btn-sm" data-update="${claim.id}">Update</button>
      <button class="btn btn-sm" data-timeline="${claim.id}">Timeline</button>
    </div>
  `;
}

async function search(policyHolderId) {
  clearAlert(alertBox);
  try {
    const claims = await apiGet(`/claims/claims/policyholder/${policyHolderId}`);
    resultsCard.style.display = 'block';
    if (!claims.length) {
      rowsBody.innerHTML = '<tr><td colspan="9" class="muted">No claims for this customer.</td></tr>';
      return;
    }
    rowsBody.innerHTML = claims.map((c) => `
      <tr>
        <td>${c.id}</td>
        <td>${c.policyId}</td>
        <td>${c.vehicleId}</td>
        <td>${c.agentId ?? '—'}</td>
        <td>${escapeHtml(c.incidentDate || '—')}</td>
        <td>${escapeHtml(c.filedDate || '—')}</td>
        <td>${escapeHtml(c.description || '—')}</td>
        <td>${formatMoney(c.estimatedDamageAmount)}</td>
        <td>${statusControlsHtml(c)}</td>
        <td></td>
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
  const timelineId = e.target.dataset.timeline;
  try {
    if (updateId) {
      const select = rowsBody.querySelector(`[data-status-for="${updateId}"]`);
      const payoutInput = rowsBody.querySelector(`[data-payout-for="${updateId}"]`);
      const body = { status: select.value };
      if (payoutInput.value !== '') body.payoutAmount = payoutInput.value;
      await apiPatch(`/claims/claims/${updateId}/status`, body);
      await search(searchForm.elements.policyHolderId.value);
    } else if (timelineId) {
      const timeline = await apiGet(`/claims/claims/${timelineId}/timeline`);
      const agent = timeline.assignedAgent
        ? `${timeline.assignedAgent.firstName} ${timeline.assignedAgent.lastName} (${timeline.assignedAgent.email})`
        : 'Unassigned';
      showAlert(alertBox, `Claim #${timeline.claimId}: filed ${timeline.filedDate}, incident ${timeline.incidentDate}, status ${timeline.status}, agent: ${agent}`, 'info');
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
    await apiPost('/claims/claims', data);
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
