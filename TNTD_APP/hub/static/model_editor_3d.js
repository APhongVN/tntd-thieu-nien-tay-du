/*
 * Blockbench-lite Interactive 3D .bbmodel Editor
 * Features: shaded solid faces w/ directional lighting, wireframe toggle, ground grid, XYZ gizmo,
 * orbit/pan/zoom camera + presets, click-to-select cube, Outliner (add/duplicate/delete/visibility),
 * Transform & Color Inspector, Undo/Redo, AI Quick Parts, Animation Preview, embedded textures, Save & Export.
 */
(function () {
  const DEFAULT_COLORS = ['#E9C46A', '#8ECAE6', '#F4A261', '#A78BFA', '#34D399', '#FB7185', '#94A3B8', '#FCD34D'];
  const FACES = [
    { idx: [0, 3, 2, 1], n: [0, 0, -1] }, // north (-Z)
    { idx: [4, 5, 6, 7], n: [0, 0, 1] },  // south (+Z)
    { idx: [0, 1, 5, 4], n: [0, -1, 0] }, // down (-Y)
    { idx: [3, 7, 6, 2], n: [0, 1, 0] },  // up (+Y)
    { idx: [0, 4, 7, 3], n: [-1, 0, 0] }, // west (-X)
    { idx: [1, 2, 6, 5], n: [1, 0, 0] },  // east (+X)
  ];
  const EDGES = [[0,1],[1,2],[2,3],[3,0],[4,5],[5,6],[6,7],[7,4],[0,4],[1,5],[2,6],[3,7]];

  let model = null;
  let selectedIdx = -1;
  let undoStack = [], redoStack = [];
  let wireOnly = false;
  let animPlaying = true;
  let animMode = 'idle';
  let rotY = 0.65, rotX = -0.32, zoom = 9.5, panX = 0, panY = 20;
  let dragging = false, dragBtn = 0, lastX = 0, lastY = 0, moved = false;
  let renderedQuads = []; // for hit-testing
  let t0 = performance.now();

  const snapshot = () => JSON.stringify(model ? model.elements : []);
  const newUuid = () => (typeof crypto !== 'undefined' && crypto.randomUUID) ? crypto.randomUUID() : ('el_' + Date.now() + '_' + Math.random().toString(36).slice(2, 9));
  const esc = s => String(s ?? '').replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
  function buildDoc() {
    if (!model) return null;
    const base = (model.doc && typeof model.doc === 'object') ? JSON.parse(JSON.stringify(model.doc)) : {};
    base.name = model.name || base.name || 'custom_model';
    base.meta = base.meta || { format_version: '4.10', model_format: 'free', box_uv: false };
    base.resolution = base.resolution || { width: 64, height: 64 };
    base.groups = base.groups || (model.bones || []).map(n => ({ name: n, origin: [8, 0, 8] }));
    base.outliner = base.outliner || [];
    base.animations = base.animations || (model.animations || []).map(a => ({ name: a.name, loop: a.loop || 'loop', length: a.length || 1.0, animators: {} }));
    base.textures = base.textures || (model.textures || []).filter(t => t.has_preview).map(t => ({ name: t.name, width: t.width || 16, height: t.height || 16, source: t.source || '' }));
    const oldElems = {};
    (base.elements || []).forEach(e => { if (e && e.uuid) oldElems[e.uuid] = e; });
    base.elements = (model.elements || []).map((el, i) => {
      const uid = el.uuid || newUuid();
      const prev = oldElems[uid] || {};
      return {
        ...prev,
        uuid: uid,
        name: el.name || ('cube_' + i),
        from: (el.from || [0, 0, 0]).map(Number),
        to: (el.to || [4, 4, 4]).map(Number),
        origin: (el.origin || [0, 0, 0]).map(Number),
        rotation: (el.rotation || [0, 0, 0]).map(Number),
        color: typeof el.color === 'number' ? el.color : (prev.color ?? (i % 8)),
        _tntd_hex: el.hex || prev._tntd_hex || '',
        visibility: el.visible !== false,
        ...(el.faces ? { faces: el.faces } : (prev.faces ? { faces: prev.faces } : {})),
      };
    });
    return base;
  }
  window.m3dGetDoc = buildDoc;
  function pushUndo() {
    if (!model) return;
    undoStack.push(snapshot());
    if (undoStack.length > 40) undoStack.shift();
    redoStack = [];
  }
  function hexToRgb(hex) {
    const h = (hex || '#E9C46A').replace('#', '');
    if (h.length !== 6) return [233, 196, 106];
    return [parseInt(h.slice(0,2),16), parseInt(h.slice(2,4),16), parseInt(h.slice(4,6),16)];
  }
  function elemColor(el, i) {
    if (el.hex && /^#[0-9a-fA-F]{6}$/.test(el.hex)) return el.hex;
    return DEFAULT_COLORS[(typeof el.color === 'number' ? el.color : i) % DEFAULT_COLORS.length];
  }
  function rotateVec(p, origin, deg) {
    let x = p[0] - origin[0], y = p[1] - origin[1], z = p[2] - origin[2];
    const rx = (deg[0] || 0) * Math.PI / 180;
    const ry = (deg[1] || 0) * Math.PI / 180;
    const rz = (deg[2] || 0) * Math.PI / 180;
    if (rx) { const c = Math.cos(rx), s = Math.sin(rx); const ny = y*c - z*s, nz = y*s + z*c; y = ny; z = nz; }
    if (ry) { const c = Math.cos(ry), s = Math.sin(ry); const nx = x*c + z*s, nz = -x*s + z*c; x = nx; z = nz; }
    if (rz) { const c = Math.cos(rz), s = Math.sin(rz); const nx = x*c - y*s, ny = x*s + y*c; x = nx; y = ny; }
    return [x + origin[0], y + origin[1], z + origin[2]];
  }
  function rotateNormal(n, deg) {
    return rotateVec(n, [0,0,0], deg);
  }
  function project(x, y, z, w, h, ryNow, rxNow) {
    const cy = Math.cos(ryNow), sy = Math.sin(ryNow);
    const cx = Math.cos(rxNow), sx = Math.sin(rxNow);
    const x1 = x * cy - z * sy;
    const z1 = x * sy + z * cy;
    const y1 = y * cx - z1 * sx;
    const z2 = y * sx + z1 * cx + 70;
    const f = (zoom * 30) / Math.max(8, z2);
    return [w / 2 + x1 * f + panX, h / 2 - y1 * f + panY, z2];
  }

  function renderFrame() {
    const canvas = document.getElementById('m3dCanvas');
    if (!canvas) { requestAnimationFrame(renderFrame); return; }
    const w = canvas.clientWidth || 520, h = canvas.clientHeight || 390;
    if (canvas.width !== w || canvas.height !== h) { canvas.width = w; canvas.height = h; }
    const ctx = canvas.getContext('2d');
    ctx.clearRect(0, 0, w, h);

    const t = (performance.now() - t0) / 1000;
    let ryNow = rotY, bobY = 0;
    if (animPlaying && animMode === 'spin' && !dragging) { rotY += 0.008; ryNow = rotY; }
    if (animPlaying && animMode === 'idle') { bobY = Math.sin(t * 2.2) * 0.45; }
    if (animPlaying && animMode.startsWith('anim:')) { bobY = Math.sin(t * 2.5) * 0.3; }

    // Ground grid centered around world (0,0,0) -> bbmodel (8,0,8)
    ctx.strokeStyle = 'rgba(148,163,184,0.14)';
    ctx.lineWidth = 1;
    ctx.beginPath();
    for (let g = -16; g <= 16; g += 4) {
      const a = project(g, -12, -16, w, h, ryNow, rotX);
      const b = project(g, -12, 16, w, h, ryNow, rotX);
      ctx.moveTo(a[0], a[1]); ctx.lineTo(b[0], b[1]);
      const c = project(-16, -12, g, w, h, ryNow, rotX);
      const d = project(16, -12, g, w, h, ryNow, rotX);
      ctx.moveTo(c[0], c[1]); ctx.lineTo(d[0], d[1]);
    }
    ctx.stroke();

    // Axis gizmo
    const o0 = project(0, -12, 0, w, h, ryNow, rotX);
    [['#F87171', 10, 0, 0], ['#34D399', 0, 10, 0], ['#60A5FA', 0, 0, 10]].forEach(([col, ax, ay, az]) => {
      const p1 = project(ax, -12 + ay, az, w, h, ryNow, rotX);
      ctx.strokeStyle = col; ctx.lineWidth = 2;
      ctx.beginPath(); ctx.moveTo(o0[0], o0[1]); ctx.lineTo(p1[0], p1[1]); ctx.stroke();
    });

    // Build sorted faces for solid shading
    renderedQuads = [];
    if (model && Array.isArray(model.elements)) {
      const light = [0.45, 0.78, 0.42];
      const elems = model.elements;
      // Compute rough center Y to center tall bosses smoothly
      const offsetY = 12;
      for (let i = 0; i < elems.length; i++) {
        const el = elems[i];
        if (el.visible === false) continue;
        const [x0, y0, z0] = el.from, [x1, y1, z1] = el.to;
        const org = el.origin || [8, 0, 8];
        let erot = el.rotation || [0, 0, 0];
        if (animPlaying && animMode === 'walk' && /leg|arm/i.test(el.name || '')) {
          const swing = Math.sin(t * 5) * 22 * (/_l|left/i.test(el.name || '') ? 1 : -1);
          erot = [erot[0] + swing, erot[1], erot[2]];
        } else if (animPlaying && animMode === 'attack' && /arm_r|blade|weapon|sword|staff/i.test(el.name || '')) {
          erot = [erot[0] - Math.abs(Math.sin(t * 6)) * 55, erot[1], erot[2]];
        }
        const rawCorners = [
          [x0,y0,z0],[x1,y0,z0],[x1,y1,z0],[x0,y1,z0],
          [x0,y0,z1],[x1,y0,z1],[x1,y1,z1],[x0,y1,z1],
        ].map(p => rotateVec(p, org, erot)).map(p => [p[0] - 8, p[1] - offsetY + bobY, p[2] - 8]);
        const pts = rawCorners.map(p => project(p[0], p[1], p[2], w, h, ryNow, rotX));
        const rgb = hexToRgb(elemColor(el, i));
        const isSel = i === selectedIdx;

        if (wireOnly) {
          ctx.strokeStyle = isSel ? '#FDE047' : elemColor(el, i);
          ctx.lineWidth = isSel ? 2.2 : 1.1;
          ctx.beginPath();
          EDGES.forEach(([a, b]) => { ctx.moveTo(pts[a][0], pts[a][1]); ctx.lineTo(pts[b][0], pts[b][1]); });
          ctx.stroke();
        } else {
          for (const f of FACES) {
            const fpts = f.idx.map(k => pts[k]);
            const depth = (fpts[0][2] + fpts[1][2] + fpts[2][2] + fpts[3][2]) / 4;
            const rn = rotateNormal(f.n, erot);
            const shade = 0.42 + 0.58 * Math.max(0, (rn[0]*light[0] + rn[1]*light[1] + rn[2]*light[2]));
            renderedQuads.push({ depth, fpts, rgb, shade, isSel, elemIdx: i });
          }
        }
      }
      if (!wireOnly) {
        renderedQuads.sort((a, b) => b.depth - a.depth);
        for (const q of renderedQuads) {
          const r = Math.min(255, Math.round(q.rgb[0] * q.shade));
          const g = Math.min(255, Math.round(q.rgb[1] * q.shade));
          const bl = Math.min(255, Math.round(q.rgb[2] * q.shade));
          ctx.fillStyle = q.isSel ? `rgba(253,224,71,0.88)` : `rgba(${r},${g},${bl},0.92)`;
          ctx.strokeStyle = q.isSel ? '#FFFFFF' : 'rgba(15,23,42,0.55)';
          ctx.lineWidth = q.isSel ? 1.8 : 0.7;
          ctx.beginPath();
          ctx.moveTo(q.fpts[0][0], q.fpts[0][1]);
          ctx.lineTo(q.fpts[1][0], q.fpts[1][1]);
          ctx.lineTo(q.fpts[2][0], q.fpts[2][1]);
          ctx.lineTo(q.fpts[3][0], q.fpts[3][1]);
          ctx.closePath();
          ctx.fill();
          ctx.stroke();
        }
      }
    }
    requestAnimationFrame(renderFrame);
  }

  function pointInQuad(px, py, pts) {
    let inside = false;
    for (let i = 0, j = pts.length - 1; i < pts.length; j = i++) {
      const xi = pts[i][0], yi = pts[i][1], xj = pts[j][0], yj = pts[j][1];
      if (((yi > py) !== (yj > py)) && (px < (xj - xi) * (py - yi) / ((yj - yi) || 1e-6) + xi)) inside = !inside;
    }
    return inside;
  }

  function renderOutliner() {
    const box = document.getElementById('m3dOutliner');
    if (!box || !model) return;
    box.innerHTML = model.elements.map((el, i) => `
      <div class="player-row" style="cursor:pointer;${i===selectedIdx?'border-color:var(--gold);background:var(--gold-soft)':''}" onclick="m3dSelect(${i})">
        <div class="p-info">
          <span class="dot" style="background:${elemColor(el,i)}"></span>
          <span class="p-name">${esc(el.name || ('cube_' + i))}</span>
        </div>
        <button class="btn" style="padding:1px 6px;font-size:10.5px" onclick="event.stopPropagation();m3dToggleVis(${i})">${el.visible===false?'Ẩn':'Hiện'}</button>
      </div>`).join('') || '<div class="kpi-sub">Chưa có khối nào.</div>';
    document.getElementById('m3dCount').textContent = `${model.elements.length} khối`;
  }

  function renderInspector() {
    const el = model?.elements?.[selectedIdx];
    const box = document.getElementById('m3dInspector');
    if (!box) return;
    if (!el) {
      box.innerHTML = '<div class="kpi-sub">Bấm vào 1 khối trong mô hình 3D hoặc danh sách Outliner để chỉnh sửa tọa độ, kích thước, xoay và màu sắc.</div>';
      return;
    }
    const numRow = (lbl, field, arr) => `
      <div style="margin-top:6px">
        <div style="font-size:10.5px;font-weight:700;color:var(--text-muted);margin-bottom:2px">${lbl}</div>
        <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:4px">
          ${['X','Y','Z'].map((ax,k)=>`<input type="number" step="0.5" value="${arr[k]??0}" title="${lbl} ${ax}" oninput="m3dSetVec('${field}',${k},this.value)" style="padding:4px 6px;font-size:11.5px">`).join('')}
        </div>
      </div>`;
    box.innerHTML = `
      <label>Tên khối</label>
      <input type="text" value="${(el.name||'').replace(/"/g,'&quot;')}" oninput="m3dSetProp('name',this.value)">
      <div style="display:flex;gap:8px;align-items:center;margin-top:6px">
        <span style="font-size:11px;font-weight:700;color:var(--text-muted)">Màu khối</span>
        <input type="color" value="${elemColor(el,selectedIdx)}" oninput="m3dSetProp('hex',this.value)" style="width:36px;height:26px;padding:1px;border:1px solid var(--border);border-radius:6px;cursor:pointer">
      </div>
      ${numRow('Từ (From X / Y / Z)', 'from', el.from)}
      ${numRow('Đến (To X / Y / Z)', 'to', el.to)}
      ${numRow('Tâm xoay (Origin / Pivot)', 'origin', el.origin || [8,0,8])}
      ${numRow('Góc xoay (Rotation°)', 'rotation', el.rotation || [0,0,0])}
      <div class="btn-row" style="margin-top:9px">
        <button class="btn" style="padding:4px 8px;font-size:11px" onclick="m3dDuplicate()">Nhân bản</button>
        <button class="btn danger" style="padding:4px 8px;font-size:11px" onclick="m3dDelete()">Xóa khối</button>
      </div>`;
  }

  function renderTextures() {
    const box = document.getElementById('m3dTextures');
    if (!box || !model) return;
    const txs = (model.textures || []).filter(t => t.has_preview);
    box.innerHTML = txs.length ? txs.map(t =>
      `<div style="text-align:center"><img src="${t.source}" style="width:52px;height:52px;image-rendering:pixelated;border:1px solid var(--border);border-radius:6px;background:#0f172a"><div style="font-size:10px;color:var(--text-muted)">${t.name}</div></div>`
    ).join('') : '<div class="kpi-sub">Model chưa nhúng ảnh texture PNG.</div>';
  }

  window.m3dSetModel = function (m, audit, selectIdx) {
    if (!m || typeof m !== 'object') return;
    m.elements = Array.isArray(m.elements) ? m.elements : [];
    m.bones = Array.isArray(m.bones) ? m.bones : [];
    m.animations = Array.isArray(m.animations) ? m.animations : [];
    m.textures = Array.isArray(m.textures) ? m.textures : [];
    model = m;
    undoStack = []; redoStack = [];
    selectedIdx = (typeof selectIdx === 'number' && selectIdx >= 0 && selectIdx < m.elements.length) ? selectIdx : (m.elements.length ? 0 : -1);
    const sel = document.getElementById('m3dAnim');
    if (sel) {
      const opts = ['<option value="idle">Idle (nhịp thở)</option>', '<option value="walk">Walk (đi bộ)</option>', '<option value="attack">Attack (tấn công)</option>', '<option value="spin">Xoay tự động</option>'];
      (m.animations || []).forEach((a, i) => opts.push(`<option value="anim:${esc(a.name || ('anim_' + i))}">▶ ${esc(a.name || ('anim_' + i))} (${a.length || 1}s · ${a.bones_count || 0} bones)</option>`));
      sel.innerHTML = opts.join('');
    }
    const aud = document.getElementById('m3dAudit');
    if (aud) {
      if (audit) {
        aud.innerHTML = [
          `<span class="badge info">Format ${esc(m.format_version || '4.10')}</span>`,
          `<span class="badge ok">${m.bones.length} bones</span>`,
          `<span class="badge ok">${m.animations.length} animations</span>`,
          ...(audit.issues || []).map(x => `<div style="color:var(--warn);font-size:11.5px;margin-top:4px">• ${esc(x)}</div>`),
          ...(audit.tips || []).map(x => `<div style="color:var(--text-muted);font-size:11.5px;margin-top:2px">→ ${esc(x)}</div>`),
        ].join(' ');
      } else {
        aud.innerHTML = `<span class="badge info">Format ${esc(m.format_version || '4.10')}</span> <span class="badge ok">${m.elements.length} khối</span> <span class="badge ok">${m.bones.length} bones</span> <span class="badge ok">${m.animations.length} animations</span>`;
      }
    }
    const nameInput = document.getElementById('m3dModelName');
    if (nameInput) nameInput.value = m.name || '';
    renderOutliner(); renderInspector(); renderTextures();
  };

  window.m3dGenerateFromSpec = function () {
    if (!model) {
      model = { name: 'custom_model', path: '', format_version: '4.10', elements: [], bones: ['root','body'], animations: [], textures: [] };
    }
    pushUndo();
    const hScale = Number(document.getElementById('mbHeight')?.value || 1.0);
    const wScale = Number(document.getElementById('mbWidth')?.value || 1.0);
    const cMain = document.getElementById('mbColorMain')?.value || '#E9C46A';
    const cSub = document.getElementById('mbColorSub')?.value || '#8ECAE6';
    const cDark = document.getElementById('mbColorDark')?.value || '#334155';
    const kind = document.getElementById('mbKind')?.value || 'hero';
    const withHalo = document.getElementById('mbOptHalo')?.checked;
    const withWings = document.getElementById('mbOptWings')?.checked;
    const withWeapon = document.getElementById('mbOptWeapon')?.checked;
    const H = 12 * hScale, W = 4 * wScale;
    const mk = (name, x0, y0, z0, x1, y1, z1, hex) => ({
      uuid: crypto.randomUUID ? crypto.randomUUID() : 'el_' + Math.random(), name, from: [x0,y0,z0], to: [x1,y1,z1],
      origin: [(x0+x1)/2, y0, (z0+z1)/2], rotation: [0,0,0], hex, visible: true
    });
    if (kind === 'weapon') {
      model.elements = [
        mk('grip', 8-0.7*W, 0, 8-0.7*W, 8+0.7*W, 9*H, 8+0.7*W, cDark),
        mk('guard', 8-2.2*W, 9*H, 8-0.9*W, 8+2.2*W, 10.2*H, 8+0.9*W, cMain),
        mk('blade', 8-0.9*W, 10.2*H, 8-0.5*W, 8+0.9*W, 24*H, 8+0.5*W, cSub),
        mk('tip', 8-0.4*W, 24*H, 8-0.3*W, 8+0.4*W, 27*H, 8+0.3*W, cMain),
      ];
    } else {
      const els = [
        mk('leg_l', 8-3.6*W, 0, 6.2, 8-0.2*W, H, 9.8, cDark),
        mk('leg_r', 8+0.2*W, 0, 6.2, 8+3.6*W, H, 9.8, cDark),
        mk('belt', 8-3.8*W, H-1.2, 5.6, 8+3.8*W, H+0.4, 10.4, cMain),
        mk('torso', 8-3.8*W, H, 5.8, 8+3.8*W, H*2, 10.2, cSub),
        mk('chest_plate', 8-4.1*W, H*1.25, 5.3, 8+4.1*W, H*1.92, 10.7, cMain),
        mk('shoulder_l', 8-4.4*W, H*1.75, 5.7, 8-2.6*W, H*2.1, 10.3, cMain),
        mk('shoulder_r', 8+2.6*W, H*1.75, 5.7, 8+4.4*W, H*2.1, 10.3, cMain),
        mk('arm_l', 8-7.0*W, H*0.85, 6.2, 8-3.9*W, H*1.95, 9.8, cSub),
        mk('arm_r', 8+3.9*W, H*0.85, 6.2, 8+7.0*W, H*1.95, 9.8, cSub),
        mk('head', 8-2.2*W, H*2, 5.8, 8+2.2*W, H*2 + 4.6*W, 10.2, '#F6D5B8'),
        mk('eye_l', 8-1.5*W, H*2 + 2.2*W, 5.65, 8-0.6*W, H*2 + 2.8*W, 5.8, '#0F172A'),
        mk('eye_r', 8+0.6*W, H*2 + 2.2*W, 5.65, 8+1.5*W, H*2 + 2.8*W, 5.8, '#0F172A'),
        mk('hair_crown', 8-2.5*W, H*2 + 4.2*W, 5.5, 8+2.5*W, H*2 + 5.3*W, 10.5, cMain),
        mk('cape', 8-3.2*W, 1.2, 10.2, 8+3.2*W, H*1.98, 11.2, cMain),
      ];
      if (withHalo) els.push(mk('halo', 8-4.5*W, H*2.4, 12.8, 8+4.5*W, H*2 + 9*W, 13.8, cSub));
      if (withWings) {
        els.push(mk('wing_l', 8-10*W, H*1.1, 10.8, 8-3.5*W, H*1.95, 11.6, cMain));
        els.push(mk('wing_r', 8+3.5*W, H*1.1, 10.8, 8+10*W, H*1.95, 11.6, cMain));
      }
      if (withWeapon) els.push(mk('staff_ruyi', 8+6.8*W, -2, 6.8, 8+7.8*W, H*2 + 12*W, 8.2, cMain));
      model.elements = els;
    }
    selectedIdx = 0;
    renderOutliner(); renderInspector();
    if (window.toast) toast('Đã dựng model với ' + model.elements.length + ' khối! Kéo chuột xoay & chọn khối để tinh chỉnh.');
  };

  window.m3dSelect = i => { selectedIdx = i; renderOutliner(); renderInspector(); };
  window.m3dToggleVis = i => { if (!model?.elements[i]) return; model.elements[i].visible = model.elements[i].visible === false; renderOutliner(); };
  window.m3dSetProp = (k, v) => { if (!model?.elements[selectedIdx]) return; model.elements[selectedIdx][k] = v; renderOutliner(); };
  window.m3dSetVec = (field, k, v) => {
    const el = model?.elements[selectedIdx]; if (!el) return;
    if (!el[field]) el[field] = [0, 0, 0];
    el[field][k] = Number(v) || 0;
  };
  window.m3dAddCube = (preset) => {
    if (!model) return;
    pushUndo();
    const map = {
      cube: { name: 'new_cube', from: [4, 12, 4], to: [12, 20, 12], origin: [8, 16, 8], hex: '#8ECAE6' },
      crown: { name: 'crown', from: [3, 31.5, 3], to: [13, 35, 13], origin: [8, 32, 8], hex: '#E9C46A' },
      halo: { name: 'halo', from: [1, 26, 13], to: [15, 40, 14], origin: [8, 33, 13.5], hex: '#F4A261' },
      wing_l: { name: 'wing_l', from: [-10, 16, 11], to: [3, 30, 12.2], origin: [3, 22, 11.6], rotation: [0, 18, -12], hex: '#E9C46A' },
      wing_r: { name: 'wing_r', from: [13, 16, 11], to: [26, 30, 12.2], origin: [13, 22, 11.6], rotation: [0, -18, 12], hex: '#E9C46A' },
      weapon: { name: 'staff_ruyi', from: [16, 0, 7], to: [17.5, 36, 8.5], origin: [16.75, 18, 7.75], hex: '#F4A261' },
      cape: { name: 'cape', from: [3.5, 4, 10.6], to: [12.5, 24, 11.8], origin: [8, 24, 11], rotation: [12, 0, 0], hex: '#B91C1C' },
    };
    const p = map[preset || 'cube'];
    model.elements.push({ uuid: crypto.randomUUID ? crypto.randomUUID() : 'el_' + Date.now(), visible: true, rotation: [0,0,0], ...p });
    selectedIdx = model.elements.length - 1;
    renderOutliner(); renderInspector();
  };
  window.m3dDuplicate = () => {
    const el = model?.elements[selectedIdx]; if (!el) return;
    pushUndo();
    const copy = JSON.parse(JSON.stringify(el));
    copy.uuid = crypto.randomUUID ? crypto.randomUUID() : 'el_' + Date.now();
    copy.name = (copy.name || 'cube') + '_copy';
    copy.from[0] += 2; copy.to[0] += 2;
    model.elements.push(copy);
    selectedIdx = model.elements.length - 1;
    renderOutliner(); renderInspector();
  };
  window.m3dDelete = () => {
    if (selectedIdx < 0 || !model?.elements[selectedIdx]) return;
    pushUndo();
    model.elements.splice(selectedIdx, 1);
    selectedIdx = Math.min(selectedIdx, model.elements.length - 1);
    renderOutliner(); renderInspector();
  };
  window.m3dUndo = () => { if (!undoStack.length || !model) return; redoStack.push(snapshot()); model.elements = JSON.parse(undoStack.pop()); selectedIdx = Math.min(selectedIdx, model.elements.length - 1); renderOutliner(); renderInspector(); };
  window.m3dRedo = () => { if (!redoStack.length || !model) return; undoStack.push(snapshot()); model.elements = JSON.parse(redoStack.pop()); selectedIdx = Math.min(selectedIdx, model.elements.length - 1); renderOutliner(); renderInspector(); };
  window.m3dCamera = preset => {
    const cams = { iso: [0.65, -0.32, 9.5, 0, 20], front: [0, 0, 9.5, 0, 20], back: [Math.PI, 0, 9.5, 0, 20], left: [Math.PI/2, 0, 9.5, 0, 20], right: [-Math.PI/2, 0, 9.5, 0, 20], top: [0, -Math.PI/2+0.05, 9.5, 0, 0] };
    if (cams[preset]) [rotY, rotX, zoom, panX, panY] = cams[preset];
  };
  window.m3dToggleWire = btn => { wireOnly = !wireOnly; if (btn) btn.classList.toggle('accent', wireOnly); };
  window.m3dToggleAnim = btn => { animPlaying = !animPlaying; if (btn) btn.textContent = animPlaying ? 'Tạm dừng' : 'Phát'; };
  window.m3dSetAnimMode = m => { animMode = m; };
  window.m3dSave = async () => {
    if (!model) { if (window.toast) toast('Chưa có model để lưu'); return; }
    const doc = buildDoc();
    const pathNow = model.path || '';
    const r = await fetch('/api/models/save', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ path: pathNow, doc, elements: model.elements }) });
    const d = await r.json();
    if (d.ok) {
      if (d.path) model.path = d.path;
      if (d.model) { const sel = selectedIdx; model = Object.assign(d.model, { doc: d.model.doc || doc }); selectedIdx = Math.min(sel, model.elements.length - 1); renderOutliner(); renderInspector(); renderTextures(); }
      if (window.toast) toast(`Đã lưu ${d.name || ''} (${d.elements_count} khối)` + (d.backup ? ` · backup ${d.backup}` : ''));
      if (window.loadModelList) window.loadModelList(d.rel, true);
    } else {
      if (window.toast) toast('Lỗi: ' + (d.detail || 'Không lưu được'));
    }
  };
  window.m3dExport = () => {
    if (!model) return;
    const doc = buildDoc();
    const a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob([JSON.stringify(doc, null, 2)], { type: 'application/json' }));
    a.download = (model.name || 'model') + '.bbmodel';
    a.click();
  };

  document.addEventListener('DOMContentLoaded', () => {
    const c = document.getElementById('m3dCanvas');
    if (c) {
      c.addEventListener('contextmenu', e => e.preventDefault());
      c.addEventListener('mousedown', e => { dragging = true; dragBtn = e.button; lastX = e.clientX; lastY = e.clientY; moved = false; });
      window.addEventListener('mouseup', () => dragging = false);
      window.addEventListener('mousemove', e => {
        if (!dragging) return;
        const dx = e.clientX - lastX, dy = e.clientY - lastY;
        if (Math.abs(dx) + Math.abs(dy) > 3) moved = true;
        if (e.shiftKey || dragBtn === 2) { panX += dx; panY += dy; }
        else { rotY += dx * 0.01; rotX = Math.max(-1.5, Math.min(1.5, rotX + dy * 0.01)); }
        lastX = e.clientX; lastY = e.clientY;
      });
      c.addEventListener('click', e => {
        if (moved || wireOnly) return;
        const rect = c.getBoundingClientRect();
        const px = e.clientX - rect.left, py = e.clientY - rect.top;
        for (let i = renderedQuads.length - 1; i >= 0; i--) {
          if (pointInQuad(px, py, renderedQuads[i].fpts)) {
            window.m3dSelect(renderedQuads[i].elemIdx);
            break;
          }
        }
      });
      c.addEventListener('wheel', e => { e.preventDefault(); zoom = Math.max(3, Math.min(24, zoom - e.deltaY * 0.008)); }, { passive: false });
    }
    requestAnimationFrame(renderFrame);
  });
})();
