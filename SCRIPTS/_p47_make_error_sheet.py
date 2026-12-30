# -*- coding: utf-8 -*-
"""Build P47 exam sheet HTML: NO pass/fail buttons — error text field per item.
Data model: localStorage key tntd_p47_errorsheet_v1.
Structure per item: {err: string} only."""
import io, json, re, sys, html as htmlmod
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')

SRC = 'P47_CHECKLIST_PLAYTEST.html'
DST = 'P47_PHIEU_CHAM_DIEM_LOI.html'

html = io.open(SRC, encoding='utf-8').read()
i = html.index('const DATA = ')
e = html.index(';\n', i)
data = json.loads(html[i+12:e])

cmd_map = json.load(io.open('SCRIPTS/_p47_cmd_map.json', encoding='utf-8'))

# attach cmds into items
for s in data['sections']:
    for it in s['items']:
        it['cmds'] = cmd_map.get(it['id'], [])

data_js = json.dumps(data, ensure_ascii=False)

page = u'''<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>Phiếu Ghi Lỗi Playtest — Thiếu Niên Tây Du P47</title>
<style>
:root {
  --bg:#0b1220; --card:#131e36; --content:#0f182c; --border:#263552;
  --text:#e6eefc; --muted:#93a4c3; --gold:#f6c453; --sky:#38bdf8;
  --red:#fb7185; --jade:#34d399; --amber:#fbbf24; --radius:12px;
}
*{box-sizing:border-box}
html,body{margin:0;padding:0;background:var(--bg);color:var(--text);font-family:"Segoe UI",Roboto,Arial,sans-serif;font-size:14px;line-height:1.55}
body{padding-bottom:80px}
.wrap{max-width:1240px;margin:0 auto;padding:16px}
.topbar{position:sticky;top:0;z-index:40;background:rgba(11,18,32,.95);border-bottom:1px solid var(--border);backdrop-filter:blur(8px)}
.topbar-inner{max-width:1240px;margin:0 auto;padding:12px 16px;display:flex;flex-wrap:wrap;gap:10px;align-items:center;justify-content:space-between}
.brand h1{margin:0;font-size:18px;color:var(--gold)}
.brand p{margin:2px 0 0;font-size:12px;color:var(--muted)}
.btn{border:1px solid var(--border);background:var(--content);color:var(--text);padding:7px 12px;border-radius:9px;font-size:12px;font-weight:600;cursor:pointer}
.btn:hover{border-color:var(--sky)}
.btn-primary{background:var(--sky);color:#061525;border-color:transparent}
.stat-row{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:12px;margin-top:14px}
.stat{background:var(--card);border:1px solid var(--border);border-radius:var(--radius);padding:14px}
.stat b{font-size:22px;display:block;margin-top:2px;font-variant-numeric:tabular-nums}
.stat span{font-size:12px;color:var(--muted)}
.toolbar{display:flex;flex-wrap:wrap;gap:8px;margin-top:14px;align-items:center}
.toolbar input,.toolbar select{background:var(--content);color:var(--text);border:1px solid var(--border);border-radius:8px;padding:7px 10px;font-size:12px}
.sec-card{background:var(--card);border:1px solid var(--border);border-radius:var(--radius);margin-top:16px;overflow:hidden}
.sec-head{padding:13px 16px;border-bottom:1px solid var(--border);display:flex;justify-content:space-between;flex-wrap:wrap;gap:8px;align-items:center;background:linear-gradient(180deg,rgba(56,189,248,.07),transparent)}
.sec-head h2{margin:0;font-size:15px;color:var(--gold)}
.sec-head .cnt{font-size:12px;color:var(--muted)}
.item{border:1px solid var(--border);border-radius:10px;background:var(--content);padding:12px 14px;margin-top:10px}
.item.has-err{border-color:rgba(251,113,133,.7);background:rgba(251,113,133,.05)}
.item-top{display:flex;flex-wrap:wrap;gap:8px;align-items:baseline}
.item-id{font-family:Consolas,monospace;font-size:11px;font-weight:700;color:var(--sky);background:rgba(56,189,248,.1);padding:1px 6px;border-radius:6px;border:1px solid rgba(56,189,248,.35)}
.item-text{font-weight:600;color:#f1f5ff;flex:1;min-width:200px}
.cmd-list{margin:8px 0 0;padding:0;list-style:none}
.cmd-list li{margin:3px 0;display:flex;gap:6px;align-items:flex-start}
.cmd-chip{font-family:Consolas,monospace;font-size:11.5px;padding:2px 8px;border-radius:6px;background:#1a2742;border:1px solid var(--border);color:#cfe3ff;cursor:pointer;white-space:pre-wrap;word-break:break-word}
.cmd-chip:hover{border-color:var(--sky)}
.cmd-chip.manual{background:#241a2e;border-color:#5b3a6e;color:#e9d5ff}
.err-label{display:block;font-size:11.5px;color:var(--amber);font-weight:700;margin-top:10px}
.err-input{width:100%;min-height:56px;resize:vertical;background:#0c1528;color:var(--text);border:1px solid var(--border);border-radius:8px;padding:7px 9px;font-size:12.5px;font-family:inherit}
.err-input:focus{outline:none;border-color:var(--sky)}
.item.has-err .err-input{border-color:rgba(251,113,133,.5)}
.note{font-size:11.5px;color:var(--muted);margin:6px 0 0;white-space:pre-wrap}
.export-area{width:100%;min-height:220px;background:#0c1528;color:var(--text);border:1px solid var(--border);border-radius:8px;padding:10px;font-family:Consolas,monospace;font-size:11.5px;margin-top:10px}
.footnote{font-size:11.5px;color:var(--muted);margin-top:8px}
.toast{position:fixed;right:16px;bottom:16px;background:var(--card);border:1px solid var(--jade);padding:10px 14px;border-radius:9px;font-size:12px;font-weight:700;display:none}
@media print{.topbar,.toolbar,.btn{display:none!important}body{background:#fff;color:#111}.sec-card,.item{background:#fff;color:#111;border-color:#cbd5e1}.err-input{background:#fff;color:#111;border-color:#cbd5e1}}
</style>
</head>
<body>
<header class="topbar">
  <div class="topbar-inner">
    <div class="brand">
      <h1>Phiếu Ghi Lỗi Playtest — Thiếu Niên Tây Du P47</h1>
      <p>Không có nút Đạt/Chưa đạt — chỉ GHI LỖI vào từng mục. Điểm do bạn tự chấm sau. 129 tiêu chí · lệnh đầy đủ · bấm lệnh để copy.</p>
    </div>
    <div>
      <button class="btn btn-primary" id="btnExport">Xuất danh sách lỗi (.md)</button>
      <button class="btn" id="btnSave">Tải file .json</button>
      <label class="btn" for="importJson" style="margin:0">Nhập .json</label>
      <input id="importJson" type="file" accept=".json" style="display:none" />
      <button class="btn" id="btnClear">Xóa hết lỗi</button>
    </div>
  </div>
</header>
<div class="wrap">
  <div class="stat-row">
    <div class="stat"><span>Tổng tiêu chí</span><b>129</b></div>
    <div class="stat"><span>Mục đã ghi lỗi</span><b id="errCount">0</b></div>
    <div class="stat"><span>Mục chưa ghi</span><b id="cleanCount">129</b></div>
    <div class="stat"><span>Tổng lệnh test</span><b id="cmdCount">0</b></div>
  </div>
  <div class="toolbar">
    <input id="search" type="text" placeholder="Tìm tiêu chí / lệnh / lỗi…" style="flex:1;min-width:220px" />
    <label style="font-size:12px;color:var(--muted)"><input type="checkbox" id="onlyErr" /> Chỉ hiện mục CÓ lỗi</label>
  </div>
  <div id="root"></div>

  <section class="sec-card" style="padding:16px;margin-top:16px">
    <h2 style="margin:0 0 6px;color:var(--gold);font-size:15px">Xuất báo cáo lỗi</h2>
    <p class="footnote">Nút <b>Xuất danh sách lỗi (.md)</b> tạo báo cáo chỉ gồm các mục bạn đã ghi lỗi + toàn bộ lệnh test của mục đó (để tôi biết bạn test bằng lệnh nào). File lưu localStorage <code>tntd_p47_errorsheet_v1</code>.</p>
    <textarea id="exportArea" class="export-area" readonly placeholder="Bấm nút Xuất để tạo báo cáo…"></textarea>
  </section>
</div>
<div id="toast" class="toast"></div>
<script>
const DATA = %%DATA%%;
const LS_KEY = 'tntd_p47_errorsheet_v1';
let errs = {};
try { errs = JSON.parse(localStorage.getItem(LS_KEY) || '{}'); } catch(e) { errs = {}; }

function save(){ localStorage.setItem(LS_KEY, JSON.stringify(errs)); refreshStats(); }
function toast(msg){ const t=document.getElementById('toast'); t.textContent=msg; t.style.display='block'; setTimeout(()=>t.style.display='none',1800); }
function copy(txt){ navigator.clipboard.writeText(txt).then(()=>toast('Đã copy: '+txt.slice(0,40))).catch(()=>{}); }

function esc(s){ return s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }

function render(){
  const root = document.getElementById('root');
  const q = document.getElementById('search').value.toLowerCase();
  const onlyErr = document.getElementById('onlyErr').checked;
  let htmlAll = '';
  let cmdTotal = 0;
  for (const sec of DATA.sections){
    const itemsHtml = [];
    let shown=0, errInSec=0;
    for (const it of sec.items){
      cmdTotal += (it.cmds||[]).length;
      const err = (errs[it.id]||'').trim();
      if (err) errInSec++;
      if (q && !(it.id.toLowerCase().includes(q)||it.text.toLowerCase().includes(q)||err.toLowerCase().includes(q)||(it.cmds||[]).join(' ').toLowerCase().includes(q))) continue;
      if (onlyErr && !err) continue;
      shown++;
      const cmds = (it.cmds||[]).map(c=>{
        const manual = c.startsWith('(');
        return '<li><span class="cmd-chip'+(manual?' manual':'')+'" data-cmd="'+esc(c)+'">'+esc(c)+'</span></li>';
      }).join('');
      itemsHtml.push(
        '<div class="item'+(err?' has-err':'')+'" data-id="'+it.id+'">'+
        '<div class="item-top"><span class="item-id">'+it.id+'</span><span class="item-text">'+esc(it.text)+'</span></div>'+
        (it.note?'<p class="note">📝 '+esc(it.note)+'</p>':'')+
        '<ul class="cmd-list">'+cmds+'</ul>'+
        '<label class="err-label" for="err-'+it.id+'">✍ LỖI GẶP PHẢI (để trống nếu mục này ổn):</label>'+
        '<textarea id="err-'+it.id+'" class="err-input" data-id="'+it.id+'" placeholder="VD: tên NPC không hiện, màu xấu, lệnh không chạy… mô tả cụ thể tại đây">'+esc(errs[it.id]||'')+'</textarea>'+
        '</div>');
    }
    if (shown>0){
      htmlAll += '<section class="sec-card"><div class="sec-head"><h2>Mục '+sec.num+': '+esc(sec.title)+'</h2><span class="cnt">'+shown+' mục · '+errInSec+' có lỗi</span></div><div style="padding:6px 14px 14px">'+itemsHtml.join('')+'</div></section>';
    }
  }
  root.innerHTML = htmlAll || '<p class="footnote">Không có mục nào khớp bộ lọc.</p>';
  document.getElementById('cmdCount').textContent = cmdTotal;
  root.querySelectorAll('.cmd-chip').forEach(ch=>{
    ch.addEventListener('click',()=>copy(ch.dataset.cmd));
  });
  root.querySelectorAll('.err-input').forEach(ta=>{
    ta.addEventListener('input',()=>{ errs[ta.dataset.id]=ta.value; ta.closest('.item').classList.toggle('has-err', !!ta.value.trim()); save(); });
  });
}

function refreshStats(){
  const n = Object.values(errs).filter(v=>v&&v.trim()).length;
  document.getElementById('errCount').textContent = n;
  document.getElementById('cleanCount').textContent = 129-n;
}

function exportMd(){
  let md = '# BÁO CÁO LỖI PLAYTEST P47 — Thiếu Niên Tây Du\\n\\n';
  md += '- Người test: A_PhongVN\\n- Ngày: ' + new Date().toLocaleString('vi-VN') + '\\n';
  md += '- Server: STAGING\\\\P38_SMOKE_TEST · Pack sha256 7835b23b…\\n\\n';
  let n=0;
  for (const sec of DATA.sections){
    const lines=[];
    for (const it of sec.items){
      const err=(errs[it.id]||'').trim();
      if (!err) continue;
      n++;
      lines.push('### '+it.id+' — '+it.text+'\\n');
      if (it.note) lines.push('Ghi chú cũ: '+it.note+'\\n');
      lines.push('Lệnh test:\\n' + (it.cmds||[]).map(c=>'- `'+c+'`').join('\\n') + '\\n');
      lines.push('**LỖI:** '+err+'\\n');
    }
    if (lines.length){ md += '## Mục '+sec.num+': '+sec.title+'\\n\\n'+lines.join('\\n')+'\\n'; }
  }
  if (!n) md += '_Chưa ghi lỗi nào._\\n';
  document.getElementById('exportArea').value = md;
  copy(md); toast('Đã xuất '+n+' lỗi + copy MD');
}

document.getElementById('btnExport').addEventListener('click', exportMd);
document.getElementById('btnSave').addEventListener('click', ()=>{
  const blob = new Blob([JSON.stringify(errs,null,1)], {type:'application/json'});
  const a = document.createElement('a'); a.href=URL.createObjectURL(blob);
  a.download='P47_LOI_PLAYTEST.json'; a.click(); toast('Đã tải JSON');
});
document.getElementById('importJson').addEventListener('change', ev=>{
  const f=ev.target.files[0]; if(!f) return;
  const r=new FileReader();
  r.onload=()=>{ try{ errs=JSON.parse(r.result); save(); render(); toast('Đã nhập'); }catch(e){ toast('File sai định dạng'); } };
  r.readAsText(f);
});
document.getElementById('btnClear').addEventListener('click', ()=>{
  if (confirm('Xóa TOÀN BỘ lỗi đã ghi?')){ errs={}; save(); render(); }
});
document.getElementById('search').addEventListener('input', render);
document.getElementById('onlyErr').addEventListener('change', render);
render(); refreshStats();
</script>
</body>
</html>'''

page = page.replace('%%DATA%%', data_js)
io.open(DST, 'w', encoding='utf-8').write(page)
print('WROTE', DST)
import os
print('size', os.path.getsize(DST))
