const chatLog = document.getElementById('chat-log');
const chatForm = document.getElementById('chat-form');
const messageInput = document.getElementById('message');
const policyholderIdInput = document.getElementById('policyholder-id');

const prefill = new URLSearchParams(location.search).get('policyHolderId');
if (prefill) policyholderIdInput.value = prefill;

function appendBubble(text, kind) {
  const div = document.createElement('div');
  div.className = `chat-bubble ${kind}`;
  div.textContent = text;
  chatLog.appendChild(div);
  chatLog.scrollTop = chatLog.scrollHeight;
}

chatForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const message = messageInput.value.trim();
  if (!message) return;
  appendBubble(message, 'user');
  messageInput.value = '';

  const policyHolderId = policyholderIdInput.value;
  const path = policyHolderId ? `/genai/chat/policyholders/${policyHolderId}` : '/genai/chat';

  try {
    const response = await apiPost(path, { message });
    appendBubble(response.reply, 'bot');
  } catch (err) {
    appendBubble(`The assistant is unavailable right now (${err.message}). It likely has no OPENAI_API_KEY configured.`, 'error');
  }
});
