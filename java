/* ===============================================
   LUMIERE FINE JEWELLERY  –  script.js
   =============================================== */
'use strict';

/* ── Custom Cursor ──────────────────────────── */
const cursor = document.getElementById('cursor');
const follower = document.getElementById('cursorFollower');
let mx = 0, my = 0, fx = 0, fy = 0;

document.addEventListener('mousemove', e => {
  mx = e.clientX; my = e.clientY;
  cursor.style.left = mx + 'px';
  cursor.style.top = my + 'px';
});
(function loop() {
  fx += (mx - fx) * 0.12;
  fy += (my - fy) * 0.12;
  follower.style.left = fx + 'px';
  follower.style.top = fy + 'px';
  requestAnimationFrame(loop);
})();

function addHover(sel) {
  document.querySelectorAll(sel).forEach(el => {
    el.addEventListener('mouseenter', () => { cursor.classList.add('big'); follower.classList.add('big'); });
    el.addEventListener('mouseleave', () => { cursor.classList.remove('big'); follower.classList.remove('big'); });
  });
}
addHover('a, button, .ftab, .stag, .g-item, .p-card, .why-card, .t-btn');

/* ── Particles ──────────────────────────────── */
(function createParticles() {
  const c = document.getElementById('particles');
  for (let i = 0; i < 55; i++) {
    const p = document.createElement('div');
    p.className = 'particle';
    p.style.cssText = `left:${Math.random() * 100}%;top:${Math.random() * 100}%;--d:${5 + Math.random() * 8}s;--del:${Math.random() * 10}s;--op:${0.2 + Math.random() * 0.45};width:${1 + Math.random() * 2}px;height:${1 + Math.random() * 2}px;`;
    c.appendChild(p);
  }
})();

/* ── Navbar ─────────────────────────────────── */
const navbar = document.getElementById('navbar');
const backTop = document.getElementById('backTop');
window.addEventListener('scroll', () => {
  navbar.classList.toggle('scrolled', window.scrollY > 55);
  backTop.classList.toggle('show', window.scrollY > 380);
}, { passive: true });
backTop.addEventListener('click', () => window.scrollTo({ top: 0, behavior: 'smooth' }));

/* ── Mobile Menu ────────────────────────────── */
const hamburger = document.getElementById('hamburger');
const navLinks = document.getElementById('navLinks');
hamburger.addEventListener('click', () => {
  hamburger.classList.toggle('open');
  navLinks.classList.toggle('open');
});
navLinks.querySelectorAll('a').forEach(a => a.addEventListener('click', () => {
  hamburger.classList.remove('open');
  navLinks.classList.remove('open');
}));

/* ── Search ─────────────────────────────────── */
const searchBtn = document.getElementById('searchBtn');
const searchOverlay = document.getElementById('searchOverlay');
const searchClose = document.getElementById('searchClose');
const searchInput = document.getElementById('searchInput');

searchBtn.addEventListener('click', () => {
  searchOverlay.classList.add('open');
  setTimeout(() => searchInput.focus(), 280);
});
searchClose.addEventListener('click', () => searchOverlay.classList.remove('open'));

document.querySelectorAll('.stag').forEach(tag => {
  tag.addEventListener('click', () => {
    searchInput.value = tag.dataset.filter;
    searchOverlay.classList.remove('open');
    // Scroll to collections and apply filter
    document.getElementById('collections').scrollIntoView({ behavior: 'smooth' });
    setTimeout(() => applyFilter(tag.dataset.filter), 600);
  });
});

/* ── Cart ───────────────────────────────────── */
let cart = [];
const cartBtn = document.getElementById('cartBtn');
const cartClose = document.getElementById('cartClose');
const cartDrawer = document.getElementById('cartDrawer');
const cartOvr = document.getElementById('cartOverlay');
const cartBadge = document.getElementById('cartBadge');
const cartBody = document.getElementById('cartBody');
const cartFoot = document.getElementById('cartFoot');
const cartTotal = document.getElementById('cartTotal');

const openCart = () => { cartDrawer.classList.add('open'); cartOvr.classList.add('open'); };
const closeCart = () => { cartDrawer.classList.remove('open'); cartOvr.classList.remove('open'); };
cartBtn.addEventListener('click', openCart);
cartClose.addEventListener('click', closeCart);
cartOvr.addEventListener('click', closeCart);
document.getElementById('checkoutBtn').addEventListener('click', () => showToast('Redirecting to secure checkout...'));

function addToCart(id, name, price, icon) {
  const existing = cart.find(i => i.id === id);
  if (existing) { existing.qty++; } else { cart.push({ id, name, price, icon: icon || '&#9671;', qty: 1 }); }
  renderCart();
  openCart();
  showToast(name + ' added to your selection');
}

function removeFromCart(id) {
  cart = cart.filter(i => i.id !== id);
  renderCart();
}

function parseINR(s) {
  return parseInt((s || '').replace(/[^\d]/g, '')) || 0;
}

function renderCart() {
  if (!cart.length) {
    cartBody.innerHTML = '<div class="cart-empty"><div class="empty-icon">&#9671;</div><p>Your cart is empty</p><span>Discover our collections</span></div>';
    cartFoot.style.display = 'none';
    cartBadge.textContent = '0';
    cartBadge.classList.remove('show');
    return;
  }
  let html = '', total = 0;
  cart.forEach(item => {
    total += parseINR(item.price) * item.qty;
    html += `<div class="c-item">
      <div class="c-item-icon">${item.icon}</div>
      <div class="c-item-info">
        <div class="c-item-name">${item.name}${item.qty > 1 ? ' &times;' + item.qty : ''}</div>
        <div class="c-item-price">${item.price}</div>
      </div>
      <button class="c-item-rm" data-id="${item.id}" aria-label="Remove">&#10005;</button>
    </div>`;
  });
  cartBody.innerHTML = html;
  cartBody.querySelectorAll('.c-item-rm').forEach(btn =>
    btn.addEventListener('click', () => removeFromCart(btn.dataset.id))
  );
  cartFoot.style.display = 'block';
  cartTotal.textContent = '&#8377;' + total.toLocaleString('en-IN');
  const count = cart.reduce((s, i) => s + i.qty, 0);
  cartBadge.textContent = count;
  cartBadge.classList.toggle('show', count > 0);
}

/* ── Featured ring button ───────────────────── */
document.getElementById('eclatBtn').addEventListener('click', () =>
  addToCart('eclat-ring', 'The Eclat Ring', '&#8377;4,85,000', '&#9830;')
);

/* ── Product data ───────────────────────────── */
const products = [
  {
    id: 'eclat-ring', name: 'The Eclat Ring', cat: 'rings',
    mat: '18k White Gold · 2.5ct Diamond', price: '&#8377;4,85,000', badge: 'Bestseller', icon: '&#9830;',
    svg: `<svg viewBox="0 0 200 200">
      <defs><radialGradient id="p1" cx="30%" cy="30%" r="70%"><stop offset="0%" stop-color="#fff"/><stop offset="60%" stop-color="#a8d0f0"/><stop offset="100%" stop-color="#5090c0"/></radialGradient></defs>
      <ellipse cx="100" cy="152" rx="62" ry="18" fill="none" stroke="#d4af37" stroke-width="11" opacity="0.9"/>
      <path d="M38 152 Q38 78 100 58 Q162 78 162 152" fill="none" stroke="#d4af37" stroke-width="11"/>
      <polygon points="100,20 132,60 100,70 68,60" fill="url(#p1)"/>
      <polygon points="100,20 132,60 100,70 68,60" fill="none" stroke="rgba(255,255,255,0.7)" stroke-width="0.8"/>
    </svg>`
  },
  {
    id: 'lumina-necklace', name: 'Lumina Necklace', cat: 'necklaces',
    mat: '18k Rose Gold · Ruby Pendant', price: '&#8377;2,10,000', badge: 'New', icon: '&#10070;',
    svg: `<svg viewBox="0 0 200 200">
      <path d="M24 62 Q100 130 176 62" fill="none" stroke="#d4af37" stroke-width="2"/>
      <line x1="100" y1="80" x2="100" y2="108" stroke="#d4af37" stroke-width="2"/>
      <polygon points="100,108 128,142 100,168 72,142" fill="rgba(220,80,100,0.38)" stroke="#e89ab0" stroke-width="1.3"/>
      <polygon points="100,122 118,142 100,158 82,142" fill="rgba(220,80,100,0.52)" stroke="rgba(255,255,255,0.4)" stroke-width="0.7"/>
    </svg>`
  },
  {
    id: 'aurora-bracelet', name: 'Aurora Bracelet', cat: 'bracelets',
    mat: '18k Gold · Diamond Tennis', price: '&#8377;3,35,000', badge: null, icon: '&#10022;',
    svg: `<svg viewBox="0 0 200 200">
      <ellipse cx="100" cy="108" rx="68" ry="38" fill="none" stroke="#d4af37" stroke-width="11" opacity="0.9"/>
      <ellipse cx="100" cy="108" rx="68" ry="38" fill="none" stroke="#f5e6c0" stroke-width="3" opacity="0.3"/>
      <circle cx="32" cy="108" r="5" fill="#d4af37"/><circle cx="55" cy="74"  r="5" fill="#d4af37"/>
      <circle cx="82" cy="66"  r="5" fill="#d4af37"/><circle cx="100" cy="64" r="5" fill="#d4af37"/>
      <circle cx="118" cy="66" r="5" fill="#d4af37"/><circle cx="145" cy="74" r="5" fill="#d4af37"/>
      <circle cx="168" cy="108" r="5" fill="#d4af37"/>
    </svg>`
  },
  {
    id: 'celeste-earrings', name: 'Celeste Earrings', cat: 'earrings',
    mat: 'Rose Gold · Pearl &amp; Diamond', price: '&#8377;1,45,000', badge: null, icon: '&#9672;',
    svg: `<svg viewBox="0 0 200 200">
      <circle cx="68" cy="56" r="8" fill="none" stroke="#d4af37" stroke-width="1.8"/>
      <line x1="68" y1="64" x2="68" y2="82" stroke="#d4af37" stroke-width="2"/>
      <ellipse cx="68" cy="112" rx="13" ry="28" fill="rgba(240,210,224,0.38)" stroke="#d4af37" stroke-width="1.4"/>
      <polygon points="68,82 84,112 68,138 52,112" fill="rgba(240,210,224,0.28)" stroke="#f0d0e0" stroke-width="1"/>
      <circle cx="132" cy="56" r="8" fill="none" stroke="#d4af37" stroke-width="1.8"/>
      <line x1="132" y1="64" x2="132" y2="82" stroke="#d4af37" stroke-width="2"/>
      <ellipse cx="132" cy="112" rx="13" ry="28" fill="rgba(240,210,224,0.38)" stroke="#d4af37" stroke-width="1.4"/>
      <polygon points="132,82 148,112 132,138 116,112" fill="rgba(240,210,224,0.28)" stroke="#f0d0e0" stroke-width="1"/>
    </svg>`
  },
  {
    id: 'soleil-ring', name: 'Soleil Ring', cat: 'rings',
    mat: '22k Yellow Gold · Sapphire', price: '&#8377;1,85,000', badge: null, icon: '&#9685;',
    svg: `<svg viewBox="0 0 200 200">
      <circle cx="100" cy="102" r="54" fill="none" stroke="#d4af37" stroke-width="13" opacity="0.9"/>
      <circle cx="100" cy="102" r="54" fill="none" stroke="#f5e6c0" stroke-width="3" opacity="0.28"/>
      <circle cx="100" cy="102" r="18" fill="rgba(100,149,237,0.48)" stroke="#6495ed" stroke-width="2"/>
      <circle cx="100" cy="102" r="9" fill="rgba(100,149,237,0.85)"/>
    </svg>`
  },
  {
    id: 'nuit-pendant', name: 'Nuit Pendant', cat: 'necklaces',
    mat: '18k White Gold · Emerald', price: '&#8377;2,80,000', badge: 'Limited', icon: '&#10022;',
    svg: `<svg viewBox="0 0 200 200">
      <path d="M70 52 Q100 80 130 52" fill="none" stroke="#d4af37" stroke-width="1.8"/>
      <line x1="100" y1="62" x2="100" y2="90" stroke="#d4af37" stroke-width="2"/>
      <polygon points="100,90 128,132 100,164 72,132" fill="rgba(80,200,120,0.32)" stroke="#50c878" stroke-width="1.4"/>
      <polygon points="100,110 118,132 100,148 82,132" fill="rgba(80,200,120,0.5)" stroke="rgba(255,255,255,0.38)" stroke-width="0.7"/>
      <line x1="100" y1="90" x2="100" y2="164" stroke="rgba(255,255,255,0.18)" stroke-width="0.5"/>
    </svg>`
  },
  {
    id: 'eternal-band', name: 'Eternal Band', cat: 'bracelets',
    mat: 'Platinum · Full Pavé Diamonds', price: '&#8377;5,60,000', badge: null, icon: '&#11041;',
    svg: `<svg viewBox="0 0 200 200">
      <ellipse cx="100" cy="108" rx="66" ry="36" fill="none" stroke="#e0e0f0" stroke-width="11" opacity="0.85"/>
      <ellipse cx="100" cy="108" rx="66" ry="36" fill="none" stroke="rgba(255,255,255,0.28)" stroke-width="3"/>
      <ellipse cx="100" cy="108" rx="66" ry="36" fill="none" stroke="rgba(212,175,55,0.14)" stroke-width="13" stroke-dasharray="4 8"/>
    </svg>`
  },
  {
    id: 'perle-drops', name: 'Perle Drops', cat: 'earrings',
    mat: 'Silver &amp; South Sea Pearl', price: '&#8377;88,000', badge: null, icon: '&#9898;',
    svg: `<svg viewBox="0 0 200 200">
      <circle cx="68" cy="55" r="7" fill="none" stroke="#b0b0c0" stroke-width="2"/>
      <line x1="68" y1="62" x2="68" y2="78" stroke="#b0b0c0" stroke-width="1.8"/>
      <circle cx="68" cy="110" r="30" fill="rgba(238,240,246,0.46)" stroke="#c0c0d0" stroke-width="1.5"/>
      <circle cx="68" cy="103" r="7" fill="rgba(255,255,255,0.85)"/>
      <circle cx="132" cy="55" r="7" fill="none" stroke="#b0b0c0" stroke-width="2"/>
      <line x1="132" y1="62" x2="132" y2="78" stroke="#b0b0c0" stroke-width="1.8"/>
      <circle cx="132" cy="110" r="30" fill="rgba(238,240,246,0.46)" stroke="#c0c0d0" stroke-width="1.5"/>
      <circle cx="132" cy="103" r="7" fill="rgba(255,255,255,0.85)"/>
    </svg>`
  }
];

/* ── Render products ────────────────────────── */
function renderProducts(filter) {
  const grid = document.getElementById('productsGrid');
  grid.innerHTML = '';
  const filtered = filter === 'all' ? products : products.filter(p => p.cat === filter);
  filtered.forEach((p, i) => {
    const card = document.createElement('div');
    card.className = 'p-card reveal-up';
    card.style.transitionDelay = (i % 4) * 0.08 + 's';
    card.innerHTML = `
      <div class="p-visual">
        ${p.badge ? `<span class="p-badge">${p.badge}</span>` : ''}
        ${p.svg}
        <div class="p-overlay">
          <button data-id="${p.id}" data-name="${p.name}" data-price="${p.price}" data-icon="${p.icon}" class="add-btn">Add to Cart</button>
        </div>
      </div>
      <div class="p-info">
        <div class="p-cat">${p.cat}</div>
        <div class="p-name">${p.name}</div>
        <div class="p-mat">${p.mat}</div>
        <div class="p-foot">
          <div class="p-price">${p.price}</div>
          <button class="p-wish" aria-label="Wishlist">&#9825;</button>
        </div>
      </div>`;
    card.querySelector('.add-btn').addEventListener('click', e => {
      const b = e.currentTarget;
      addToCart(b.dataset.id, b.dataset.name, b.dataset.price, b.dataset.icon);
    });
    card.querySelector('.p-wish').addEventListener('click', function () {
      this.classList.toggle('on');
      this.innerHTML = this.classList.contains('on') ? '&#9829;' : '&#9825;';
      showToast(this.classList.contains('on') ? 'Added to wishlist' : 'Removed from wishlist');
    });
    grid.appendChild(card);
    setTimeout(() => card.classList.add('vis'), 60 + i * 80);
  });
}

/* ── Filter tabs ────────────────────────────── */
function applyFilter(filter) {
  document.querySelectorAll('.ftab').forEach(t => t.classList.toggle('active', t.dataset.filter === filter));
  renderProducts(filter);
  observeReveal();
}
document.getElementById('filterTabs').addEventListener('click', e => {
  if (e.target.classList.contains('ftab')) applyFilter(e.target.dataset.filter);
});

/* ── Gallery ────────────────────────────────── */
const gItems = [
  { label: 'Diamond Solitaire', bg: 'linear-gradient(135deg,#06060e,#14123a)', color: '168,208,240', shape: 'diamond' },
  { label: 'Gold Heritage', bg: 'linear-gradient(135deg,#100900,#241900)', color: '212,175,55', shape: 'circle' },
  { label: 'Rose Gold Romance', bg: 'linear-gradient(135deg,#100010,#200620)', color: '232,154,176', shape: 'oval' },
  { label: 'Emerald Royale', bg: 'linear-gradient(135deg,#001008,#00221a)', color: '80,200,120', shape: 'pear' },
  { label: 'Sapphire Night', bg: 'linear-gradient(135deg,#000812,#00122a)', color: '100,149,237', shape: 'round' },
  { label: 'Pearl Luxe', bg: 'linear-gradient(135deg,#0e0e14,#1c1c26)', color: '230,230,248', shape: 'teardrop' }
];
const shapeSVG = {
  diamond: `<polygon points="50,8 92,50 50,92 8,50" fill="rgba(%,0.22)" stroke="rgb(%)" stroke-width="1.5"/>
            <polygon points="50,22 78,50 50,78 22,50" fill="rgba(%,0.12)" stroke="rgb(%)" stroke-width="0.8"/>`,
  circle: `<circle cx="50" cy="50" r="36" fill="rgba(%,0.2)" stroke="rgb(%)" stroke-width="1.5"/>
            <circle cx="50" cy="50" r="22" fill="rgba(%,0.1)" stroke="rgb(%)" stroke-width="0.8"/>`,
  oval: `<ellipse cx="50" cy="50" rx="26" ry="38" fill="rgba(%,0.2)" stroke="rgb(%)" stroke-width="1.5"/>`,
  pear: `<path d="M50,14 Q74,30 74,58 Q74,82 50,84 Q26,82 26,58 Q26,30 50,14Z" fill="rgba(%,0.2)" stroke="rgb(%)" stroke-width="1.5"/>`,
  round: `<circle cx="50" cy="50" r="36" fill="rgba(%,0.2)" stroke="rgb(%)" stroke-width="1.5"/>
            <line x1="14" y1="50" x2="86" y2="50" stroke="rgb(%)" stroke-width="0.5" opacity="0.4"/>
            <line x1="50" y1="14" x2="50" y2="86" stroke="rgb(%)" stroke-width="0.5" opacity="0.4"/>`,
  teardrop: `<path d="M50,10 Q74,34 74,60 Q74,84 50,84 Q26,84 26,60 Q26,34 50,10Z" fill="rgba(%,0.2)" stroke="rgb(%)" stroke-width="1.5"/>`
};

function makeSVG(shape, rgb) {
  return `<svg viewBox="0 0 100 100" class="g-svg">${shapeSVG[shape].split('%').join(rgb)}</svg>`;
}

let lbIndex = 0;
const lightbox = document.getElementById('lightbox');
const lbInner = document.getElementById('lbInner');

function openLB(i) { lbIndex = i; renderLB(); lightbox.classList.add('open'); }
function closeLB() { lightbox.classList.remove('open'); }
function renderLB() {
  const it = gItems[lbIndex];
  lbInner.innerHTML = `
    <div style="background:${it.bg};width:min(500px,90vw);aspect-ratio:1;margin:0 auto;
      display:flex;align-items:center;justify-content:center;border:1px solid rgba(212,175,55,0.13);">
      ${makeSVG(it.shape, it.color)}
    </div>
    <p style="font-family:'Cormorant Garamond',serif;color:#f5e6c0;font-size:1.3rem;font-style:italic;margin-top:22px;letter-spacing:.07em;">${it.label}</p>
    <p style="color:#9a9280;font-size:.72rem;letter-spacing:.15em;text-transform:uppercase;margin-top:7px;">${lbIndex + 1} / ${gItems.length}</p>
  `;
}

document.getElementById('lbClose').addEventListener('click', closeLB);
document.getElementById('lbPrev').addEventListener('click', () => { lbIndex = (lbIndex - 1 + gItems.length) % gItems.length; renderLB(); });
document.getElementById('lbNext').addEventListener('click', () => { lbIndex = (lbIndex + 1) % gItems.length; renderLB(); });
lightbox.addEventListener('click', e => { if (e.target === lightbox) closeLB(); });

function renderGallery() {
  const grid = document.getElementById('galleryGrid');
  gItems.forEach((it, i) => {
    const d = document.createElement('div');
    d.className = 'g-item reveal-up';
    d.style.transitionDelay = i * 0.1 + 's';
    d.innerHTML = `<div class="g-inner" style="background:${it.bg};">${makeSVG(it.shape, it.color)}</div>
      <div class="g-overlay"><div class="g-label">${it.label}</div></div>`;
    d.addEventListener('click', () => openLB(i));
    grid.appendChild(d);
  });
}

/* ── Testimonial slider ─────────────────────── */
let tIdx = 0;
const tTrack = document.getElementById('tTrack');
const tCards = tTrack.querySelectorAll('.t-card');
const tDots = document.getElementById('tDots');

function buildDots() {
  tDots.innerHTML = '';
  tCards.forEach((_, i) => {
    const d = document.createElement('div');
    d.className = 't-dot' + (i === 0 ? ' on' : '');
    d.addEventListener('click', () => goSlide(i));
    tDots.appendChild(d);
  });
}
function goSlide(n) {
  tIdx = n;
  tTrack.style.transform = `translateX(-${n * 100}%)`;
  document.querySelectorAll('.t-dot').forEach((d, i) => d.classList.toggle('on', i === n));
}
document.getElementById('tPrev').addEventListener('click', () => goSlide((tIdx - 1 + tCards.length) % tCards.length));
document.getElementById('tNext').addEventListener('click', () => goSlide((tIdx + 1) % tCards.length));
setInterval(() => goSlide((tIdx + 1) % tCards.length), 5500);

// Touch swipe for slider
let tsX = 0;
tTrack.addEventListener('touchstart', e => { tsX = e.touches[0].clientX; }, { passive: true });
tTrack.addEventListener('touchend', e => {
  const d = tsX - e.changedTouches[0].clientX;
  if (Math.abs(d) > 40) goSlide(d > 0 ? (tIdx + 1) % tCards.length : (tIdx - 1 + tCards.length) % tCards.length);
});

/* ── Intersection observer (scroll reveal) ── */
function observeReveal() {
  const els = document.querySelectorAll('.reveal-up:not(.vis), .reveal-left:not(.vis), .reveal-right:not(.vis)');
  const obs = new IntersectionObserver(entries => entries.forEach(e => {
    if (e.isIntersecting) { e.target.classList.add('vis'); obs.unobserve(e.target); }
  }), { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });
  els.forEach(el => obs.observe(el));
}

/* ── Animated counters ──────────────────────── */
function animCount(el) {
  const target = parseInt(el.dataset.count);
  const step = target / 120;
  let cur = 0;
  const iv = setInterval(() => {
    cur += step;
    if (cur >= target) { cur = target; clearInterval(iv); }
    el.textContent = Math.floor(cur).toLocaleString('en-IN');
  }, 16);
}
new IntersectionObserver(entries => entries.forEach(e => {
  if (e.isIntersecting) { animCount(e.target); this.unobserve(e.target); }
}), { threshold: 0.5 }).observe(document.createElement('div')); // placeholder to avoid errors

// Proper counter observer
const cntObs = new IntersectionObserver(entries => entries.forEach(e => {
  if (e.isIntersecting) { animCount(e.target); cntObs.unobserve(e.target); }
}), { threshold: 0.5 });
document.querySelectorAll('.stat-n').forEach(el => cntObs.observe(el));

/* ── Newsletter ─────────────────────────────── */
document.getElementById('nlForm').addEventListener('submit', e => {
  e.preventDefault();
  const val = document.getElementById('emailInput').value.trim();
  if (!val || !val.includes('@')) { showToast('Please enter a valid email address'); return; }
  showToast('Welcome to the inner circle, ' + val.split('@')[0] + '!');
  e.target.reset();
});

/* ── Toast ──────────────────────────────────── */
let toastTimer;
function showToast(msg) {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove('show'), 3400);
}

/* ── Keyboard shortcuts ─────────────────────── */
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') {
    closeCart();
    searchOverlay.classList.remove('open');
    closeLB();
  }
  if (lightbox.classList.contains('open')) {
    if (e.key === 'ArrowLeft') { lbIndex = (lbIndex - 1 + gItems.length) % gItems.length; renderLB(); }
    if (e.key === 'ArrowRight') { lbIndex = (lbIndex + 1) % gItems.length; renderLB(); }
  }
});

/* ── Parallax ───────────────────────────────── */
let ticking = false;
window.addEventListener('scroll', () => {
  if (!ticking) {
    requestAnimationFrame(() => {
      const hc = document.getElementById('heroContent');
      const s = window.scrollY;
      if (hc && s < window.innerHeight) {
        hc.style.transform = `translateY(${s * 0.22}px)`;
        hc.style.opacity = Math.max(0, 1 - s / 580);
      }
      ticking = false;
    });
    ticking = true;
  }
}, { passive: true });

/* ── Init ───────────────────────────────────── */
document.addEventListener('DOMContentLoaded', () => {
  renderProducts('all');
  renderGallery();
  buildDots();
  observeReveal();

  // Animate hero on load
  setTimeout(() => {
    document.querySelectorAll('.hero-content .reveal-up').forEach((el, i) =>
      setTimeout(() => el.classList.add('vis'), 120 + i * 200)
    );
  }, 80);
});
