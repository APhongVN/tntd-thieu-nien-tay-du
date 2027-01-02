/*
 * TNTD Floating AI Assistant Orb — Draggable, Resizable, Collapsible, Hideable
 * - Glowing circular orb fixed over the app; drag anywhere with pointer/mouse.
 * - Click orb -> opens large resizable Vietnamese chat/command panel (with 5 AI specialists).
 * - Drag top-left corner / bottom-right corner to resize freely (persisted to localStorage).
 * - Minimize / Hide toggle button so user can always show/hide cleanly.
 * - Auto-displays server anomaly notifications pushed by continuous AI log watcher.
 */
(function () {
  if (window.__tntdAiOrb) return;
  window.__tntdAiOrb = true;

  const st = document.createElement('style');
  st.textContent = `
    #aiOrb {
      position: fixed; right: 24px; bottom: 24px; width: 58px; height: 58px; border-radius: 50%;
      background: radial-gradient(circle at 32% 28%, #FDE68A, #E9C46A 45%, #B45309 100%);
      border: 2px solid #FEF3C7; color: #0F172A; font-size: 24px; cursor: grab;
      display: flex; align-items: center; justify-content: center;
      box-shadow: 0 10px 28px rgba(233,196,106,0.45), 0 0 0 4px rgba(233,196,106,0.18);
      z-index: 9300; user-select: none; transition: transform 160ms;
    }
    #aiOrb:hover { transform: scale(1.06); }
    #aiOrb.dragging { cursor: grabbing; transform: scale(1.1); }
    #aiOrbBadge {
      position: absolute; top: -4px; right: -4px; min-width: 20px; height: 20px; padding: 0 5px;
      border-radius: 99px; background: #DC2626; color: #fff; font-size: 11px; font-weight: 800;
      display: none; align-items: center; justify-content: center; border: 2px solid #fff;
    }
    #aiOrbBadge.show { display: flex; animation: pulse 1.2s infinite; }
    #aiPanel {
      position: fixed; right: 24px; bottom: 92px; width: 430px; height: 520px;
      min-width: 300px; min-height: 260px; max-width: 92vw; max-height: 86vh;
      background: var(--surface, #fff); border: 1px solid var(--border-strong, #cbd5e1);
      border-radius: 16px; box-shadow: 0 20px 50px rgba(0,0,0,0.35);
      z-index: 9301; display: none; flex-direction: column; overflow: hidden;
      backdrop-filter: blur(18px);
    }
    #aiPanel.open { display: flex; }
    .orb-head {
      display: flex; align-items: center; justify-content: space-between; gap: 6px; padding: 9px 12px;
      background: var(--console-bg, #0f172a); color: #F8FAFC; cursor: move; user-select: none; flex-shrink: 0;
    }
    .orb-tabs { display: flex; gap: 4px; padding: 6px 10px; background: var(--surface-2, #f1f5f9); border-bottom: 1px solid var(--border); overflow-x: auto; flex-shrink: 0; }
    .orb-agent-btn {
      border: 1px solid var(--border); background: var(--surface); color: var(--text); border-radius: 99px;
      padding: 3px 9px; font-size: 11px; font-weight: 700; cursor: pointer; white-space: nowrap; font-family: inherit;
    }
    .orb-agent-btn.active { background: var(--gold-soft); border-color: var(--gold); color: var(--gold); }
    .orb-chat { flex: 1; overflow-y: auto; padding: 10px 12px; display: flex; flex-direction: column; gap: 8px; min-height: 0; background: var(--bg); }
    .orb-msg { max-width: 92%; padding: 8px 11px; border-radius: 12px; font-size: 12.3px; line-height: 1.5; white-space: pre-wrap; }
    .orb-msg.ai { background: var(--surface); border: 1px solid var(--border); color: var(--text); align-self: flex-start; }
    .orb-msg.user { background: #0284C7; color: #fff; align-self: flex-end; }
    .orb-msg.alert { background: var(--err-soft); border: 1px solid var(--err); color: var(--err); align-self: stretch; font-weight: 600; }
    .orb-foot { display: flex; gap: 6px; padding: 8px 10px; border-top: 1px solid var(--border); background: var(--surface); align-items: center; flex-shrink: 0; }
    .orb-resize {
      position: absolute; left: 0; top: 0; width: 18px; height: 18px; cursor: nwse-resize;
      background: linear-gradient(135deg, var(--gold-raw) 45%, transparent 50%); opacity: 0.7;
    }
    #aiOrbRestore {
      position: fixed; right: 16px; bottom: 14px; padding: 5px 11px; border-radius: 99px;
      background: var(--surface-glass, #fff); border: 1px solid var(--gold); color: var(--gold);
      font-size: 11.5px; font-weight: 700; cursor: pointer; box-shadow: var(--shadow-sm);
      display: none; z-index: 9299; font-family: inherit;
    }
    #aiOrbRestore.show { display: block; }
    #aiOrbAlertToast {
      position: fixed; right: 24px; bottom: 90px; width: 330px; max-width: 90vw;
      background: #1e293b; color: #FEF3C7; border: 2px solid #F87171; border-radius: 12px;
      padding: 10px 12px; box-shadow: 0 14px 32px rgba(0,0,0,0.45); z-index: 9350; display: none; font-size: 12.3px;
    }
    #aiOrbAlertToast.show { display: block; }
  `;
  document.head.appendChild(st);

  const orb = document.createElement('div');
  orb.id = 'aiOrb';
  orb.title = 'Trợ lý AI Tây Du (kéo để di chuyển · bấm để mở chat lớn)';
  orb.innerHTML = `🤖<span id="aiOrbBadge">0</span>`;

  const restoreBtn = document.createElement('button');
  restoreBtn.id = 'aiOrbRestore';
  restoreBtn.textContent = '💬 Hiện Trợ lý AI';
  restoreBtn.onclick = () => { orb.style.display = 'flex'; restoreBtn.classList.remove('show'); };

  const alertToast = document.createElement('div');
  alertToast.id = 'aiOrbAlertToast';

  const panel = document.createElement('div');
  panel.id = 'aiPanel';
  panel.innerHTML = `
    <div class="orb-resize" id="orbResize" title="Kéo góc trên-trái để thay đổi kích thước"></div>
    <div class="orb-head" id="orbHead">
      <span style="font-size:12.5px;font-weight:800;color:#E9C46A">✦ Trợ lý Đa AI Tây Du</span>
      <div style="display:flex;gap:5px">
        <button type="button" class="me-btn-bar" id="orbMinBtn" title="Thu nhỏ về hình tròn">—</button>
        <button type="button" class="me-btn-bar" id="orbHideBtn" title="Ẩn hẳn khỏi màn hình">Ẩn</button>
      </div>
    </div>
    <div class="orb-tabs" id="orbTabs"></div>
    <div class="orb-chat" id="orbChat"></div>
    <div class="orb-foot">
      <input id="orbInput" data-no-expand placeholder="Hỏi AI hoặc gõ lệnh nhanh (vd: kiểm tra lag, xem IP, đánh giá Boss)…" onkeydown="if(event.key==='Enter')window.__orbSend()">
      <button type="button" class="btn primary" style="padding:6px 11px" onclick="window.__orbSend()">Gửi</button>
    </div>`;

  let agents = [];
  let activeAgent = 'ops';
  let orbPos = JSON.parse(localStorage.getItem('tntd_orb_pos') || '{"right":24,"bottom":24}');
  let panPos = JSON.parse(localStorage.getItem('tntd_orb_panel') || '{"right":24,"bottom":92,"width":440,"height":520}');

  function applyOrbPos() {
    orb.style.left = 'auto'; orb.style.top = 'auto';
    orb.style.right = orbPos.right + 'px';
    orb.style.bottom = orbPos.bottom + 'px';
  }
  function applyPanelPos() {
    panel.style.right = panPos.right + 'px';
    panel.style.bottom = panPos.bottom + 'px';
    panel.style.width = panPos.width + 'px';
    panel.style.height = panPos.height + 'px';
  }

  const orbHead = panel.querySelector('#orbHead');
  const orbResize = panel.querySelector('#orbResize');
  const orbMinBtn = panel.querySelector('#orbMinBtn');
  const orbHideBtn = panel.querySelector('#orbHideBtn');

  // Draggable Orb
  let dragOrb = false, movedOrb = false, ox = 0, oy = 0;
  orb.addEventListener('mousedown', e => {
    dragOrb = true; movedOrb = false;
    ox = e.clientX; oy = e.clientY;
    orb.classList.add('dragging');
  });
  window.addEventListener('mousemove', e => {
    if (dragOrb) {
      const dx = e.clientX - ox, dy = e.clientY - oy;
      if (Math.abs(dx) + Math.abs(dy) > 3) movedOrb = true;
      ox = e.clientX; oy = e.clientY;
      const curR = parseInt(orb.style.right || '24', 10), curB = parseInt(orb.style.bottom || '24', 10);
      orbPos.right = Math.max(8, Math.min(innerWidth - 68, curR - dx));
      orbPos.bottom = Math.max(8, Math.min(innerHeight - 68, curB - dy));
      applyOrbPos();
    }
  });
  window.addEventListener('mouseup', () => {
    if (dragOrb) {
      dragOrb = false; orb.classList.remove('dragging');
      if (movedOrb) localStorage.setItem('tntd_orb_pos', JSON.stringify(orbPos));
      else togglePanel();
    }
  });

  // Draggable Panel Header
  let dragPan = false, resPan = false;
  orbHead?.addEventListener('mousedown', e => {
    if (e.target.tagName === 'BUTTON') return;
    dragPan = true; ox = e.clientX; oy = e.clientY;
  });
  orbResize?.addEventListener('mousedown', e => {
    e.stopPropagation(); resPan = true; ox = e.clientX; oy = e.clientY;
  });
  window.addEventListener('mousemove', e => {
    const dx = e.clientX - ox, dy = e.clientY - oy;
    if (dragPan) {
      ox = e.clientX; oy = e.clientY;
      const curR = parseInt(panel.style.right || '24', 10), curB = parseInt(panel.style.bottom || '92', 10);
      panPos.right = Math.max(8, Math.min(innerWidth - 280, curR - dx));
      panPos.bottom = Math.max(8, Math.min(innerHeight - 200, curB - dy));
      applyPanelPos();
    } else if (resPan) {
      ox = e.clientX; oy = e.clientY;
      panPos.width = Math.max(300, Math.min(innerWidth - 40, parseInt(panel.style.width || '440', 10) - dx));
      panPos.height = Math.max(260, Math.min(innerHeight - 60, parseInt(panel.style.height || '520', 10) + dy));
      applyPanelPos();
    }
  });
  window.addEventListener('mouseup', () => {
    if (dragPan) { dragPan = false; localStorage.setItem('tntd_orb_panel', JSON.stringify(panPos)); }
    if (resPan) { resPan = false; localStorage.setItem('tntd_orb_panel', JSON.stringify(panPos)); }
  });

  orbMinBtn?.addEventListener('click', () => { panel.classList.remove('open'); localStorage.setItem('tntd_orb_panel', JSON.stringify(panPos)); });
  orbHideBtn?.addEventListener('click', () => {
    panel.classList.remove('open');
    orb.style.display = 'none';
    restoreBtn.classList.add('show');
  });

  function pushChat(text, cls = 'ai') {
    const box = document.getElementById('orbChat');
    const d = document.createElement('div');
    d.className = 'orb-msg ' + cls;
    d.textContent = text;
    box.appendChild(d);
    box.scrollTop = box.scrollHeight;
  }

  function togglePanel() {
    const open = panel.classList.toggle('open');
    if (open && !document.getElementById('orbChat').children.length) {
      pushChat('Xin chào! Tôi là trợ lý Đa AI Tây Du (Bảo vệ / Vận hành / Biên tập / Cộng đồng / Kinh tế).\nBạn có thể kéo viền góc trên-trái để đổi kích thước, kéo thanh tiêu đề để di chuyển, hoặc bấm Ẩn để thu gọn.');
    }
  }

  async function loadOrbAgents() {
    try {
      const d = await (await fetch('/api/ai/agents')).json();
      agents = d.agents || [];
      document.getElementById('orbTabs').innerHTML = agents.map(a =>
        `<button type="button" class="orb-agent-btn ${a.id===activeAgent?'active':''}" onclick="window.__orbPick('${a.id}')">${a.emoji} ${a.name}</button>`
      ).join('');
      if (d.alerts?.length) setBadge(d.alerts.length);
    } catch {}
  }
  function setBadge(n) {
    const b = document.getElementById('aiOrbBadge');
    b.textContent = n; b.classList.toggle('show', n > 0);
  }
  window.__orbPick = id => { activeAgent = id; loadOrbAgents(); pushChat('Đã chuyển sang ' + (agents.find(a=>a.id===id)?.name || id) + '. Mức nghiêm khắc: ' + (agents.find(a=>a.id===id)?.strictness || 'Nghiêm khắc')); };

  window.__orbSend = async () => {
    const inp = document.getElementById('orbInput');
    const msg = inp.value.trim(); if (!msg) return;
    inp.value = '';
    pushChat(msg, 'user');
    try {
      const d = await (await fetch('/api/ai/agents/chat', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ agent_id: activeAgent, message: msg }) })).json();
      pushChat(d.reply || 'Không có phản hồi.');
    } catch (e) { pushChat('Lỗi kết nối AI.', 'alert'); }
  };

  // Poll anomalies every 6s -> show instant server anomaly notification!
  let lastAlertId = '';
  async function pollAnomalies() {
    try {
      const d = await (await fetch('/api/ai/alerts')).json();
      const list = d.alerts || [];
      setBadge(list.length);
      if (list.length && list[0].id !== lastAlertId) {
        lastAlertId = list[0].id;
        const a = list[0];
        alertToast.innerHTML = `<strong>${a.emoji} ${a.agent_name}: ${a.title}</strong><div style="margin-top:3px;color:#e2e8f0">${a.detail}</div>`;
        alertToast.classList.add('show');
        setTimeout(() => alertToast.classList.remove('show'), 6500);
        if (panel.classList.contains('open')) pushChat(`${a.emoji} ${a.agent_name}: ${a.title}\n${a.detail}`, 'alert');
      }
    } catch {}
  }

  function initOrb() {
    document.body.appendChild(orb);
    document.body.appendChild(restoreBtn);
    document.body.appendChild(alertToast);
    document.body.appendChild(panel);
    applyOrbPos();
    applyPanelPos();
    loadOrbAgents();
    pollAnomalies();
    setInterval(pollAnomalies, 6000);
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', initOrb);
  else initOrb();
})();
