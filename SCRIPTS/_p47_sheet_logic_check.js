// Headless DOM-less smoke test of the sheet's core logic (render/export pure parts)
const fs = require('fs');
const html = fs.readFileSync('SCRIPTS/_p47_data_extracted.json', 'utf8');
const data = JSON.parse(html);

let ok = true;
function check(name, cond) { console.log(cond ? 'PASS' : 'FAIL', '-', name); if (!cond) ok = false; }

check('10 sections', data.sections.length === 10);
const items = data.sections.flatMap(s => s.items);
check('129 items', items.length === 129);
check('every item has >=1 cmd', items.every(it => (it.cmds || []).length >= 1));
check('total cmds >= 200', items.reduce((a, it) => a + it.cmds.length, 0) >= 200);
// no pass/fail UI strings in page (check full html file, not just DATA json)
const fullHtml = fs.readFileSync('P47_PHIEU_CHAM_DIEM_LOI.html', 'utf8');
check('no "Đạt"/"Chưa đạt" buttons', !/st-btn|active-pass|active-fail/.test(fullHtml));
// err input label present
check('err label present', fullHtml.includes('LỖI GẶP PHẢI'));
// export uses cmds + err
check('export includes cmds', fullHtml.includes('Lệnh test:'));
check('LS key', fullHtml.includes('tntd_p47_errorsheet_v1'));
// all 43 P47 notes preserved
const noted = items.filter(it => (it.detail || it.note || '').includes('P47 GHI CHÚ MỚI'));
console.log('items with P47 note:', noted.length, '(expect 43)');
check('43 P47 notes kept', noted.length === 43);
// sample a few items' cmds
for (const id of ['M0-05', 'M3-01', 'M6-01', 'M7-12']) {
  const it = items.find(x => x.id === id);
  console.log(' ', id, '->', it.cmds.length, 'cmds:', it.cmds[0].slice(0, 60));
}
process.exit(ok ? 0 : 1);
