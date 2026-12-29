/* Switch Universal Group — Direct Internet Plan Checkout Modal & Helpers
 * Shared across illuminated-connect.html & aether-net.html.
 * Strictly zero innerHTML (uses DOM createElement + textContent only).
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
(function () {
  'use strict';

  const CURRENCIES = {
    ZAR: { code: 'ZAR', symbol: 'R', rate: 1.0, label: 'Base ZAR' },
    USD: { code: 'USD', symbol: '$', rate: 0.058, label: 'EST' },
    GBP: { code: 'GBP', symbol: '£', rate: 0.046, label: 'EST' },
    EUR: { code: 'EUR', symbol: '€', rate: 0.054, label: 'EST' },
    AED: { code: 'AED', symbol: 'AED ', rate: 0.213, label: 'EST' },
    AUD: { code: 'AUD', symbol: 'A$', rate: 0.089, label: 'EST' },
    NGN: { code: 'NGN', symbol: '₦', rate: 90.0, label: 'EST' },
    INR: { code: 'INR', symbol: '₹', rate: 4.9, label: 'EST' },
    BRL: { code: 'BRL', symbol: 'R$', rate: 0.31, label: 'EST' },
  };

  const COUNTRIES = [
    ['ZA', 'South Africa (POPIA • PayFast / Paystack / Ozow)'],
    ['GB', 'United Kingdom (UK GDPR • Stripe / Faster Payments)'],
    ['EU', 'European Union (GDPR / AI Act • SEPA Instant)'],
    ['US', 'United States (CCPA / TCPA • Stripe / ACH)'],
    ['AE', 'United Arab Emirates (PDPL • Stripe / Telr)'],
    ['NG', 'Nigeria (NDPA • Paystack NGN)'],
    ['IN', 'India (DPDP • Razorpay / Stripe INR)'],
    ['AU', 'Australia (Privacy Act • Stripe / PayID)'],
    ['BR', 'Brazil (LGPD • Stripe / Pix)'],
    ['GLOBAL', 'Other Country (Strictest Global Opt-In)'],
  ];

  const ANNUAL_DISCOUNT_PCT = 10;

  function el(tag, attrs, text) {
    const node = document.createElement(tag);
    if (attrs) {
      Object.keys(attrs).forEach((k) => {
        if (k === 'style' && typeof attrs[k] === 'object') {
          Object.assign(node.style, attrs[k]);
        } else if (k === 'className') {
          node.className = attrs[k];
        } else if (k.startsWith('on') && typeof attrs[k] === 'function') {
          node.addEventListener(k.slice(2).toLowerCase(), attrs[k]);
        } else if (attrs[k] !== null && attrs[k] !== undefined) {
          node.setAttribute(k, String(attrs[k]));
        }
      });
    }
    if (text !== undefined && text !== null) node.textContent = String(text);
    return node;
  }

  function formatZar(amount) {
    return 'R' + Math.round(Number(amount || 0)).toLocaleString('en-ZA');
  }

  function formatCurrency(amountZar, code) {
    const cur = CURRENCIES[code] || CURRENCIES.ZAR;
    if (cur.code === 'ZAR') return formatZar(amountZar);
    const val = Number(amountZar || 0) * cur.rate;
    const str = val < 25 ? val.toFixed(2) : Math.round(val).toLocaleString('en-US');
    return cur.symbol + str + ' EST';
  }

  function injectStyles() {
    if (document.getElementById('su-checkout-styles')) return;
    const css = [
      '.su-modal-backdrop{position:fixed;inset:0;z-index:9999;background:rgba(3,7,18,0.82);backdrop-filter:blur(8px);display:flex;align-items:center;justify-content:center;padding:16px;overflow-y:auto;}',
      '.su-modal{width:100%;max-width:620px;max-height:92vh;overflow-y:auto;background:#0a1428;border:1px solid rgba(0,240,255,0.45);border-radius:16px;padding:20px;color:#eef4ff;box-shadow:0 24px 60px rgba(0,0,0,0.65);}',
      '.su-modal h2{margin:0 0 4px;font-size:19px;color:#ffffff;}',
      '.su-modal-head{display:flex;justify-content:space-between;align-items:flex-start;gap:12px;margin-bottom:14px;padding-bottom:12px;border-bottom:1px solid rgba(255,255,255,0.12);}',
      '.su-close-btn{min-width:48px;min-height:48px;border-radius:10px;border:1px solid rgba(255,255,255,0.22);background:rgba(255,255,255,0.06);color:#eef4ff;font-size:18px;font-weight:800;cursor:pointer;}',
      '.su-form-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:10px;margin-bottom:12px;}',
      '.su-field{display:flex;flex-direction:column;gap:4px;}',
      '.su-field label{font-size:11px;font-weight:700;color:#9eb3d6;text-transform:uppercase;letter-spacing:0.4px;}',
      '.su-field input,.su-field select{min-height:44px;padding:8px 11px;border-radius:10px;border:1px solid rgba(0,240,255,0.28);background:#050b18;color:#eef4ff;font-size:13px;}',
      '.su-toggle-row{display:flex;gap:8px;flex-wrap:wrap;margin-bottom:12px;}',
      '.su-toggle-btn{min-height:44px;padding:8px 14px;border-radius:10px;border:1px solid rgba(0,240,255,0.35);background:rgba(0,240,255,0.07);color:#00f0ff;font-size:12px;font-weight:800;cursor:pointer;flex:1 1 140px;}',
      '.su-toggle-btn.active{background:#ffb703;border-color:#ffb703;color:#050a18;}',
      '.su-summary-box{background:rgba(0,240,255,0.06);border:1px solid rgba(255,183,3,0.45);border-radius:12px;padding:12px 14px;margin:12px 0;font-size:12px;}',
      '.su-sum-row{display:flex;justify-content:space-between;padding:3px 0;gap:10px;}',
      '.su-sum-total{border-top:1px solid rgba(255,255,255,0.14);margin-top:6px;padding-top:8px;font-size:15px;font-weight:900;color:#ffb703;}',
      '.su-consent{display:flex;align-items:flex-start;gap:10px;font-size:11px;line-height:1.45;color:#cbd7ee;margin:10px 0 14px;cursor:pointer;}',
      '.su-consent input{min-width:20px;min-height:20px;margin-top:2px;}',
      '.su-err{background:rgba(255,77,109,0.16);border:1px solid #ff4d6d;color:#ffb3c1;border-radius:10px;padding:10px;font-size:12px;margin-bottom:10px;}',
      '.su-receipt{background:rgba(16,185,129,0.1);border:1px solid rgba(16,185,129,0.55);border-radius:12px;padding:14px;margin-top:8px;}',
      '.su-receipt-code{font-family:monospace;font-size:16px;font-weight:900;color:#00f0ff;letter-spacing:0.6px;}',
      '.su-modal-actions{display:flex;flex-wrap:wrap;gap:8px;margin-top:12px;}',
      '.su-modal-actions a,.su-modal-actions button{min-height:48px;}',
    ].join('\n');
    const style = document.createElement('style');
    style.id = 'su-checkout-styles';
    style.textContent = css;
    document.head.appendChild(style);
  }

  function makeLocalReceipt(payload, plan) {
    const isFree = Number(plan.monthlyZar) === 0 && Number(plan.upfrontDepositZar) === 0;
    const months = payload.billingCycle === 'ANNUAL' ? 12 : 1;
    const discountPct = payload.billingCycle === 'ANNUAL' ? ANNUAL_DISCOUNT_PCT : 0;
    const recurring = Math.round(Number(plan.monthlyZar) * months * payload.quantity * (1 - discountPct / 100));
    const deposit = Math.round(Number(plan.upfrontDepositZar) * payload.quantity);
    const total = recurring + deposit;
    const prefix = plan.brand === 'ILLUMINATED_CONNECT' ? 'SUC-IC' : 'SUC-AE';
    const ref = prefix + '-OFF-' + Math.random().toString(16).slice(2, 8).toUpperCase();
    const waText = [
      'Hello Switch Universal Group,',
      'Direct Plan Order: ' + ref,
      'Plan: ' + plan.name + ' (' + plan.sku + ')',
      'Buyer: ' + payload.buyerType + (payload.companyName ? ' — ' + payload.companyName : ''),
      'Sites/Qty: ' + payload.quantity + ' | Cycle: ' + payload.billingCycle,
      'City: ' + payload.city + ' (' + payload.countryCode + ')',
      'Amount Due Now: ' + formatZar(total) + ' (' + formatCurrency(total, payload.currency) + ')',
      'Status: ' + (isFree ? 'PENDING_ACTIVATION' : 'ESCROW_HOLD (HTTP 402)'),
    ].join('\n');
    return {
      orderRef: ref,
      status: isFree ? 'PENDING_ACTIVATION' : 'ESCROW_HOLD',
      httpStatus: isFree ? 201 : 402,
      recurringSubtotalZar: recurring,
      upfrontDepositTotalZar: deposit,
      amountDueNowZar: total,
      amountDueNowFormatted: formatZar(total),
      amountDueNowEstimateConverted: formatCurrency(total, payload.currency),
      whatsAppCheckoutUrl: 'https://wa.me/27733777093?text=' + encodeURIComponent(waText),
      ussdFallback: '*120*789#',
      offlineBlueprintNote: 'Backend unreachable — staged locally as a blueprint quote. Submit via WhatsApp to finalize escrow.',
    };
  }

  function openCheckout(plan, initialCurrency) {
    injectStyles();
    const existing = document.getElementById('suCheckoutModalBackdrop');
    if (existing) existing.remove();

    let buyerType = plan.segment === 'BUSINESS' ? 'BUSINESS' : 'CUSTOMER';
    let billingCycle = 'MONTHLY';
    let selectedCurrency = CURRENCIES[initialCurrency] ? initialCurrency : 'ZAR';

    const backdrop = el('div', { id: 'suCheckoutModalBackdrop', className: 'su-modal-backdrop', role: 'dialog', 'aria-modal': 'true', 'aria-label': 'Direct Plan Checkout' });
    const modal = el('div', { className: 'su-modal' });

    const closeModal = () => backdrop.remove();
    backdrop.addEventListener('click', (ev) => {
      if (ev.target === backdrop) closeModal();
    });

    const head = el('div', { className: 'su-modal-head' });
    const titleWrap = el('div');
    const brandLbl = plan.brand === 'ILLUMINATED_CONNECT' ? 'ILLUMINATED-CONNECT • DIRECT ORDER' : 'AETHER-NeT SUPER v8 • DIRECT ORDER';
    titleWrap.appendChild(el('p', { style: { margin: '0 0 4px', fontSize: '10px', fontWeight: '800', color: '#00f0ff', letterSpacing: '0.7px' } }, brandLbl));
    titleWrap.appendChild(el('h2', null, plan.name));
    titleWrap.appendChild(el('div', { style: { fontSize: '12px', color: '#9eb3d6' } }, plan.sku + ' • ' + (plan.speedLabel || 'Internet Plan') + ' • Zero Lock-In'));
    head.appendChild(titleWrap);
    head.appendChild(el('button', { type: 'button', className: 'su-close-btn', 'aria-label': 'Close checkout', onClick: closeModal }, '×'));
    modal.appendChild(head);

    const formArea = el('div');

    // Buyer Type toggle (Customer vs Business)
    const buyerRow = el('div', { className: 'su-toggle-row' });
    const btnCustomer = el('button', { type: 'button', className: 'su-toggle-btn' + (buyerType === 'CUSTOMER' ? ' active' : '') }, 'Customer / Home');
    const btnBusiness = el('button', { type: 'button', className: 'su-toggle-btn' + (buyerType === 'BUSINESS' ? ' active' : '') }, 'Business / Enterprise');
    buyerRow.appendChild(btnCustomer);
    buyerRow.appendChild(btnBusiness);
    formArea.appendChild(buyerRow);

    // Billing cycle toggle
    const cycleRow = el('div', { className: 'su-toggle-row' });
    const btnMonthly = el('button', { type: 'button', className: 'su-toggle-btn active' }, 'Monthly (Zero Contract)');
    const btnAnnual = el('button', { type: 'button', className: 'su-toggle-btn' }, 'Annual (Save 10%)');
    cycleRow.appendChild(btnMonthly);
    cycleRow.appendChild(btnAnnual);
    formArea.appendChild(cycleRow);

    const grid = el('div', { className: 'su-form-grid' });
    function addField(id, label, type, placeholder, value) {
      const f = el('div', { className: 'su-field' });
      f.appendChild(el('label', { for: id }, label));
      const inp = el('input', { id, type: type || 'text', placeholder: placeholder || '', value: value || '' });
      f.appendChild(inp);
      grid.appendChild(f);
      return { wrap: f, input: inp };
    }

    const nameF = addField('suCoName', 'Full Name *', 'text', 'e.g. Thandi Mokoena');
    const companyF = addField('suCoCompany', 'Company Name *', 'text', 'e.g. Coastal Logistics (Pty) Ltd');
    const vatF = addField('suCoVat', 'VAT / Reg No. (Optional)', 'text', 'Optional for tax invoice');
    const emailF = addField('suCoEmail', 'Email Address *', 'email', 'you@domain.com');
    const phoneF = addField('suCoPhone', 'Mobile / WhatsApp *', 'tel', '+27 73 000 0000');
    const addrF = addField('suCoAddr', 'Install Address / Street *', 'text', '45 Palm Blvd, uMhlanga');
    const cityF = addField('suCoCity', 'City / Area', 'text', 'Durban / uMhlanga', 'uMhlanga / Durban');

    const qtyField = el('div', { className: 'su-field' });
    qtyField.appendChild(el('label', { for: 'suCoQty' }, 'Lines / Sites (1–100)'));
    const qtyInput = el('input', { id: 'suCoQty', type: 'number', min: '1', max: '100', value: '1' });
    qtyField.appendChild(qtyInput);
    grid.appendChild(qtyField);

    const countryField = el('div', { className: 'su-field' });
    countryField.appendChild(el('label', { for: 'suCoCountry' }, 'Country / Payment Rail'));
    const countrySelect = el('select', { id: 'suCoCountry' });
    COUNTRIES.forEach(([code, lbl]) => {
      countrySelect.appendChild(el('option', { value: code }, lbl));
    });
    countryField.appendChild(countrySelect);
    grid.appendChild(countryField);

    const curField = el('div', { className: 'su-field' });
    curField.appendChild(el('label', { for: 'suCoCurrency' }, 'Display Currency'));
    const curSelect = el('select', { id: 'suCoCurrency' });
    Object.keys(CURRENCIES).forEach((c) => {
      const opt = el('option', { value: c }, c + (c === 'ZAR' ? ' (Base)' : ' (EST)'));
      if (c === selectedCurrency) opt.selected = true;
      curSelect.appendChild(opt);
    });
    curField.appendChild(curSelect);
    grid.appendChild(curField);

    formArea.appendChild(grid);

    const summaryBox = el('div', { className: 'su-summary-box' });
    formArea.appendChild(summaryBox);

    const consentLabel = el('label', { className: 'su-consent' });
    const consentBox = el('input', { type: 'checkbox', id: 'suCoConsent' });
    consentLabel.appendChild(consentBox);
    consentLabel.appendChild(el('span', null, 'I explicitly opt in under POPIA / GDPR for Switch Universal Connect Integrated (Pty) Ltd to stage this order, verify address coverage, and send my HTTP 402 escrow invoice. Reply STOP anytime to opt out.'));
    formArea.appendChild(consentLabel);

    const errBox = el('div', { className: 'su-err', style: { display: 'none' } });
    formArea.appendChild(errBox);

    const submitBtn = el('button', { type: 'button', className: 'btn btn-gold', style: { width: '100%', minHeight: '48px', fontSize: '14px' } }, 'Place Direct Order');
    formArea.appendChild(submitBtn);

    const receiptArea = el('div', { style: { display: 'none' } });
    modal.appendChild(formArea);
    modal.appendChild(receiptArea);
    backdrop.appendChild(modal);
    document.body.appendChild(backdrop);

    function syncVisibilityAndTotals() {
      const isBiz = buyerType === 'BUSINESS';
      companyF.wrap.style.display = isBiz ? 'flex' : 'none';
      vatF.wrap.style.display = isBiz ? 'flex' : 'none';
      btnCustomer.className = 'su-toggle-btn' + (!isBiz ? ' active' : '');
      btnBusiness.className = 'su-toggle-btn' + (isBiz ? ' active' : '');
      btnMonthly.className = 'su-toggle-btn' + (billingCycle === 'MONTHLY' ? ' active' : '');
      btnAnnual.className = 'su-toggle-btn' + (billingCycle === 'ANNUAL' ? ' active' : '');

      const qty = Math.min(100, Math.max(1, parseInt(qtyInput.value, 10) || 1));
      const months = billingCycle === 'ANNUAL' ? 12 : 1;
      const discountPct = billingCycle === 'ANNUAL' ? ANNUAL_DISCOUNT_PCT : 0;
      const recurring = Math.round(Number(plan.monthlyZar) * months * qty * (1 - discountPct / 100));
      const deposit = Math.round(Number(plan.upfrontDepositZar) * qty);
      const total = recurring + deposit;
      selectedCurrency = curSelect.value || 'ZAR';

      summaryBox.textContent = '';
      const addRow = (k, v, cls) => {
        const row = el('div', { className: 'su-sum-row' + (cls ? ' ' + cls : '') });
        row.appendChild(el('span', null, k));
        row.appendChild(el('span', null, v));
        summaryBox.appendChild(row);
      };
      addRow('Plan Recurring (' + qty + ' × ' + (billingCycle === 'ANNUAL' ? '12 mo -10%' : '1 mo') + ')', formatZar(recurring));
      addRow('Upfront Hardware / Setup Deposit', deposit > 0 ? formatZar(deposit) : 'R0 (Included)');
      addRow('Amount Due Now (ZAR Base)', formatZar(total), 'su-sum-total');
      if (selectedCurrency !== 'ZAR') {
        addRow('Indicative ' + selectedCurrency + ' Equivalent', formatCurrency(total, selectedCurrency));
      }
      const isFree = Number(plan.monthlyZar) === 0 && Number(plan.upfrontDepositZar) === 0;
      submitBtn.textContent = isFree
        ? 'Activate R0 Free Community Plan'
        : 'Confirm Order & Get Escrow Invoice (' + formatZar(total) + ')';
    }

    btnCustomer.addEventListener('click', () => { buyerType = 'CUSTOMER'; syncVisibilityAndTotals(); });
    btnBusiness.addEventListener('click', () => { buyerType = 'BUSINESS'; syncVisibilityAndTotals(); });
    btnMonthly.addEventListener('click', () => { billingCycle = 'MONTHLY'; syncVisibilityAndTotals(); });
    btnAnnual.addEventListener('click', () => { billingCycle = 'ANNUAL'; syncVisibilityAndTotals(); });
    qtyInput.addEventListener('input', syncVisibilityAndTotals);
    curSelect.addEventListener('change', syncVisibilityAndTotals);
    syncVisibilityAndTotals();

    function showReceipt(order) {
      formArea.style.display = 'none';
      receiptArea.style.display = 'block';
      receiptArea.textContent = '';

      const box = el('div', { className: 'su-receipt' });
      box.appendChild(el('div', { style: { fontSize: '11px', fontWeight: '800', color: '#34d399', letterSpacing: '0.6px', marginBottom: '4px' } },
        order.httpStatus === 201 ? 'ORDER STAGED • PENDING ACTIVATION' : 'HTTP 402 ESCROW_HOLD • INVOICE ISSUED'));
      box.appendChild(el('div', { className: 'su-receipt-code' }, order.orderRef));
      box.appendChild(el('p', { style: { fontSize: '12px', color: '#cbd7ee', margin: '8px 0' } },
        'Plan: ' + plan.name + ' (' + plan.sku + ') • Due Now: ' + order.amountDueNowFormatted +
        (selectedCurrency !== 'ZAR' ? ' (' + order.amountDueNowEstimateConverted + ')' : '')));
      if (order.receiptHashSha256) {
        box.appendChild(el('div', { style: { fontSize: '10px', color: '#9eb3d6', fontFamily: 'monospace', wordBreak: 'break-all' } },
          'SHA-256 Digest: ' + order.receiptHashSha256));
      }
      if (order.paymentRail) {
        box.appendChild(el('div', { style: { fontSize: '11px', color: '#ffb703', marginTop: '6px' } },
          'Non-custodial rail: ' + order.paymentRail + ' • USSD: ' + (order.ussdFallback || '*120*789#')));
      }
      if (order.offlineBlueprintNote) {
        box.appendChild(el('div', { style: { fontSize: '11px', color: '#ffb703', marginTop: '6px' } }, order.offlineBlueprintNote));
      }
      box.appendChild(el('p', { style: { fontSize: '10px', color: '#9eb3d6', marginTop: '8px' } },
        'Live settled revenue remains ACTUAL R0.00 until cleared payment gateway receipts post. No third-party coverage is guaranteed until verified.'));

      const acts = el('div', { className: 'su-modal-actions' });
      const waLink = el('a', { className: 'btn btn-gold', href: order.whatsAppCheckoutUrl, target: '_blank', rel: 'noopener' }, 'Send Order on WhatsApp');
      const copyBtn = el('button', { type: 'button', className: 'btn btn-cyan' }, 'Copy Order Ref');
      copyBtn.addEventListener('click', () => {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(order.orderRef).then(() => { copyBtn.textContent = 'Copied!'; }).catch(() => {});
        }
      });
      const doneBtn = el('button', { type: 'button', className: 'btn btn-cyan', onClick: closeModal }, 'Done');
      acts.appendChild(waLink);
      acts.appendChild(copyBtn);
      acts.appendChild(doneBtn);
      box.appendChild(acts);
      receiptArea.appendChild(box);
    }

    submitBtn.addEventListener('click', async () => {
      errBox.style.display = 'none';
      const payload = {
        sku: plan.sku,
        buyerType,
        fullName: nameF.input.value.trim(),
        companyName: companyF.input.value.trim(),
        vatOrRegNumber: vatF.input.value.trim(),
        email: emailF.input.value.trim(),
        phone: phoneF.input.value.trim(),
        installAddress: addrF.input.value.trim(),
        city: cityF.input.value.trim() || 'uMhlanga / Durban',
        countryCode: countrySelect.value,
        currency: selectedCurrency,
        billingCycle,
        quantity: Math.min(100, Math.max(1, parseInt(qtyInput.value, 10) || 1)),
        consentGiven: Boolean(consentBox.checked),
      };

      if (payload.fullName.length < 2) {
        errBox.textContent = 'Please enter your full name.';
        errBox.style.display = 'block';
        return;
      }
      if (buyerType === 'BUSINESS' && payload.companyName.length < 2) {
        errBox.textContent = 'Please enter your company name for Business orders.';
        errBox.style.display = 'block';
        return;
      }
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(payload.email)) {
        errBox.textContent = 'Please enter a valid email address.';
        errBox.style.display = 'block';
        return;
      }
      if (payload.phone.length < 7) {
        errBox.textContent = 'Please enter a valid phone / WhatsApp number.';
        errBox.style.display = 'block';
        return;
      }
      if (payload.installAddress.length < 4) {
        errBox.textContent = 'Please enter the installation street address.';
        errBox.style.display = 'block';
        return;
      }
      if (!payload.consentGiven) {
        errBox.textContent = 'Please tick the POPIA / GDPR opt-in consent box before placing the order.';
        errBox.style.display = 'block';
        return;
      }

      submitBtn.disabled = true;
      submitBtn.textContent = 'Staging Order...';
      try {
        const res = await fetch('/api/v1/commerce/orders', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(payload),
        });
        const data = await res.json().catch(() => ({}));
        if ((res.status === 402 || res.status === 201) && data.order) {
          showReceipt(data.order);
        } else if (res.status >= 400 && res.status < 500 && data.message) {
          errBox.textContent = data.message;
          errBox.style.display = 'block';
          syncVisibilityAndTotals();
        } else {
          showReceipt(makeLocalReceipt(payload, plan));
        }
      } catch (_err) {
        showReceipt(makeLocalReceipt(payload, plan));
      } finally {
        submitBtn.disabled = false;
      }
    });
  }

  window.SwitchPlanCheckout = {
    CURRENCIES,
    formatZar,
    formatCurrency,
    openCheckout,
  };
})();
