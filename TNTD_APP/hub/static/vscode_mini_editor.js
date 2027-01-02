/*
 * Universal VS Code-style Expandable Mini-Editor (v2 clean)
 * - Auto-attaches a crisp inline expand button (⤢) to EVERY editable text input / textarea.
 * - Supports Alt+E while focused in any input/textarea.
 * - Modal with line numbers, MC color / hex / YAML / JSON highlighting, wrap toggle, MC preview, Ctrl+S apply, Esc close.
 */
(function () {
  if (window.__tntdMiniEditorV2) return;
  window.__tntdMiniEditorV2 = true;

  const style = document.createElement('style');
  style.textContent = `
    .me-wrap {
      position: relative;
      display: flex;
      align-items: stretch;
      flex: 1;
      min-width: 0;
      width: 100%;
    }
    .me-wrap > input,
    .me-wrap > textarea {
      padding-right: 30px !important;
      width: 100% !important;
      min-width: 0 !important;
    }
    .me-btn-in {
      position: absolute;
      top: 50%;
      right: 5px;
      transform: translateY(-50%);
      width: 22px;
      height: 22px;
      padding: 0;
      border-radius: 6px;
      border: 1px solid var(--border, #cbd5e1);
      background: var(--surface, #fff);
      color: var(--text-muted, #64748b);
      cursor: pointer;
      font-size: 11px;
      line-height: 1;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      opacity: 0.72;
      transition: opacity 140ms, border-color 140ms, color 140ms;
      z-index: 2;
    }
    .me-wrap.is-ta .me-btn-in {
      top: 7px;
      transform: none;
    }
    .me-btn-in:hover,
    .me-wrap:hover .me-btn-in {
      opacity: 1;
      border-color: var(--jade, #0284c7);
      color: var(--jade, #0284c7);
    }
    #meModal {
      position: fixed; inset: 0; z-index: 9800; background: rgba(2,6,23,0.72);
      backdrop-filter: blur(8px); display: none; align-items: center; justify-content: center; padding: 20px;
    }
    #meModal.open { display: flex; }
    .me-card {
      width: min(920px, 96vw); height: min(82vh, 720px); display: flex; flex-direction: column;
      background: #0D1117; color: #E6EDF3; border: 1px solid #30363D; border-radius: 16px;
      overflow: hidden; box-shadow: 0 28px 68px rgba(0,0,0,0.6);
    }
    .me-head {
      display: flex; align-items: center; justify-content: space-between; gap: 10px; padding: 11px 15px;
      background: #161B22; border-bottom: 1px solid #30363D; font-size: 13px;
    }
    .me-preview {
      display: none; padding: 8px 14px; background: #100010f5; border-bottom: 1px solid #6b21a8;
      font-family: "JetBrains Mono", Consolas, monospace; font-size: 12.5px; line-height: 1.5;
      max-height: 110px; overflow-y: auto; white-space: pre-wrap;
    }
    .me-preview.show { display: block; }
    .me-body { position: relative; flex: 1; display: flex; overflow: hidden; font-family: "JetBrains Mono", Consolas, monospace; font-size: 13.5px; line-height: 1.62; }
    .me-gutter {
      width: 48px; padding: 12px 7px; text-align: right; color: #6E7681; background: #0D1117;
      border-right: 1px solid #21262D; user-select: none; overflow: hidden; white-space: pre; flex-shrink: 0;
    }
    .me-stack { position: relative; flex: 1; overflow: auto; }
    .me-hl, .me-ta {
      margin: 0; padding: 12px 15px; font: inherit; line-height: inherit; letter-spacing: 0;
      tab-size: 2; width: 100%; min-height: 100%; box-sizing: border-box;
    }
    .me-wrap-on .me-hl, .me-wrap-on .me-ta { white-space: pre-wrap; word-break: break-word; }
    .me-wrap-off .me-hl, .me-wrap-off .me-ta { white-space: pre; }
    .me-hl { position: absolute; inset: 0; pointer-events: none; color: #E6EDF3; }
    .me-ta {
      position: relative; background: transparent; color: transparent; caret-color: #E9C46A;
      border: none; outline: none; resize: none;
    }
    .me-foot {
      display: flex; align-items: center; justify-content: space-between; padding: 8px 15px;
      background: #161B22; border-top: 1px solid #30363D; font-size: 11.5px; gap: 8px;
    }
    .tok-hex { color: #79C0FF; font-weight: 600; }
    .tok-mc { color: #F2CC60; font-weight: 600; }
    .tok-key { color: #7EE787; }
    .tok-str { color: #A5D6FF; }
    .tok-com { color: #8B949E; font-style: italic; }
    .me-btn-bar { border: 1px solid #30363D; background: #21262D; color: #E6EDF3; padding: 4px 10px; border-radius: 8px; cursor: pointer; font-size: 12px; font-weight: 600; }
    .me-btn-bar.primary { background: #0284C7; border-color: #0284C7; color: #fff; }
  `;

  let activeTarget = null;
  let wrapOn = true;
  let showPrev = false;

  const esc = s => (s || '').replace(/[&<>]/g, m => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;' }[m]));
  const MC_HEX = { '0':'#000','1':'#00A','2':'#0A0','3':'#0AA','4':'#A00','5':'#A0A','6':'#FA0','7':'#AAA','8':'#555','9':'#55F','a':'#5F5','b':'#5FF','c':'#F55','d':'#F5F','e':'#FF5','f':'#FFF' };

  function renderMcPreview(raw) {
    let color = '#E2E8F0', out = '', last = 0, m;
    const re = /<#([0-9a-fA-F]{6})>|&#([0-9a-fA-F]{6})|[&§]([0-9a-fk-orA-FK-OR])/g;
    while ((m = re.exec(raw)) !== null) {
      out += `<span style="color:${color}">${esc(raw.slice(last, m.index))}</span>`;
      if (m[1]) color = '#' + m[1];
      else if (m[2]) color = '#' + m[2];
      else if (MC_HEX[m[3].toLowerCase()]) color = MC_HEX[m[3].toLowerCase()];
      else if (m[3].toLowerCase() === 'r') color = '#E2E8F0';
      last = re.lastIndex;
    }
    out += `<span style="color:${color}">${esc(raw.slice(last))}</span>`;
    return out;
  }

  function highlight(raw) {
    let h = esc(raw);
    h = h.replace(/(&lt;#[0-9a-fA-F]{6}&gt;|&#[0-9a-fA-F]{6})/g, '<span class="tok-hex">$1</span>');
    h = h.replace(/([&§][0-9a-fk-orA-FK-OR])/g, '<span class="tok-mc">$1</span>');
    h = h.replace(/^(\s*#.*)$/gm, '<span class="tok-com">$1</span>');
    h = h.replace(/^(\s*[a-zA-Z0-9_-]+:)/gm, '<span class="tok-key">$1</span>');
    h = h.replace(/(".*?")/g, '<span class="tok-str">$1</span>');
    return h + '\n';
  }

  function refresh() {
    const ta = document.getElementById('meTa');
    if (!ta) return;
    const val = ta.value;
    const lines = val.split('\n');
    document.getElementById('meGutter').textContent = lines.map((_, i) => i + 1).join('\n');
    document.getElementById('meHl').innerHTML = highlight(val);
    document.getElementById('meCount').textContent = `${lines.length} dòng · ${val.length} ký tự`;
    if (showPrev) document.getElementById('mePreview').innerHTML = renderMcPreview(val);
    const st = document.getElementById('meStatus');
    const tr = val.trim();
    if ((tr.startsWith('{') && tr.endsWith('}')) || (tr.startsWith('[') && tr.endsWith(']'))) {
      try { JSON.parse(tr); st.textContent = 'JSON hợp lệ'; st.style.color = '#3FB950'; }
      catch (e) { st.textContent = 'Lỗi JSON: ' + e.message; st.style.color = '#F85149'; }
    } else if (/[&§][lLoO]/.test(val)) {
      st.textContent = 'Lưu ý: chứa &l hoặc &o'; st.style.color = '#D29922';
    } else {
      st.textContent = 'Hợp lệ'; st.style.color = '#3FB950';
    }
  }

  function openFor(el, title) {
    const modal = document.getElementById('meModal');
    if (!modal) return;
    activeTarget = el;
    document.getElementById('meTitle').textContent = title || el.dataset?.expand || el.placeholder || 'Trình soạn thảo';
    const ta = document.getElementById('meTa');
    ta.value = el.value || '';
    showPrev = /[<&§][#0-9a-fA-F]/.test(ta.value);
    document.getElementById('mePreview').classList.toggle('show', showPrev);
    modal.classList.add('open');
    refresh();
    ta.focus();
  }

  function closeModal(apply) {
    const modal = document.getElementById('meModal');
    if (apply && activeTarget) {
      activeTarget.value = document.getElementById('meTa').value;
      activeTarget.dispatchEvent(new Event('input', { bubbles: true }));
      activeTarget.dispatchEvent(new Event('change', { bubbles: true }));
    }
    if (modal) modal.classList.remove('open');
    activeTarget = null;
  }

  function isExpandable(el) {
    if (!el || el.dataset.meBound || el.dataset.noExpand !== undefined) return false;
    if (el.id === 'meTa' || el.id === 'ideFallback') return false;
    if (el.closest('#meModal')) return false;
    if (el.tagName === 'TEXTAREA') return true;
    if (el.tagName === 'INPUT') {
      const t = (el.type || 'text').toLowerCase();
      if (t !== 'text' && t !== 'search') return false;
      if (el.style.width && parseInt(el.style.width, 10) > 0 && parseInt(el.style.width, 10) < 145) return false;
      return true;
    }
    return false;
  }

  function wrapOne(el) {
    if (!isExpandable(el)) return;
    el.dataset.meBound = '1';
    const parent = el.parentElement;
    if (!parent || parent.classList.contains('me-wrap')) return;
    const wrap = document.createElement('div');
    wrap.className = 'me-wrap' + (el.tagName === 'TEXTAREA' ? ' is-ta' : '');
    if (el.style.maxWidth) { wrap.style.maxWidth = el.style.maxWidth; wrap.style.flex = '0 1 ' + el.style.maxWidth; el.style.maxWidth = '100%'; }
    parent.insertBefore(wrap, el);
    wrap.appendChild(el);
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'me-btn-in';
    btn.title = 'Mở rộng ô nhập (Alt+E)';
    btn.textContent = '⤢';
    btn.tabIndex = -1;
    btn.onclick = (ev) => { ev.preventDefault(); ev.stopPropagation(); openFor(el); };
    wrap.appendChild(btn);
  }

  window.openMiniEditor = openFor;
  window.closeModalInternal = closeModal;
  window.attachMiniEditors = function () {
    document.querySelectorAll('input, textarea').forEach(wrapOne);
  };

  function init() {
    document.head.appendChild(style);

    const modal = document.createElement('div');
    modal.id = 'meModal';
    modal.innerHTML = `
      <div class="me-card">
        <div class="me-head">
          <div>
            <strong id="meTitle" style="color:#E9C46A">Trình soạn thảo</strong>
            <span style="color:#8B949E;font-size:11px;margin-left:8px">Alt+E để mở · Ctrl+S áp dụng · Esc hủy</span>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap">
            <button type="button" class="me-btn-bar" id="meWrapBtn">Xuống dòng: Bật</button>
            <button type="button" class="me-btn-bar" id="mePrevBtn">Xem màu MC</button>
            <button type="button" class="me-btn-bar" id="meCancel">Hủy</button>
            <button type="button" class="me-btn-bar primary" id="meApply">Áp dụng (Ctrl+S)</button>
          </div>
        </div>
        <div class="me-preview" id="mePreview"></div>
        <div class="me-body me-wrap-on" id="meBody">
          <div class="me-gutter" id="meGutter">1</div>
          <div class="me-stack" id="meStack">
            <pre class="me-hl" id="meHl"></pre>
            <textarea class="me-ta" id="meTa" spellcheck="false"></textarea>
          </div>
        </div>
        <div class="me-foot">
          <span id="meStatus" style="color:#3FB950">Hợp lệ</span>
          <span id="meCount" style="color:#8B949E">0 dòng · 0 ký tự</span>
        </div>
      </div>`;
    document.body.appendChild(modal);

    document.getElementById('meTa').addEventListener('input', refresh);
    document.getElementById('meWrapBtn').onclick = () => {
      wrapOn = !wrapOn;
      document.getElementById('meBody').className = 'me-body ' + (wrapOn ? 'me-wrap-on' : 'me-wrap-off');
      document.getElementById('meWrapBtn').textContent = 'Xuống dòng: ' + (wrapOn ? 'Bật' : 'Tắt');
    };
    document.getElementById('mePrevBtn').onclick = () => {
      showPrev = !showPrev;
      document.getElementById('mePreview').classList.toggle('show', showPrev);
      refresh();
    };
    document.getElementById('meCancel').onclick = () => closeModal(false);
    document.getElementById('meApply').onclick = () => closeModal(true);
    modal.addEventListener('click', e => { if (e.target === modal) closeModal(false); });

    document.addEventListener('keydown', e => {
      if (modal.classList.contains('open')) {
        if (e.key === 'Escape') { e.preventDefault(); closeModal(false); }
        if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 's') { e.preventDefault(); closeModal(true); }
        return;
      }
      if (e.altKey && e.key.toLowerCase() === 'e') {
        const a = document.activeElement;
        if (a && ((a.tagName === 'TEXTAREA') || (a.tagName === 'INPUT' && (!a.type || a.type === 'text' || a.type === 'search')))) {
          e.preventDefault();
          openFor(a);
        }
      }
    });

    window.attachMiniEditors();
    const obs = new MutationObserver(() => window.attachMiniEditors());
    obs.observe(document.body, { childList: true, subtree: true });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
