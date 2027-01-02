/* TNTD Hub inbound auth client helper.
 * - Stores the inbound API key in localStorage (shared by main UI and GUI Studio iframe).
 * - Sends X-API-Key and X-TOTP-Code on every /api/ request.
 * - Dispatches 'tntd-auth-required' so the UI can prompt for key/2FA.
 */
(function () {
  if (window.__tntdAuthClient) return;
  window.__tntdAuthClient = true;
  var KEY_LS = 'tntd_hub_api_key';
  var TOTP_SS = 'tntd_hub_totp';
  var origFetch = window.fetch ? window.fetch.bind(window) : null;

  function getKey() { try { return localStorage.getItem(KEY_LS) || ''; } catch (e) { return ''; } }
  function setKey(v) { try { if (v) localStorage.setItem(KEY_LS, v); else localStorage.removeItem(KEY_LS); } catch (e) {} }
  function getTotp() { try { return sessionStorage.getItem(TOTP_SS) || ''; } catch (e) { return ''; } }
  function setTotp(v) { try { if (v) sessionStorage.setItem(TOTP_SS, v); else sessionStorage.removeItem(TOTP_SS); } catch (e) {} }
  function clear() { setKey(''); setTotp(''); }
  function buildWsUrl(base, ticket) {
    var q = [];
    if (ticket) {
      q.push('ticket=' + encodeURIComponent(ticket));
    } else {
      var k = getKey(), t = getTotp();
      if (k) q.push('api_key=' + encodeURIComponent(k));
      if (t) q.push('totp=' + encodeURIComponent(t));
    }
    return base + (q.length ? (base.indexOf('?') >= 0 ? '&' : '?') + q.join('&') : '');
  }
  async function wsTicket() {
    try {
      var r = await window.fetch('/api/auth/ws-ticket', { method: 'POST' });
      if (!r.ok) return '';
      var j = await r.json();
      return (j && j.ticket) || '';
    } catch (e) { return ''; }
  }

  window.tntdAuth = { getKey: getKey, setKey: setKey, getTotp: getTotp, setTotp: setTotp, clear: clear, buildWsUrl: buildWsUrl, wsTicket: wsTicket };

  if (!origFetch) return;
  window.fetch = async function (input, init) {
    init = init || {};
    var url = typeof input === 'string' ? input : ((input && input.url) || '');
    var isApi = url.indexOf('/api/') === 0 || url.indexOf('/api/') > 0;
    if (isApi) {
      var headers = new Headers(init.headers || (input && input.headers) || {});
      var k = getKey();
      if (k) headers.set('X-API-Key', k);
      var t = getTotp();
      if (t) headers.set('X-TOTP-Code', t);
      init = Object.assign({}, init, { headers: headers });
    }
    var res = await origFetch(input, init);
    if (isApi && (res.status === 401 || res.status === 403)) {
      var detail = '';
      try { var j = await res.clone().json(); detail = j.detail || ''; } catch (e) {}
      window.dispatchEvent(new CustomEvent('tntd-auth-required', { detail: { status: res.status, message: detail } }));
    }
    return res;
  };
})();
