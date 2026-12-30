const API = '/api/v1/world';
const store = {
    access: localStorage.getItem('cw.access') || '',
    refresh: localStorage.getItem('cw.refresh') || '',
    me: null,
    tab: 'collection',
    error: '',
    message: '',
    assets: new Map(),
    battleId: null,
    battle: null,
    selectedActor: null,
    selectedSkill: null,
    selectedAction: null,
    skillOpen: false,
    spellOpen: false,
    inspected: null,
    defendMode: null,
    raceOpen: false,
    raceHint: null,
    awaitingTarget: false,
    spellIndex: null,
    poll: null,
    lastEventSeq: 0,
    shownClashKey: '',
    animating: false,
    pendingBattle: null,
    battleReady: false,
    pages: { collection: 0, deck: 0, spells: 0, draft: 0, rating: 0, lobby: 0, skills: 0 },
    pageSize: { collection: 5, deck: 5, spells: 12, draft: 6, rating: 9, lobby: 4, skills: 4 },
    deckCards: null,
    deckSpells: null
};

function pageSlice(items, key) {
    const list = items || [];
    const size = Math.max(1, store.pageSize[key] || list.length || 1);
    const pages = Math.max(1, Math.ceil(list.length / size));
    const page = Math.min(store.pages[key] || 0, pages - 1);
    store.pages[key] = page;
    return { page, pages, items: list.slice(page * size, page * size + size) };
}

function pagerHtml(key, page, pages) {
    if (pages <= 1) return '';
    return `<div class="pager">
        <button class="secondary" data-page="${key}" data-dir="-1" ${page <= 0 ? 'disabled' : ''}>Назад</button>
        <span>Экран ${page + 1} из ${pages}</span>
        <button class="secondary" data-page="${key}" data-dir="1" ${page >= pages - 1 ? 'disabled' : ''}>Дальше</button>
    </div>`;
}

function fitPageSize(height, cols, minH) {
    const rows = Math.max(1, Math.floor((Math.max(height, minH) + 6) / (minH + 6)));
    return Math.max(cols, cols * rows);
}

function saveTokens(data) {
    store.access = data.accessToken || '';
    store.refresh = data.refreshToken || '';
    localStorage.setItem('cw.access', store.access);
    localStorage.setItem('cw.refresh', store.refresh);
}

function clearTokens() {
    store.access = '';
    store.refresh = '';
    localStorage.removeItem('cw.access');
    localStorage.removeItem('cw.refresh');
}

async function api(path, options = {}) {
    const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
    if (store.access) headers.Authorization = 'Bearer ' + store.access;
    let response = await fetch(API + path, Object.assign({}, options, { headers }));
    if (response.status === 401 && store.refresh && path !== '/auth/refresh' && path !== '/auth/login') {
        const refreshed = await fetch(API + '/auth/refresh', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken: store.refresh })
        });
        if (refreshed.ok) {
            saveTokens(await refreshed.json());
            headers.Authorization = 'Bearer ' + store.access;
            response = await fetch(API + path, Object.assign({}, options, { headers }));
        }
    }
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(data.error || 'Запрос не выполнен.');
    }
    return data;
}

async function assetUrl(key) {
    if (!key) return '';
    if (store.assets.has(key)) return store.assets.get(key);
    const request = new Request(API + '/assets/file/' + key);
    const cache = await caches.open('cruel-world-assets-v1');
    let response = await cache.match(request);
    if (!response) {
        response = await fetch(request, {
            headers: store.access ? { Authorization: 'Bearer ' + store.access } : {}
        });
        if (response.ok) await cache.put(request, response.clone());
    }
    if (!response || !response.ok) return '';
    const url = URL.createObjectURL(await response.blob());
    store.assets.set(key, url);
    return url;
}

async function paintImages(root) {
    const nodes = [...(root || document).querySelectorAll('[data-asset]')];
    for (const node of nodes) {
        const url = await assetUrl(node.dataset.asset);
        if (url) node.src = url;
    }
}

async function cachePack() {
    store.message = 'Загружаю картинки в приложение…';
    render();
    const manifest = await api('/assets/manifest');
    const cache = await caches.open('cruel-world-assets-v1');
    let done = 0;
    for (const file of manifest.files || []) {
        const request = new Request(API + '/assets/file/' + file.path);
        const hit = await cache.match(request);
        if (!hit) {
            const response = await fetch(request, {
                headers: { Authorization: 'Bearer ' + store.access }
            });
            if (response.ok) await cache.put(request, response.clone());
        }
        done += 1;
        if (done % 20 === 0) {
            store.message = 'Картинки: ' + done + ' из ' + manifest.fileCount;
            render();
        }
    }
    store.message = 'Пакет картинок сохранён в приложении.';
}

function el(html) {
    const box = document.createElement('div');
    box.innerHTML = html.trim();
    return box.firstElementChild;
}

function setError(error) {
    store.error = error ? String(error.message || error) : '';
}

async function login(event) {
    event.preventDefault();
    const form = event.target;
    try {
        setError('');
        const data = await api('/auth/login', {
            method: 'POST',
            body: JSON.stringify({
                username: form.username.value,
                password: form.password.value
            })
        });
        saveTokens(data);
        await boot();
    } catch (error) {
        setError(error);
        render();
    }
}

async function logout() {
    try {
        await api('/auth/logout', {
            method: 'POST',
            body: JSON.stringify({ refreshToken: store.refresh })
        });
    } catch (ignored) {
    }
    clearTokens();
    store.me = null;
    stopBattle();
    render();
}

async function boot() {
    store.me = await api('/me');
    if (store.me.cardGameAccess) {
        if (!store.raceHint) {
            try { store.raceHint = await api('/races'); } catch (ignored) {}
        }
        if (store.me.needsFill) store.tab = 'deck';
        if (store.me.activePublicId) {
            store.battleId = store.me.activePublicId;
            store.tab = 'battle';
        }
    }
    render();
}

function resetChoice() {
    store.selectedActor = null;
    store.selectedSkill = null;
    store.selectedAction = null;
    store.skillOpen = false;
    store.spellOpen = false;
    store.inspected = null;
    store.defendMode = null;
    store.awaitingTarget = false;
    store.spellIndex = null;
    store.error = '';
}

function tabs() {
    if (!store.me || !store.me.cardGameAccess) return '';
    const items = [
        ['collection', 'Коллекция'],
        ['hero', 'Герой'],
        ['deck', 'Колода'],
        ['battle', 'Бой'],
        ['rating', 'Рейтинг']
    ];
    return `<nav class="tabs">${items.map(([id, label]) =>
        `<button class="${store.tab === id ? 'active' : ''}" data-tab="${id}">${label}</button>`
    ).join('')}</nav>`;
}

function barPct(value, max) {
    return Math.max(0, Math.min(100, Math.round((Number(value) || 0) * 100 / Math.max(1, Number(max) || 1))));
}

function vitalsHtml(card, battle) {
    const hp = battle ? card.hp : card.durability;
    const maxHp = battle ? card.maxHp : card.durability;
    const mana = battle ? (card.mana || 0) : (card.startMana || 3);
    const maxMana = battle ? (card.maxMana || 10) : (card.startMana || 3);
    const armorNow = Math.max(0, Number(card.endurance) || 0);
    const armorMax = Math.max(armorNow, Number(card.maxEndurance) || 0, battle ? 0 : armorNow);
    const armor = armorMax > 0
        ? `<div class="vital-bar vital-armor"><i style="width:${barPct(armorNow, armorMax)}%"></i><b>Броня ${battle ? armorNow + '/' + armorMax : armorNow}</b></div>`
        : '';
    const damage = card.attackMin != null ? `<div class="vital-damage-line">⚔ ${card.attackMin}–${card.attackMax}</div>` : '';
    return `<div class="vital-bars">
        <div class="vital-bar vital-hp"><i style="width:${barPct(hp, maxHp)}%"></i><b>HP ${hp}/${maxHp}</b></div>
        <div class="vital-bar vital-mana"><i style="width:${barPct(mana, maxMana)}%"></i><b>Мана ${mana}/${maxMana}</b></div>
        ${armor}${damage}
    </div>`;
}

function holdsMind(card) {
    return !!card && (Number(card.endurance) || 0) > 0;
}

function mindAction(kind) {
    return kind === 'CURSE' || kind === 'WEAKEN' || kind === 'DOT' || kind === 'STUN';
}

function raceHintButton(compact) {
    return compact
        ? `<button class="race-help" id="raceHintBtn" title="Круг рас" aria-label="Справка по расам">?</button>`
        : `<button class="secondary" id="raceHintBtn">Расы</button>`;
}

function overlayHtml() {
    if (store.raceOpen) return raceOverlay();
    if (store.skillOpen) return skillOverlay();
    if (store.spellOpen) return spellOverlay();
    return '';
}

function raceOrder(hint) {
    const grouped = [];
    (hint.cycles || []).forEach(cycle => (cycle || []).forEach(code => {
        if (!grouped.includes(code)) grouped.push(code);
    }));
    (hint.races || []).forEach(race => {
        if (!grouped.includes(race.code)) grouped.push(race.code);
    });
    return grouped;
}

function racePolygonSvg(hint, names) {
    const codes = raceOrder(hint);
    const cx = 260;
    const cy = 260;
    const radius = 168;
    const points = codes.map((code, index) => {
        const angle = -Math.PI / 2 + (index * 2 * Math.PI) / Math.max(1, codes.length);
        return {
            code,
            x: cx + Math.cos(angle) * radius,
            y: cy + Math.sin(angle) * radius,
            lx: cx + Math.cos(angle) * (radius + 42),
            ly: cy + Math.sin(angle) * (radius + 42)
        };
    });
    const byCode = {};
    points.forEach(point => { byCode[point.code] = point; });
    const arrows = (hint.advantages || []).map(row => {
        const from = byCode[row.attacker];
        const to = byCode[row.defender];
        if (!from || !to) return '';
        const dx = to.x - from.x;
        const dy = to.y - from.y;
        const length = Math.hypot(dx, dy) || 1;
        const pad = 22;
        return `<line x1="${from.x + dx / length * pad}" y1="${from.y + dy / length * pad}" x2="${to.x - dx / length * pad}" y2="${to.y - dy / length * pad}" stroke="#f0cc84" stroke-width="2" marker-end="url(#racePolyArrow)"></line>`;
    }).join('');
    const nodes = points.map(point =>
        `<circle cx="${point.x}" cy="${point.y}" r="16" fill="#2a2118" stroke="#f0cc84"></circle>
         <text x="${point.lx}" y="${point.ly + 4}" text-anchor="middle" fill="#f7efe4" font-size="13">${names[point.code] || point.code}</text>`
    ).join('');
    return `<svg class="race-polygon" viewBox="-24 -8 568 544" aria-hidden="true">
        <defs><marker id="racePolyArrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M 0 0 L 10 5 L 0 10 z" fill="#f0cc84"></path></marker></defs>
        <polygon points="${points.map(point => point.x + ',' + point.y).join(' ')}" fill="none" stroke="#6d5a3a" stroke-width="2"></polygon>
        ${arrows}${nodes}
    </svg>`;
}

function raceOverlay() {
    const hint = store.raceHint || { cycles: [], races: [], advantages: [], text: '', diceBonus: 2 };
    const names = {};
    (hint.races || []).forEach(race => { names[race.code] = race.name; });
    return `<div class="overlay${store.tab === 'battle' && store.battleId ? ' overlay-field' : ''}" id="raceOverlay">
        <div class="overlay-panel">
            <button class="secondary" id="closeRace">Закрыть</button>
            <h2>Круг рас</h2>
            <div class="race-cycles">${racePolygonSvg(hint, names)}</div>
            <p>${hint.text || ''} Стрелка идёт от атакующей расы к защищающейся: бонус +${hint.diceBonus || 2} к броску получает атакующий.</p>
        </div>
    </div>`;
}

function choiceKey(skill) {
    return String(skill.slot || skill.defendKey || skill.skillType || '');
}

function choiceOverlay(id, title, cards, attr) {
    const inspected = store.inspected == null ? null : cards[store.inspected];
    return `<div class="overlay overlay-choice" id="${id}">
        <div class="overlay-panel overlay-full">
            <h2>${title}</h2>
            <div class="overlay-cards overlay-cards-full">
                ${cards.map((card, index) => `
                    <button class="skill ${store.inspected === index ? 'inspected' : ''}" ${attr}="${index}">
                        <img data-asset="${card.assetKey || ''}" alt="">
                        <strong>${card.name || ''}</strong>
                        <div class="muted">${card.brief || card.effect || ((card.manaCost || 0) + ' манны')}</div>
                    </button>
                `).join('')}
            </div>
            <p class="choice-desc">${inspected ? ((inspected.name || '') + ' · ' + (inspected.effect || inspected.brief || inspected.description || '')) : 'Нажмите карту, чтобы прочитать описание'}</p>
            <div class="row choice-actions">
                <button id="confirmChoice" ${inspected ? '' : 'disabled'}>Подтвердить</button>
                <button class="secondary" id="cancelChoice">Отменить</button>
            </div>
        </div>
    </div>`;
}

function skillOverlay() {
    const board = ((store.battle && store.battle.me && store.battle.me.board) || []);
    const actor = board[store.selectedActor] || {};
    const defend = store.battle && store.battle.phase === 'DEFEND';
    const skills = defend
        ? defendChoices(actor)
        : (actor.skills || []);
    return choiceOverlay('skillOverlay', `${actor.name || 'Карта'}: ${defend ? 'защита' : 'навыки'}`, skills, 'data-inspect-skill');
}

function spellOverlay() {
    const spells = ((store.battle && store.battle.me && store.battle.me.spellHand) || []);
    return choiceOverlay('spellOverlay', 'Заклинания', spells, 'data-inspect-spell');
}

function defendChoices(actor) {
    const rows = (actor.skills || []).filter(skill => skill.skillType === 'HEAL').map(skill => Object.assign({ defendKey: 'HEAL' }, skill));
    rows.push({ slot: 0, name: 'Усилить защиту', skillType: 'BUFF', defendKey: 'BUFF', manaCost: 3, effect: 'Защита +2 · 3 манны', assetKey: actor.assetKey || '' });
    rows.push({ slot: 0, name: 'Встать на защиту', skillType: 'PROTECT', defendKey: 'PROTECT', manaCost: 5, effect: 'Принять удар · 5 манны', assetKey: actor.assetKey || '' });
    return rows;
}

function battleOpen() {
    return store.tab === 'battle' && !!store.battleId;
}

function shell(content, home = false) {
    const battle = battleOpen();
    return `
        <main class="wrap ${battle ? 'battle-only' : ''}">
            ${battle ? '' : `<div class="top">
                <div class="brand">Этот жестокий мир</div>
                <div class="row">
                    ${store.me && !home ? '<button class="secondary" id="goHome">На главную</button>' : ''}
                    ${store.me && store.me.cardGameAccess ? raceHintButton() : ''}
                    ${store.me ? `<button class="secondary" id="logout">Выход</button>` : ''}
                </div>
            </div>`}
            ${store.error && !battle ? `<p class="error">${store.error}</p>` : ''}
            ${store.message ? `<p class="ok">${store.message}</p>` : ''}
            <div class="page">${content}</div>
        </main>
        ${overlayHtml()}
    `;
}

function loginView() {
    return `
        <main class="wrap">
            <div class="login-grid">
                <div>
                    <h1>Этот жестокий мир</h1>
                    <p class="muted">Тот же логин и пароль, что на сайте.</p>
                </div>
                <form id="loginForm" class="panel">
                    <label>Логин, почта или Telegram @username</label>
                    <input name="username" required>
                    <label>Пароль</label>
                    <input name="password" type="password" required>
                    ${store.error ? `<p class="error">${store.error}</p>` : ''}
                    <button type="submit">Войти</button>
                </form>
            </div>
        </main>
    `;
}

function buyView() {
    return shell(`
        <section class="panel">
            <h1>Нужен доступ</h1>
            <p>Купите доступ к «Этому жестокому миру» на сайте, затем вернитесь в приложение. Аккаунт тот же.</p>
            <p><a href="/cards" style="color:var(--gold)">Открыть оплату на сайте</a></p>
        </section>
    `);
}

async function collectionView() {
    const data = await api('/collection');
    store.raceHint = data.raceHint || store.raceHint;
    if (data.needsFill) {
        store.tab = 'deck';
        return deckView();
    }
    const shown = pageSlice(data.cards, 'collection');
    return shell(`
        <div class="home">
        <div>
            <h1>Коллекция</h1>
            <p class="muted">${store.me.username} · рейтинг ${store.me.rating}</p>
        </div>
        <div class="grid" data-fit="collection">
            ${shown.items.map(card => `
                <article class="hero-card" data-card="${card.playerCardId}">
                    <img data-asset="${card.assetKey || ''}" alt="">
                    <div class="meta">
                        <strong>${card.name}</strong>
                        <div class="muted">${card.raceName} · ${card.className} · ${card.rarityLabel}</div>
                        ${vitalsHtml(card, false)}
                    </div>
                </article>
            `).join('')}
        </div>
        ${pagerHtml('collection', shown.page, shown.pages)}
        <div class="home-nav">
            <button class="secondary" data-tab="hero">Герой</button>
            <button class="secondary" data-tab="deck">Колода</button>
            <button class="secondary" data-tab="battle">Бой</button>
            <button class="secondary" data-tab="rating">Рейтинг</button>
        </div>
        </div>
    `, true);
}

async function cardView(id) {
    const data = await api('/cards/' + id);
    const card = data.card;
    store.tab = 'collection';
    const skills = pageSlice(card.skills || [], 'skills');
    return shell(`
        <button class="secondary" data-tab="collection">Назад</button>
        <article class="card-layout">
            <img class="face" data-asset="${card.assetKey || ''}" alt="">
            <div>
                <h1>${card.name}</h1>
                <p>Редкость: <strong>${card.rarityLabel}</strong></p>
                <p class="muted">${card.raceName} · ${card.className} · ${card.stars}★</p>
                ${vitalsHtml(card, false)}
                <div class="skills" data-fit="skills">
                    ${skills.items.map(skill => `
                        <div class="skill">
                            <img data-asset="${skill.assetKey || ''}" alt="">
                            <strong>${skill.open ? skill.name : 'Закрыто'}</strong>
                            <div class="muted">${skill.open ? (skill.brief || skill.effect || '') : skill.slot + '★'}</div>
                        </div>
                    `).join('')}
                </div>
                ${pagerHtml('skills', skills.page, skills.pages)}
                <div class="row">
                    ${card.canMerge ? `<button data-act="merge" data-id="${card.playerCardId}">Слить копии</button>` : ''}
                    ${card.canTrain ? `<button data-act="train" data-id="${card.playerCardId}">Обучить</button>` : ''}
                    ${card.canConvert ? `<button class="secondary" data-act="convert" data-id="${card.playerCardId}">Копия в опыт</button>` : ''}
                </div>
                ${card.mainHero ? heroTree(data.heroTree, card.playerCardId) : ''}
            </div>
        </article>
    `);
}

function heroTree(tree, cardId) {
    if (!tree) return '';
    return `<section class="panel"><h2>Дерево героя · очки ${tree.skillPoints}</h2>
        ${(tree.branches || []).map(branch => `
            <p><strong>${branch.name}</strong> · ранг ${branch.rank}
            ${branch.rank < 3 ? `<button data-upgrade="${branch.code}" data-id="${cardId}">Улучшить за ${branch.nextCost}</button>` : ''}</p>
        `).join('')}
    </section>`;
}

async function heroView() {
    const data = await api('/hero');
    return cardView(data.card.playerCardId);
}

async function deckView() {
    const me = await api('/me');
    store.me = me;
    if (me.needsFill) {
        const draft = await api('/draft');
        const shown = pageSlice(draft.offer || [], 'draft');
        return shell(`
            <h1>${draft.refill ? 'Добор карт' : 'Стартовые карты'}</h1>
            <p class="muted">Откройте ${draft.cardsNeeded}. Уже открыто ${draft.openedCount}.</p>
            <div class="draft-pane">
            <div class="draft" data-fit="draft">
                ${shown.items.map(card => card.opened
                    ? `<article class="hero-card"><img data-asset="${card.assetKey || ''}" alt=""><div class="meta">${card.name}</div></article>`
                    : `<button class="closed" data-draft="${card.slot}">Карта</button>`
                ).join('')}
            </div>
            ${pagerHtml('draft', shown.page, shown.pages)}
            </div>
        `);
    }
    const data = await api('/deck');
    if (!store.deckCards) store.deckCards = new Set((data.deck || []).map(card => card.playerCardId));
    if (!store.deckSpells) store.deckSpells = new Set((data.spellDeck || []).map(spell => spell.playerSpellId));
    const heroes = pageSlice(data.collection || [], 'deck');
    const spells = pageSlice(data.spells || [], 'spells');
    return shell(`
        <div class="deck-head">
            <h1>Колода · 5 героев и до 10 заклинаний</h1>
            ${pagerHtml('deck', heroes.page, heroes.pages)}
            ${pagerHtml('spells', spells.page, spells.pages)}
        </div>
        <form id="deckForm">
            <div class="grid" data-fit="deck">
                ${heroes.items.map(card => `
                    <label class="hero-card">
                        <img data-asset="${card.assetKey || ''}" alt="">
                        <div class="meta">
                            <input type="checkbox" name="card" value="${card.playerCardId}" ${store.deckCards.has(card.playerCardId) ? 'checked' : ''}>
                            ${card.name}
                            ${vitalsHtml(card, false)}
                        </div>
                    </label>
                `).join('')}
            </div>
            <div class="deck-spells" data-fit="spells">
            <p class="muted">Заклинания: до 10. В бой попадут только выбранные.</p>
            ${spells.items.map(spell => `
                <label class="spell-card ${store.deckSpells.has(spell.playerSpellId) ? 'selected' : ''}">
                    <input type="checkbox" name="spell" value="${spell.playerSpellId}" ${store.deckSpells.has(spell.playerSpellId) ? 'checked' : ''}>
                    <img data-asset="${spell.assetKey || ''}" alt="">
                    <span>${spell.name} · ${spell.manaCost}</span>
                </label>
            `).join('')}
            </div>
            <button type="submit">Сохранить колоду</button>
        </form>
    `);
}

async function lobbyView() {
    if (store.battleId) return battleView();
    const data = await api('/lobby');
    if (data.activePublicId) {
        store.battleId = data.activePublicId;
        return battleView();
    }
    return shell(`
        <h1>Бой</h1>
        <p class="muted">Рейтинг ${data.rating}. ${data.queued ? 'Вы в очереди.' : 'Можно искать соперника.'}</p>
        <div class="row">
            <button id="practice">Тренировка</button>
            <button id="find">${data.queued ? 'Проверить поиск' : 'Найти соперника'}</button>
            ${data.queued ? '<button class="secondary" id="leaveQueue">Выйти из очереди</button>' : ''}
        </div>
        <div class="lobby-list" data-fit="lobby">
        ${lobbyRows(data)}
        </div>
    `);
}

function lobbyRows(data) {
    const rows = [
        ...(data.incoming || []).map(row => ({ kind: 'incoming', row })),
        ...(data.neighbors || []).map(row => ({ kind: 'neighbor', row }))
    ];
    const shown = pageSlice(rows, 'lobby');
    if (!rows.length) return '<p class="muted">Вызовов и соперников рядом нет.</p>' + pagerHtml('lobby', 0, 1);
    return shown.items.map(item => item.kind === 'incoming'
        ? `<p>${item.row.username} <button data-accept="${item.row.userId}">Принять</button></p>`
        : `<p>${item.row.username} · ${item.row.rating} <button class="secondary" data-challenge="${item.row.userId}">Вызвать</button></p>`
    ).join('') + pagerHtml('lobby', shown.page, shown.pages);
}

const appGuardEntrance = new Map();
const appGuardEntranceTimers = new Map();

function appLayoutRect(node) {
    let left = 0;
    let top = 0;
    let el = node;
    while (el) {
        left += el.offsetLeft;
        top += el.offsetTop;
        el = el.offsetParent;
    }
    return { left, top, width: node.offsetWidth, height: node.offsetHeight };
}

function placeAppGuards() {
    const guards = [...document.querySelectorAll('.fighter.guarding')];
    document.querySelectorAll('.fighter').forEach(node => {
        if (node.classList.contains('guarding')) return;
        if (!node.style.transform && !appGuardEntrance.has(node.dataset.cardId)) return;
        node.style.transition = 'none';
        node.style.transform = '';
        node.style.zIndex = '';
        node.dataset.guardHeld = '';
        appGuardEntrance.delete(node.dataset.cardId);
    });
    if (!guards.length) appGuardEntrance.clear();
    guards.forEach(guard => {
        const target = guard.dataset.guarding
            ? document.querySelector('.fighter[data-card-id="' + guard.dataset.guarding + '"]')
            : null;
        if (!target || target === guard) return;
        const from = appLayoutRect(guard);
        const to = appLayoutRect(target);
        const dx = (to.left + to.width / 2) - (from.left + from.width / 2);
        const step = Math.max(14, Math.round(to.height * 0.28));
        const dy = (to.top + to.height / 2) - (from.top + from.height / 2)
            + (guard.dataset.side === 'ALLY' ? -step : step);
        const transform = 'translate(' + Math.round(dx) + 'px,' + Math.round(dy) + 'px)';
        const cardId = guard.dataset.cardId;
        const phase = appGuardEntrance.get(cardId);
        const held = guard.dataset.guardHeld === '1';
        guard.style.zIndex = '8';
        target.style.zIndex = '2';
        if (guard.style.transform === transform) {
            guard.dataset.guardHeld = '1';
            if (phase !== 'moving') appGuardEntrance.set(cardId, 'placed');
            return;
        }
        const animate = !phase || (phase === 'moving' && held);
        guard.style.transition = animate ? '' : 'none';
        guard.style.transform = transform;
        guard.dataset.guardHeld = '1';
        if (animate) {
            appGuardEntrance.set(cardId, 'moving');
            clearTimeout(appGuardEntranceTimers.get(cardId));
            appGuardEntranceTimers.set(cardId, setTimeout(() => {
                if (appGuardEntrance.get(cardId) === 'moving') appGuardEntrance.set(cardId, 'placed');
            }, 460));
        } else {
            appGuardEntrance.set(cardId, 'placed');
        }
    });
}

function threatenedSlot(side, slot) {
    const pending = store.battle && store.battle.pending;
    const phase = store.battle && store.battle.phase;
    if (!pending || pending.hostile === false || (phase !== 'DEFEND' && phase !== 'ROLL')) return false;
    const targetSide = pending.targetSide === 'ALLY' ? 'ALLY' : 'ENEMY';
    return targetSide === side && Number(pending.targetSlot) === slot;
}

function battleVitalsHtml(card) {
    const hp = card.hp || 0;
    const maxHp = card.maxHp || 1;
    const mana = card.mana || 0;
    const maxMana = card.maxMana || 1;
    const armorNow = Math.max(0, Number(card.endurance) || 0);
    const armorMax = Math.max(armorNow, Number(card.maxEndurance) || 0);
    return `<div class="corner-vitals">
        <span class="corner-stat hp" title="HP ${hp}/${maxHp}"><b>HP</b><i>${hp}</i><em style="width:${barPct(hp, maxHp)}%"></em></span>
        <span class="corner-stat mana" title="Мана ${mana}/${maxMana}"><b>Мана</b><i>${mana}</i><em style="width:${barPct(mana, maxMana)}%"></em></span>
        ${armorMax > 0 ? `<span class="corner-stat armor" title="Броня ${armorNow}/${armorMax}"><b>Броня</b><i>${armorNow}</i><em style="width:${barPct(armorNow, armorMax)}%"></em></span>` : ''}
        ${card.attackMin != null ? `<span class="corner-damage" title="Урон ${card.attackMin}–${card.attackMax}">⚔ ${card.attackMin}–${card.attackMax}</span>` : ''}
    </div>`;
}

function fighterHtml(fighter, side, slot) {
    if (!fighter) return '<div class="fighter empty"></div>';
    const dead = fighter.hp <= 0;
    const key = dead ? (fighter.deadAssetKey || fighter.assetKey) : (fighter.hp * 2 <= fighter.maxHp ? (fighter.woundedAssetKey || fighter.assetKey) : fighter.assetKey);
    const selected = side === 'ALLY' && store.selectedActor === slot;
    const guarding = fighter.guardingCardId ? ' guarding' : '';
    const guarded = fighter.guardedByCardId ? ' guarded' : '';
    const threatened = threatenedSlot(side, slot) ? ' threatened' : '';
    return `<button class="fighter ${dead ? 'dead' : ''} ${selected ? 'selected' : ''}${guarding}${guarded}${threatened}" data-side="${side}" data-slot="${slot}" data-card-id="${fighter.playerCardId || ''}" data-guarding="${fighter.guardingCardId || ''}">
        <img data-asset="${key || ''}" alt="">
        <div class="face-meta"><strong>${fighter.name}</strong></div>
        ${battleVitalsHtml(fighter)}
        ${threatened ? '<span class="attack-mark">Под атакой</span>' : ''}
    </button>`;
}

async function battleView() {
    if (!store.battle) {
        store.battle = await api('/battles/' + store.battleId);
        store.lastEventSeq = store.battle.eventSeq || 0;
        store.shownClashKey = clashKey(store.battle.lastClash);
        store.battleReady = true;
    }
    const state = store.battle;
    startBattlePoll();
    if (state.phase === 'ROLL') store.awaitingTarget = false;
    if (state.phase === 'DEFEND' && !store.defendMode && store.selectedAction !== 'SPELL') store.awaitingTarget = false;
    const hint = store.error
        ? store.error
        : store.awaitingTarget
            ? 'Выберите цель. Проклятие проходит только по карте без брони.'
            : (state.myTurn ? (state.phase === 'DEFEND' ? 'Выберите защиту.' : 'Нажмите свою карту и выберите навык.') : 'Ход соперника.');
    return shell(`
        <div class="battle-screen">
            ${raceHintButton(true)}
            <div class="battle-zone enemy">
                <div class="board">${(state.enemy.board || []).map((fighter, slot) => fighterHtml(fighter, 'ENEMY', slot)).join('')}</div>
            </div>
            <div class="battle-mid">
                <span>${state.phase} · ${Math.ceil((state.remainingMs || 0) / 1000)} с</span>
                <span>${hint}</span>
                ${store.awaitingTarget || store.selectedActor != null || store.selectedAction === 'SPELL' ? '<button class="secondary compact" id="cancelChoiceNow">Отменить</button>' : ''}
                <span>Манна ${state.me.mana}/${state.me.maxMana}</span>
                ${state.status === 'FINISHED' ? '' : '<button class="secondary compact" id="giveUp">Сдаться</button>'}
            </div>
            <div class="battle-zone ally">
                <div class="board">${(state.me.board || []).map((fighter, slot) => fighterHtml(fighter, 'ALLY', slot)).join('')}</div>
            </div>
            <div class="sprite-layer" id="spriteLayer"></div>
            <div class="dice-stage" id="diceStage" hidden></div>
            <div class="row spell-hand">
                ${(state.me.spellHand || []).length ? '<button class="secondary" id="openSpells">Заклинания</button>' : ''}
                ${state.phase === 'DEFEND' && state.myTurn ? '<button class="secondary" data-defend="SKIP">Пропустить</button>' : ''}
                ${state.phase === 'ROLL' && state.myTurn ? '<button id="roll">Бросить кубики</button>' : ''}
                ${state.phase === 'PURSUIT' && state.myTurn ? '<button id="pursue">Преследовать</button> <button class="secondary" id="release">Отпустить</button>' : ''}
                ${state.status === 'FINISHED' ? dropBar(state) : ''}
            </div>
        </div>
    `);
}

function dropBar(state) {
    const drop = state.drop || {};
    if (drop.offers && drop.offers.length) {
        return `<div class="panel"><h2>Награда</h2>${drop.offers.map((card, slot) =>
            `<button data-pick="${slot}">${card.name || 'Карта'}</button>`).join('')}
            <button class="secondary" id="convertDrop">Дубль в опыт</button></div>`;
    }
    return '<button id="leaveBattle">На главную</button>';
}

async function ratingView() {
    const data = await api('/rating');
    const shown = pageSlice(data.players || [], 'rating');
    return shell(`
        <h1>Рейтинг</h1>
        <div class="rating-pane">
        <div class="rating-list" data-fit="rating">${shown.items.map(row => `<article class="panel">${row.username} · ${row.rating} · ${row.wins}/${row.losses}</article>`).join('')}</div>
        ${pagerHtml('rating', shown.page, shown.pages)}
        </div>
    `);
}

async function render() {
    const root = document.getElementById('app');
    try {
        if (!store.access) {
            root.innerHTML = loginView();
        } else if (!store.me) {
            await boot();
            return;
        } else if (!store.me.cardGameAccess) {
            root.innerHTML = buyView();
        } else if (store.cardId) {
            root.innerHTML = await cardView(store.cardId);
        } else if (store.tab === 'hero') {
            root.innerHTML = await heroView();
        } else if (store.tab === 'deck') {
            root.innerHTML = await deckView();
        } else if (store.tab === 'battle') {
            root.innerHTML = await lobbyView();
        } else if (store.tab === 'rating') {
            root.innerHTML = await ratingView();
        } else {
            root.innerHTML = await collectionView();
        }
        bind(root);
        await paintImages(root);
        placeAppGuards();
        if (battleOpen() && !store.diceTumbling) showAppDice(store.battle);
        if ((store.pageFitDepth || 0) < 3 && syncPagedLayout()) {
            store.pageFitDepth = (store.pageFitDepth || 0) + 1;
            try {
                return await render();
            } finally {
                store.pageFitDepth = 0;
            }
        }
        store.pageFitDepth = 0;
    } catch (error) {
        if (String(error.message || '').includes('Войдите') || String(error.message || '').includes('логин')) {
            clearTokens();
            store.me = null;
        }
        setError(error);
        root.innerHTML = store.access ? shell(`<p class="error">${store.error}</p>`) : loginView();
        bind(root);
    }
}

function startBattlePoll() {
    if (store.poll) return;
    store.poll = setInterval(async () => {
        if (store.tab !== 'battle' || !store.battleId) return;
        try {
            const battleId = store.battleId;
            const state = await api('/battles/' + battleId);
            if (store.tab !== 'battle' || store.battleId !== battleId) return;
            await applyAppBattle(state);
        } catch (ignored) {
        }
    }, 2000);
}

function stopBattle() {
    if (store.poll) clearInterval(store.poll);
    store.poll = null;
    store.battleId = null;
    store.battle = null;
    store.battleReady = false;
    store.animating = false;
    store.pendingBattle = null;
    store.lastEventSeq = 0;
    store.shownClashKey = '';
}

function rememberDeck(root) {
    if (!store.deckCards || !store.deckSpells) return;
    root.querySelectorAll('#deckForm input[name=card]').forEach(input => {
        const id = Number(input.value);
        if (input.checked) store.deckCards.add(id);
        else store.deckCards.delete(id);
    });
    root.querySelectorAll('#deckForm input[name=spell]').forEach(input => {
        const id = Number(input.value);
        if (input.checked) store.deckSpells.add(id);
        else store.deckSpells.delete(id);
    });
}

function syncPagedLayout() {
    const specs = [
        ['collection', '[data-fit="collection"]', 5, 132],
        ['deck', '[data-fit="deck"]', 5, 120],
        ['draft', '[data-fit="draft"]', 6, 88],
        ['rating', '[data-fit="rating"]', 3, 40]
    ];
    let changed = false;
    specs.forEach(([key, selector, cols, minH]) => {
        const node = document.querySelector(selector);
        if (!node || node.clientHeight < 8) return;
        const size = fitPageSize(node.clientHeight, cols, minH);
        if (store.pageSize[key] !== size) {
            store.pageSize[key] = size;
            changed = true;
        }
    });
    const spells = document.querySelector('[data-fit="spells"]');
    if (spells && spells.clientWidth > 8) {
        const size = Math.max(1, Math.floor((spells.clientWidth + 4) / 68));
        spells.style.gridTemplateColumns = 'repeat(' + size + ', minmax(0, 1fr))';
        if (store.pageSize.spells !== size) {
            store.pageSize.spells = size;
            changed = true;
        }
    }
    const lobby = document.querySelector('[data-fit="lobby"]');
    if (lobby && lobby.clientHeight > 8) {
        const size = Math.max(1, Math.floor(lobby.clientHeight / 34));
        if (store.pageSize.lobby !== size) {
            store.pageSize.lobby = size;
            changed = true;
        }
    }
    const skills = document.querySelector('[data-fit="skills"]');
    if (skills && skills.clientWidth > 8) {
        const size = Math.max(1, Math.floor((skills.clientWidth + 8) / 100));
        if (store.pageSize.skills !== size) {
            store.pageSize.skills = size;
            changed = true;
        }
    }
    return changed;
}

function bind(root) {
    const loginForm = root.querySelector('#loginForm');
    if (loginForm) loginForm.addEventListener('submit', login);
    const logoutBtn = root.querySelector('#logout');
    if (logoutBtn) logoutBtn.addEventListener('click', logout);
    const goHome = root.querySelector('#goHome');
    if (goHome) goHome.addEventListener('click', () => {
        store.tab = 'collection';
        store.cardId = null;
        store.error = '';
        store.raceOpen = false;
        store.deckCards = null;
        store.deckSpells = null;
        resetChoice();
        stopBattle();
        render();
    });
    root.querySelectorAll('[data-tab]').forEach(button => button.addEventListener('click', () => {
        store.tab = button.dataset.tab;
        store.cardId = null;
        store.error = '';
        store.raceOpen = false;
        if (store.tab !== 'deck') {
            store.deckCards = null;
            store.deckSpells = null;
        }
        resetChoice();
        if (store.tab !== 'battle') stopBattle();
        render();
    }));
    const raceHintBtn = root.querySelector('#raceHintBtn');
    if (raceHintBtn) raceHintBtn.addEventListener('click', async () => {
        if (!store.raceHint) {
            try { store.raceHint = await api('/races'); } catch (error) { setError(error); }
        }
        store.raceOpen = true;
        render();
    });
    const closeRace = root.querySelector('#closeRace');
    if (closeRace) closeRace.addEventListener('click', () => {
        store.raceOpen = false;
        render();
    });
    const raceOverlay = root.querySelector('#raceOverlay');
    if (raceOverlay) raceOverlay.addEventListener('click', event => {
        if (event.target === raceOverlay) {
            store.raceOpen = false;
            render();
        }
    });
    const skillChoices = () => {
        const actor = ((store.battle && store.battle.me && store.battle.me.board) || [])[store.selectedActor] || {};
        return store.battle && store.battle.phase === 'DEFEND' ? defendChoices(actor) : (actor.skills || []);
    };
    const confirmSkill = () => {
        const skills = skillChoices();
        const skill = skills[store.inspected];
        if (!skill) return;
        store.skillOpen = false;
        store.inspected = null;
        store.selectedSkill = skill.slot;
        store.selectedAction = skill.skillType;
        store.defendMode = skill.defendKey || null;
        store.awaitingTarget = true;
        render();
    };
    const confirmSpell = () => {
        if (store.inspected == null) return;
        store.spellOpen = false;
        store.spellIndex = store.inspected;
        store.selectedAction = 'SPELL';
        store.selectedSkill = store.inspected;
        store.inspected = null;
        store.awaitingTarget = true;
        render();
    };
    root.querySelectorAll('[data-inspect-skill]').forEach(button => button.addEventListener('click', () => {
        const index = Number(button.dataset.inspectSkill);
        if (store.inspected === index) confirmSkill();
        else {
            store.inspected = index;
            render();
        }
    }));
    root.querySelectorAll('[data-inspect-spell]').forEach(button => button.addEventListener('click', () => {
        const index = Number(button.dataset.inspectSpell);
        if (store.inspected === index) confirmSpell();
        else {
            store.inspected = index;
            render();
        }
    }));
    const confirmChoice = root.querySelector('#confirmChoice');
    if (confirmChoice) confirmChoice.addEventListener('click', () => {
        if (store.spellOpen) confirmSpell();
        else confirmSkill();
    });
    const cancelChoice = root.querySelector('#cancelChoice');
    if (cancelChoice) cancelChoice.addEventListener('click', () => {
        if (store.inspected != null) {
            store.inspected = null;
            render();
            return;
        }
        resetChoice();
        render();
    });
    root.querySelectorAll('[data-card]').forEach(card => card.addEventListener('click', () => {
        store.cardId = card.dataset.card;
        store.pages.skills = 0;
        render();
    }));
    root.querySelectorAll('[data-page]').forEach(button => button.addEventListener('click', () => {
        rememberDeck(root);
        const key = button.dataset.page;
        store.pages[key] = Math.max(0, (store.pages[key] || 0) + Number(button.dataset.dir));
        render();
    }));
    root.querySelectorAll('#deckForm input[name=card], #deckForm input[name=spell]').forEach(input => input.addEventListener('change', () => {
        rememberDeck(root);
        if (input.name === 'spell' && store.deckSpells && store.deckSpells.size > 10) {
            input.checked = false;
            store.deckSpells.delete(Number(input.value));
        }
        if (input.name === 'card' && store.deckCards && store.deckCards.size > 5) {
            input.checked = false;
            store.deckCards.delete(Number(input.value));
        }
        input.closest('.spell-card, .hero-card')?.classList.toggle('selected', input.checked);
    }));
    root.querySelectorAll('[data-draft]').forEach(button => button.addEventListener('click', async () => {
        try {
            await api('/draft/open', { method: 'POST', body: JSON.stringify({ slot: Number(button.dataset.draft) }) });
            render();
        } catch (error) { setError(error); render(); }
    }));
    const deckForm = root.querySelector('#deckForm');
    if (deckForm) deckForm.addEventListener('submit', async event => {
        event.preventDefault();
        rememberDeck(deckForm);
        const cardIds = [...(store.deckCards || [])];
        const spellIds = [...(store.deckSpells || [])].slice(0, 10);
        try {
            await api('/deck', { method: 'PUT', body: JSON.stringify({ cardIds, spellIds }) });
            store.deckCards = null;
            store.deckSpells = null;
            store.message = 'Колода сохранена.';
            render();
        } catch (error) { setError(error); render(); }
    });
    root.querySelectorAll('[data-act]').forEach(button => button.addEventListener('click', async () => {
        try {
            await api('/cards/' + button.dataset.id + '/' + button.dataset.act, { method: 'POST', body: '{}' });
            render();
        } catch (error) { setError(error); render(); }
    }));
    root.querySelectorAll('[data-upgrade]').forEach(button => button.addEventListener('click', async () => {
        try {
            await api('/hero/upgrade', { method: 'POST', body: JSON.stringify({ cardId: Number(button.dataset.id), branch: button.dataset.upgrade }) });
            render();
        } catch (error) { setError(error); render(); }
    }));
    const practice = root.querySelector('#practice');
    if (practice) practice.addEventListener('click', async () => {
        const data = await api('/lobby/practice', { method: 'POST', body: '{}' });
        store.battleId = data.publicId;
        render();
    });
    const find = root.querySelector('#find');
    if (find) find.addEventListener('click', async () => {
        const data = await api('/lobby/find', { method: 'POST', body: '{}' });
        if (data.publicId) store.battleId = data.publicId;
        render();
    });
    const leaveQueue = root.querySelector('#leaveQueue');
    if (leaveQueue) leaveQueue.addEventListener('click', async () => {
        await api('/lobby/leave', { method: 'POST', body: '{}' });
        render();
    });
    root.querySelectorAll('[data-challenge]').forEach(button => button.addEventListener('click', async () => {
        const data = await api('/lobby/challenge', { method: 'POST', body: JSON.stringify({ targetId: Number(button.dataset.challenge) }) });
        if (data.publicId) store.battleId = data.publicId;
        render();
    }));
    root.querySelectorAll('[data-accept]').forEach(button => button.addEventListener('click', async () => {
        const data = await api('/lobby/accept', { method: 'POST', body: JSON.stringify({ challengerId: Number(button.dataset.accept) }) });
        store.battleId = data.publicId;
        render();
    }));
    root.querySelectorAll('[data-side]').forEach(button => button.addEventListener('click', async () => {
        const side = button.dataset.side;
        const slot = Number(button.dataset.slot);
        const state = store.battle || {};
        if (store.animating || !state.myTurn || state.status !== 'ACTIVE') return;
        if (store.selectedAction === 'SPELL' && store.spellIndex != null) {
            const spell = ((state.me && state.me.spellHand) || [])[store.spellIndex];
            if (!spell) return;
            if (spell.spellType === 'HEAL' && side !== 'ALLY') return;
            if (spell.spellType !== 'HEAL' && side !== 'ENEMY') return;
            const enemy = ((state.enemy && state.enemy.board) || [])[slot];
            if (mindAction(spell.spellType) && holdsMind(enemy)) {
                setError(new Error('Броня держит разум. Сначала снимите броню.'));
                render();
                return;
            }
            store.error = '';
            try {
                const next = await api('/battles/' + store.battleId + '/spell', {
                    method: 'POST',
                    body: JSON.stringify({ handIndex: store.spellIndex, targetSide: side, targetSlot: slot })
                });
                resetChoice();
                await applyAppBattle(next);
            } catch (error) { setError(error); render(); }
            return;
        }
        if (state.phase === 'DECLARE' && !store.awaitingTarget) {
            if (side !== 'ALLY') return;
            store.selectedActor = slot;
            store.skillOpen = true;
            store.spellOpen = false;
            store.inspected = null;
            store.awaitingTarget = false;
            render();
            return;
        }
        if (state.phase === 'DEFEND' && !store.awaitingTarget) {
            if (side !== 'ALLY') return;
            store.selectedActor = slot;
            store.skillOpen = true;
            store.spellOpen = false;
            store.inspected = null;
            render();
            return;
        }
        if (!store.awaitingTarget) return;
        const heal = store.selectedAction === 'HEAL' || store.defendMode === 'HEAL' || store.defendMode === 'BUFF' || store.defendMode === 'PROTECT';
        if (heal && side !== 'ALLY') return;
        if (!heal && side !== 'ENEMY') return;
        const enemy = ((state.enemy && state.enemy.board) || [])[slot];
        if (mindAction(store.selectedAction) && holdsMind(enemy)) {
            setError(new Error('Броня держит разум. Сначала снимите броню.'));
            render();
            return;
        }
        try {
            let next;
            if (state.phase === 'DEFEND') {
                next = await api('/battles/' + store.battleId + '/defend', {
                    method: 'POST',
                    body: JSON.stringify({
                        action: store.defendMode || 'HEAL',
                        actorSlot: store.selectedActor,
                        skillSlot: store.selectedSkill || 0,
                        targetSide: 'ALLY',
                        targetSlot: slot
                    })
                });
            } else {
                next = await api('/battles/' + store.battleId + '/play', {
                    method: 'POST',
                    body: JSON.stringify({
                        actorSlot: store.selectedActor,
                        action: store.selectedAction || 'ATTACK',
                        skillSlot: store.selectedSkill,
                        targetSide: heal ? 'ALLY' : 'ENEMY',
                        targetSlot: slot
                    })
                });
            }
            resetChoice();
            await applyAppBattle(next);
        } catch (error) { setError(error); render(); }
    }));
    const openSpells = root.querySelector('#openSpells');
    if (openSpells) openSpells.addEventListener('click', () => {
        if (store.animating || !store.battle || !store.battle.myTurn || store.battle.phase === 'ROLL' || store.battle.phase === 'PURSUIT') return;
        store.spellOpen = true;
        store.skillOpen = false;
        store.inspected = null;
        render();
    });
    const cancelChoiceNow = root.querySelector('#cancelChoiceNow');
    if (cancelChoiceNow) cancelChoiceNow.addEventListener('click', () => {
        resetChoice();
        render();
    });
    root.querySelectorAll('[data-defend]').forEach(button => button.addEventListener('click', async () => {
        try {
            const next = await api('/battles/' + store.battleId + '/defend', {
                method: 'POST',
                body: JSON.stringify({
                    action: button.dataset.defend,
                    actorSlot: 0,
                    skillSlot: 0,
                    targetSide: 'ALLY',
                    targetSlot: 0
                })
            });
            resetChoice();
            await applyAppBattle(next);
        } catch (error) { setError(error); render(); }
    }));
    const roll = root.querySelector('#roll');
    if (roll) roll.addEventListener('click', async () => {
        if (store.animating) return;
        startAppDiceTumble();
        const next = await api('/battles/' + store.battleId + '/roll', { method: 'POST', body: '{}' });
        await applyAppBattle(next);
    });
    const pursue = root.querySelector('#pursue');
    if (pursue) pursue.addEventListener('click', async () => {
        await applyAppBattle(await api('/battles/' + store.battleId + '/pursuit', { method: 'POST', body: JSON.stringify({ choice: 'PURSUE' }) }));
    });
    const release = root.querySelector('#release');
    if (release) release.addEventListener('click', async () => {
        await applyAppBattle(await api('/battles/' + store.battleId + '/pursuit', { method: 'POST', body: JSON.stringify({ choice: 'RELEASE' }) }));
    });
    const giveUp = root.querySelector('#giveUp');
    if (giveUp) giveUp.addEventListener('click', async () => {
        await applyAppBattle(await api('/battles/' + store.battleId + '/give-up', { method: 'POST', body: '{}' }));
    });
    root.querySelectorAll('[data-pick]').forEach(button => button.addEventListener('click', async () => {
        await api('/battles/' + store.battleId + '/pick', { method: 'POST', body: JSON.stringify({ slot: Number(button.dataset.pick) }) });
        stopBattle();
        store.tab = 'collection';
        render();
    }));
    const convertDrop = root.querySelector('#convertDrop');
    if (convertDrop) convertDrop.addEventListener('click', async () => {
        await api('/battles/' + store.battleId + '/convert', { method: 'POST', body: '{}' });
        stopBattle();
        store.tab = 'collection';
        render();
    });
    const leaveBattle = root.querySelector('#leaveBattle');
    if (leaveBattle) leaveBattle.addEventListener('click', () => {
        stopBattle();
        store.tab = 'collection';
        render();
    });
}

function clashKey(clash) {
    if (!clash) return '';
    return [clash.attackRolled ? 1 : 0, clash.attackDie1 || 0, clash.attackDie2 || 0, clash.defendRolled ? 1 : 0, clash.defendDie1 || 0, clash.defendDie2 || 0, clash.summary || ''].join(':');
}

function waitMs(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

function setupEvent(event) {
    return event && (event.kind === 'GUARD' || event.kind === 'BUFF' || event.kind === 'HEAL' || event.kind === 'SPELL_HEAL' || event.kind === 'MANA' || event.kind === 'SKIP');
}

async function paintBattleNow() {
    const root = document.getElementById('app');
    root.innerHTML = await battleView();
    bind(root);
    await paintImages(root);
    placeAppGuards();
    if (!store.diceTumbling) showAppDice(store.battle);
}

function dieHtml(value) {
    return `<span class="die ${value ? '' : 'empty'}">${value || '·'}</span>`;
}

function showAppDice(state, clash) {
    const stage = document.getElementById('diceStage');
    if (!stage || !state) return;
    const current = clash || state.lastClash || {};
    const show = state.status === 'ACTIVE' && (state.phase === 'ROLL' || store.animating);
    stage.hidden = !show;
    if (!show) return;
    const bonus = current.attackBonus || 0;
    const myRoll = state.myTurn && state.phase === 'ROLL';
    const canRoll = myRoll && !store.animating && !store.diceTumbling;
    const bothRolled = current.attackRolled && current.defendRolled && !store.diceTumbling;
    const rollLabel = store.diceTumbling ? 'Кубики' : myRoll ? 'Бросить кубики' : bothRolled ? 'Итог' : 'Ждём соперника';
    stage.innerHTML = `
        <div class="dice-side"><span>Атака</span><div class="dice-pair">${dieHtml(current.attackRolled ? current.attackDie1 : 0)}${dieHtml(current.attackRolled ? current.attackDie2 : 0)}</div><strong>${current.attackRolled ? (current.attackDie1 + current.attackDie2 + bonus) + (bonus ? ' +' + bonus + ' раса' : '') : ''}</strong></div>
        <button type="button" id="rollDiceBtn" ${canRoll ? '' : 'disabled'}>${rollLabel}</button>
        <div class="dice-side"><span>Защита</span><div class="dice-pair">${dieHtml(current.defendRolled ? current.defendDie1 : 0)}${dieHtml(current.defendRolled ? current.defendDie2 : 0)}</div><strong>${current.defendRolled ? current.defendDie1 + current.defendDie2 : ''}</strong></div>
        <p class="dice-result">${current.summary || ''}</p>`;
    const button = stage.querySelector('#rollDiceBtn');
    if (button) button.addEventListener('click', () => document.getElementById('roll')?.click());
}

let appDiceTimer = null;
function startAppDiceTumble(attackNew, defendNew) {
    const stage = document.getElementById('diceStage');
    if (stage) stage.hidden = false;
    clearInterval(appDiceTimer);
    appDiceTimer = setInterval(() => {
        const sides = document.querySelectorAll('#diceStage .dice-side');
        sides.forEach((side, index) => {
            if (index === 0 && !attackNew) return;
            if (index === 1 && !defendNew) return;
            side.querySelectorAll('.die').forEach(die => {
                die.textContent = String(1 + Math.floor(Math.random() * 6));
                die.classList.remove('empty');
            });
        });
    }, 80);
}

async function playAppDice(clash, previousKey) {
    clearInterval(appDiceTimer);
    const attackNew = clash.attackRolled && !String(previousKey || '').startsWith('1:');
    const defendNew = clash.defendRolled && String(previousKey || '').split(':')[3] !== '1';
    store.diceTumbling = attackNew || defendNew;
    showAppDice(Object.assign({}, store.battle, { phase: 'ROLL', status: 'ACTIVE' }), Object.assign({}, clash, {
        attackRolled: clash.attackRolled && !attackNew,
        defendRolled: clash.defendRolled && !defendNew
    }));
    if (attackNew || defendNew) {
        startAppDiceTumble(attackNew, defendNew);
        await waitMs(900);
        clearInterval(appDiceTimer);
    }
    store.diceTumbling = false;
    showAppDice(Object.assign({}, store.battle, { phase: 'ROLL', status: 'ACTIVE' }), clash);
    await waitMs(clash.attackRolled && clash.defendRolled ? 3200 : 2400);
}

function fighterByCardId(state, cardId) {
    return [...((state.me && state.me.board) || []), ...((state.enemy && state.enemy.board) || [])].find(card => card && card.playerCardId === cardId) || null;
}

async function leapAppSprite(event, state) {
    placeAppGuards();
    const moving = [...document.querySelectorAll('.fighter.guarding')].some(node => appGuardEntrance.get(node.dataset.cardId) === 'moving');
    if (moving) await waitMs(480);
    const actorNode = document.querySelector('.fighter[data-card-id="' + event.actorCardId + '"]');
    const targetNode = document.querySelector('.fighter[data-card-id="' + event.targetCardId + '"]');
    const actor = fighterByCardId(state, event.actorCardId);
    const layer = document.getElementById('spriteLayer');
    const idle = actor && (actor.idleSpriteKey || actor.attackSpriteKey);
    if (targetNode) targetNode.classList.add('struck');
    if (!actorNode || !targetNode || !layer || !idle) {
        await waitMs(420);
        if (targetNode) targetNode.classList.remove('struck');
        return;
    }
    const url = await assetUrl(idle);
    const img = document.createElement('img');
    img.src = url;
    layer.appendChild(img);
    actorNode.classList.add('acting');
    targetNode.classList.add('struck');
    const place = node => {
        const layerRect = layer.getBoundingClientRect();
        const rect = node.getBoundingClientRect();
        img.style.height = Math.max(64, Math.round(rect.height * 1.05)) + 'px';
        img.style.transform = 'translate(' + (rect.left - layerRect.left + rect.width / 2) + 'px, ' + (rect.top - layerRect.top) + 'px) translate(-50%, 0)';
    };
    place(actorNode);
    await waitMs(420);
    img.style.transition = 'transform 1100ms ease';
    place(targetNode);
    await waitMs(1100);
    const pose = event.pose === 'cast' || event.kind === 'CURSE' || event.kind === 'SPELL_CURSE'
        ? (actor.castSpriteKey || idle)
        : (actor.attackSpriteKey || idle);
    img.src = await assetUrl(pose);
    await waitMs(860);
    img.style.transition = 'transform 980ms ease';
    place(actorNode);
    await waitMs(980);
    img.remove();
    actorNode.classList.remove('acting');
    targetNode.classList.remove('struck');
}

async function applyAppBattle(next) {
    if (!next) return;
    if (store.animating) {
        store.pendingBattle = next;
        return;
    }
    if (!store.battleReady) {
        store.battle = next;
        store.lastEventSeq = next.eventSeq || 0;
        store.shownClashKey = clashKey(next.lastClash);
        store.battleReady = true;
        await paintBattleNow();
        return;
    }
    const events = (next.events || []).filter(event => event && event.seq > store.lastEventSeq);
    const nextKey = clashKey(next.lastClash);
    const diceChanged = !!(next.lastClash && (next.lastClash.attackRolled || next.lastClash.defendRolled) && nextKey !== store.shownClashKey);
    if (!events.length && !diceChanged) {
        store.battle = next;
        store.lastEventSeq = Math.max(store.lastEventSeq, next.eventSeq || 0);
        await paintBattleNow();
        return;
    }
    store.animating = true;
    const previousKey = store.shownClashKey;
    try {
        const setup = events.filter(setupEvent);
        const combat = events.filter(event => !setupEvent(event));
        const settled = !!(next.lastClash && next.lastClash.attackRolled && next.lastClash.defendRolled);
        const holdBoard = settled && (diceChanged || combat.length > 0);
        if (!holdBoard) {
            store.battle = next;
            await paintBattleNow();
            if (setup.some(event => event.kind === 'GUARD' || event.kind === 'BUFF' || event.kind === 'HEAL' || event.kind === 'SPELL_HEAL')) await waitMs(520);
        }
        if (diceChanged) {
            await playAppDice(next.lastClash, previousKey);
            store.shownClashKey = nextKey;
        }
        if (combat.length) {
            const stage = document.getElementById('diceStage');
            if (stage) stage.hidden = true;
            for (const event of combat) await leapAppSprite(event, store.battle || next);
        }
        if (events.length) store.lastEventSeq = events[events.length - 1].seq;
        else store.lastEventSeq = Math.max(store.lastEventSeq, next.eventSeq || 0);
    } finally {
        store.animating = false;
        store.battle = next;
        await paintBattleNow();
        const queued = store.pendingBattle;
        store.pendingBattle = null;
        if (queued) await applyAppBattle(queued);
    }
}

render();
