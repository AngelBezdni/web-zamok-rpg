const boot = window.battleBoot || {};
const battleId = boot.publicId;
const csrf = document.querySelector('meta[name="_csrf"]').content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

let state = {
    status: boot.status,
    myTurn: boot.myTurn,
    remainingMs: boot.remainingMs || 0,
    me: boot.me,
    enemy: boot.enemy,
    myHero: boot.myHero,
    enemyHero: boot.enemyHero,
    log: boot.log || [],
    events: boot.events || [],
    eventSeq: boot.eventSeq || 0,
    drop: boot.drop || null,
    practice: !!boot.practice,
    phase: boot.phase || 'DECLARE',
    pending: boot.pending || null,
    lastClash: boot.lastClash || null,
    formationUsed: !!boot.formationUsed
};

let dropOpened = false;

let actorSlot = null;
let action = null;
let skillSlot = null;
let spellIndex = null;
let lastLogSize = state.log.length;
let tickHandle = null;
let knownHp = null;
let lastBoardKey = '';
let hoverSide = null;
let hoverSlot = null;
let hoverSkill = null;
let hoverSpell = null;
let lastEventSeq = state.eventSeq || 0;
let animating = false;
let pendingState = null;
let skipBoardEffects = false;
let formationPick = null;
let formationMode = false;
let defendMode = null;
let defendActor = null;
let defendSkill = null;
let defendSpell = null;

function headers() {
    return { [csrfHeader]: csrf };
}

async function post(path, fields) {
    const body = new FormData();
    Object.entries(fields || {}).forEach(([key, value]) => {
        if (value !== undefined && value !== null) body.append(key, value);
    });
    const response = await fetch(path, {
        method: 'POST',
        body,
        headers: headers(),
        credentials: 'same-origin'
    });
    const data = await response.json();
    if (!response.ok) {
        showError(data.error || 'Ход не принят.');
        return null;
    }
    applyState(data);
    return data;
}

function showError(text) {
    const box = document.getElementById('liveError');
    box.hidden = !text;
    box.textContent = text || '';
}

function turnsWord(turns) {
    const n = Math.abs(turns) % 100;
    const last = n % 10;
    if (n > 10 && n < 20) return turns + ' ходов';
    if (last === 1) return turns + ' ход';
    if (last >= 2 && last <= 4) return turns + ' хода';
    return turns + ' ходов';
}

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, ch => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[ch]));
}

function skillTypeLabel(type) {
    if (type === 'HEAL') return 'лечение';
    if (type === 'CURSE') return 'проклятие';
    if (type === 'ATTACK') return 'удар';
    return type || '';
}

function rarityLabel(rarity) {
    const labels = {
        RARE: 'Редкая',
        FINE: 'Отличная',
        SELECT: 'Избранная',
        ELITE: 'Элитная',
        EPIC: 'Эпическая',
        UNIQUE: 'Уникальная',
        MYTHIC: 'Мифическая',
        RELIC: 'Реликтовая',
        LEGENDARY: 'Легендарная',
        ANCIENT: 'Древняя',
        DIVINE: 'Божественная',
        ABSOLUTE: 'Абсолютная'
    };
    return labels[rarity] || rarity || '';
}

function formatTime(ms) {
    const total = Math.max(0, Math.ceil(ms / 1000));
    const minutes = String(Math.floor(total / 60)).padStart(2, '0');
    const seconds = String(total % 60).padStart(2, '0');
    return minutes + ':' + seconds;
}

function paintIdentity(node, card) {
    [...node.classList].forEach(name => {
        if (name.startsWith('race-') || name.startsWith('rarity-')) node.classList.remove(name);
    });
    if (card && card.raceCode) node.classList.add('race-' + card.raceCode);
    if (card && card.rarity) node.classList.add('rarity-' + card.rarity);
}

function renderLogins() {
    const mine = (state.me && state.me.username) || '';
    const foe = (state.enemy && state.enemy.username) || '';
    const line = document.getElementById('battleLogins');
    const myLogin = document.getElementById('myLogin');
    const enemyLogin = document.getElementById('enemyLogin');
    if (line) line.textContent = mine + ' против ' + foe;
    if (myLogin) myLogin.textContent = mine;
    if (enemyLogin) enemyLogin.textContent = foe;
}

function raceBadge(card) {
    if (!card || !card.raceCode) return '';
    const code = String(card.raceCode).toLowerCase();
    return '<span class="card-badge card-race" title="' + escapeHtml(card.raceName || '') + '">'
        + '<img src="/img/races/' + escapeHtml(code) + '.svg" alt=""></span>';
}

function hitsHarder(attacker, defender) {
    if (!attacker || !defender || !defender.raceCode) return false;
    return (attacker.preyRaces || []).includes(defender.raceCode);
}

function portraitUrl(card) {
    if (!card) return '';
    if (card.hp <= 0) return card.deadImageUrl || '';
    if (card.maxHp > 0 && card.hp * 2 <= card.maxHp) return card.woundedImageUrl || card.imageUrl || '';
    return card.imageUrl || '';
}

function renderHero(node, hero, fallback) {
    if (!hero) {
        node.querySelector('h2').textContent = fallback;
        return;
    }
    paintIdentity(node, hero);
    node.querySelector('h2').textContent = hero.name;
    const muted = node.querySelector('.muted');
    if (muted) muted.textContent = (hero.raceName || '') + (hero.className ? ' · ' + hero.className : '') + (hero.rarity ? ' · ' + rarityLabel(hero.rarity) : '');
    const hp = node.querySelector('p.hp');
    if (hp) hp.textContent = 'Стойкость ' + hero.hp + ' / ' + hero.maxHp;
    let art = node.querySelector('.portrait-art');
    const heroArt = portraitUrl(hero);
    if (heroArt) {
        if (!art) {
            art = document.createElement('img');
            art.className = 'portrait-art';
            node.insertBefore(art, node.querySelector('h2'));
        }
        art.src = heroArt;
        art.alt = hero.name;
        art.hidden = false;
    } else if (art) {
        art.hidden = true;
    }
}

function fighterButton(card, side, slot) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'fighter ' + (side === 'ALLY' ? 'ally' : 'enemy')
        + (card.raceCode ? ' race-' + card.raceCode : '')
        + (card.rarity ? ' rarity-' + card.rarity : '')
        + (card.row === 'FRONT' ? ' row-front' : ' row-back')
        + (card.guardingCardId ? ' guarding' : '')
        + (card.guardedByCardId ? ' guarded' : '');
    button.dataset.side = side;
    button.dataset.slot = String(slot);
    button.dataset.cardId = String(card.playerCardId);
    button.dataset.hp = String(card.hp);
    if (card.hp <= 0) button.classList.add('dead');
    const artUrl = portraitUrl(card);
    if (card.hp <= 0 && card.deadImageUrl) button.dataset.deadArt = '1';
    button.setAttribute('aria-label', card.hp <= 0
        ? card.name + ' пала'
        : card.name + ' · HP ' + card.hp + '/' + card.maxHp + ' · мана ' + (card.mana || 0) + '/' + (card.maxMana || 10));
    const image = artUrl
        ? '<img src="' + escapeHtml(artUrl) + '" alt="' + escapeHtml(card.name) + '">'
        : '';
    button.innerHTML = '<span class="card-flip"><span class="card-front"><span class="card-face-art">' + image
        + '<span class="card-badge card-level">' + escapeHtml((card.stars || 1) + '★') + '</span>'
        + raceBadge(card)
        + '<span class="card-badge card-vitals"><span>HP ' + escapeHtml(card.hp + '/' + card.maxHp)
        + '</span><span>Мана ' + escapeHtml((card.mana || 0) + '/' + (card.maxMana || 10)) + '</span></span></span>'
        + '<span class="card-face-caption"><strong class="card-face-name">' + escapeHtml(card.name) + '</strong>'
        + (card.guardingCardId ? '<span class="guard-mark">Защита</span>' : '')
        + curseMarks(card) + '</span></span>'
        + '<span class="card-back" aria-hidden="true"><span class="card-back-mark">Пала</span></span></span>';
    button.addEventListener('click', () => onFighterClick(button));
    button.addEventListener('mouseenter', () => {
        hoverSide = side;
        hoverSlot = slot;
        drawMatchupArrows();
        renderSkillWidget();
    });
    button.addEventListener('mouseleave', () => {
        if (hoverSide === side && hoverSlot === slot) {
            hoverSide = null;
            hoverSlot = null;
            drawMatchupArrows();
            renderSkillWidget();
        }
    });
    return button;
}

function fitBattleCards() {
    const table = document.getElementById('pokerTable');
    const row = document.getElementById('enemyBoard') || document.getElementById('allyBoard');
    if (!table || !row) return;
    const ratio = 5 / 7;
    const gap = 8;
    const ranks = [...row.querySelectorAll('.battle-rank')];
    const count = Math.max(...ranks.map(rank => rank.children.length), 1);
    const rowH = row.clientHeight > 40 ? Math.floor((row.clientHeight - 4) / Math.max(ranks.length, 1)) : 96;
    const rowW = row.clientWidth > 80 ? row.clientWidth : 180;
    let cardH = rowH;
    let cardW = cardH * ratio;
    const maxW = (rowW - gap * (count - 1)) / count;
    if (cardW > maxW) {
        cardW = maxW;
        cardH = cardW / ratio;
    }
    if (cardH > rowH) {
        cardH = rowH;
        cardW = cardH * ratio;
    }
    table.style.setProperty('--battle-card-w', Math.floor(cardW) + 'px');
    table.style.setProperty('--battle-card-h', Math.floor(cardH) + 'px');
    drawMatchupArrows();
}

function inspectCard() {
    if (hoverSide != null && hoverSlot != null) {
        const side = hoverSide === 'ALLY' ? state.me : state.enemy;
        const card = tableCards(side)[hoverSlot];
        if (card) return card;
    }
    if (actorSlot != null) {
        const card = tableCards(state.me)[actorSlot];
        if (card) return card;
    }
    return null;
}

function skillTitle(name) {
    const text = String(name || '');
    const cut = text.indexOf(': ');
    return cut >= 0 ? text.slice(cut + 2) : text;
}

function curseMarks(card) {
    return (card.curses || []).map(curse => {
        const label = curse.kind === 'DOT' ? 'Тлен ' : 'Слабость ';
        return '<span class="curse">' + escapeHtml(label + curse.power + ' · ' + curse.turnsLeft) + '</span>';
    }).join('');
}

function renderSkillWidget() {
    const empty = document.getElementById('skillWidgetEmpty');
    const body = document.getElementById('skillWidgetBody');
    if (!empty || !body) return;
    if (hoverSpell) {
        empty.hidden = true;
        body.hidden = false;
        body.innerHTML = '<h3>' + escapeHtml(hoverSpell.name) + '</h3>'
            + '<p>' + escapeHtml((hoverSpell.manaCost || 0) + ' манны · ' + (hoverSpell.rarityLabel || hoverSpell.rarity || '')) + '</p>'
            + '<ul><li><strong>' + escapeHtml(hoverSpell.description || hoverSpell.spellType || '') + '</strong>'
            + '<span>Сила ' + escapeHtml(String(hoverSpell.power || 0))
            + (hoverSpell.durationTurns ? ' · ' + turnsWord(hoverSpell.durationTurns) : '')
            + '</span></li></ul>';
        return;
    }
    if (hoverSkill) {
        const hero = (hoverSkill.slot || 0) >= 6;
        empty.hidden = true;
        body.hidden = false;
        body.innerHTML = '<h3>' + escapeHtml((hero ? 'Герой. ' : '') + skillTitle(hoverSkill.name)) + '</h3>'
            + '<p>' + escapeHtml((hoverSkill.manaCost || 0) + ' манны · ' + skillTypeLabel(hoverSkill.skillType)) + '</p>'
            + '<ul><li><strong>' + escapeHtml(hoverSkill.effect || hoverSkill.description || '') + '</strong></li></ul>';
        return;
    }
    const card = inspectCard();
    if (!card) {
        empty.hidden = false;
        body.hidden = true;
        body.innerHTML = '';
        return;
    }
    const skills = (card.skills || []).map(skill => {
        const hero = (skill.slot || 0) >= 6;
        return '<li><strong>' + escapeHtml((hero ? 'Герой. ' : '') + skillTitle(skill.name)) + '</strong>'
            + '<span>' + escapeHtml(skill.effect || skill.description || '') + '</span></li>';
    }).join('');
    const curses = (card.curses || []).map(curse => {
        const effect = curse.kind === 'DOT'
            ? 'Тлен −' + curse.power + ' · ' + turnsWord(curse.turnsLeft)
            : 'Ослабление −' + curse.power + ' · ' + turnsWord(curse.turnsLeft);
        return '<li class="curse"><strong>' + escapeHtml(effect) + '</strong></li>';
    }).join('');
    empty.hidden = true;
    body.hidden = false;
    body.innerHTML = '<h3>' + escapeHtml(card.name) + '</h3>'
        + '<p>' + escapeHtml((card.raceName || '') + (card.className ? ' · ' + card.className : '')) + '</p>'
        + '<ul>' + (skills || '<li>Сейчас нет открытых навыков</li>') + curses + '</ul>';
}

function focusMatchup() {
    if (hoverSide != null && hoverSlot != null) {
        const side = hoverSide === 'ALLY' ? state.me : state.enemy;
        const card = tableCards(side)[hoverSlot];
        if (card && card.hp > 0) return { side: hoverSide, slot: hoverSlot, card };
    }
    if (actorSlot != null) {
        const card = tableCards(state.me)[actorSlot];
        if (card && card.hp > 0) return { side: 'ALLY', slot: actorSlot, card };
    }
    return null;
}

function cardNode(side, slot) {
    return document.querySelector('.fighter[data-side="' + side + '"][data-slot="' + slot + '"]');
}

function tablePoint(node, edge, tableRect) {
    const box = node.getBoundingClientRect();
    return {
        x: box.left + box.width / 2 - tableRect.left,
        y: (edge === 'bottom' ? box.bottom - 16 : box.top + 16) - tableRect.top
    };
}

function drawMatchupArrows() {
    const svg = document.getElementById('matchupArrows');
    const table = document.getElementById('pokerTable');
    const hint = document.getElementById('matchupHint');
    if (!svg || !table) return;
    svg.querySelectorAll('.matchup-line').forEach(node => node.remove());
    document.querySelectorAll('.fighter').forEach(node => node.classList.remove('matchup-prey', 'matchup-tough'));
    const focus = focusMatchup();
    if (!focus) {
        if (hint) hint.textContent = 'Наведите или выберите карту: стрелка показывает, кто бьёт сильнее';
        return;
    }
    const tableRect = table.getBoundingClientRect();
    const rivals = focus.side === 'ALLY' ? tableCards(state.enemy) : tableCards(state.me);
    const rivalSide = focus.side === 'ALLY' ? 'ENEMY' : 'ALLY';
    let drawn = 0;
    rivals.forEach((rival, slot) => {
        if (!rival || rival.hp <= 0) return;
        const fromNode = cardNode(focus.side, focus.slot);
        const toNode = cardNode(rivalSide, slot);
        if (!fromNode || !toNode) return;
        if (hitsHarder(focus.card, rival)) {
            addMatchupArrow(svg, tableRect, fromNode, toNode, focus.side === 'ALLY' ? 'top' : 'bottom', focus.side === 'ALLY' ? 'bottom' : 'top', 'strong', drawn);
            toNode.classList.add('matchup-prey');
            drawn += 1;
        }
        if (hitsHarder(rival, focus.card)) {
            addMatchupArrow(svg, tableRect, toNode, fromNode, rivalSide === 'ALLY' ? 'top' : 'bottom', rivalSide === 'ALLY' ? 'bottom' : 'top', 'weak', drawn);
            toNode.classList.add('matchup-tough');
            drawn += 1;
        }
    });
    if (hint) {
        hint.textContent = drawn
            ? 'Зелёная стрелка: эта карта бьёт сильнее. Красная: соперник бьёт сильнее.'
            : focus.card.name + ' бьёт эти расы обычным уроном';
    }
}

function addMatchupArrow(svg, tableRect, fromNode, toNode, fromEdge, toEdge, kind, index) {
    const start = tablePoint(fromNode, fromEdge, tableRect);
    const end = tablePoint(toNode, toEdge, tableRect);
    const midX = (start.x + end.x) / 2 + ((index % 2 === 0) ? -10 : 10);
    const midY = (start.y + end.y) / 2;
    const path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
    path.setAttribute('class', 'matchup-line matchup-' + kind);
    path.setAttribute('d', 'M ' + start.x + ' ' + start.y + ' Q ' + midX + ' ' + midY + ' ' + end.x + ' ' + end.y);
    svg.appendChild(path);
}

function tableCards(side) {
    return []
        .concat(side && side.board ? side.board : [])
        .concat(side && side.reserve ? side.reserve : [])
        .concat(side && side.fallen ? side.fallen : []);
}

function boardKey() {
    const pack = side => tableCards(side).map(card =>
        [card.playerCardId, card.hp, card.mana, card.row || '', card.guardingCardId || '', (card.curses || []).map(curse => curse.turnsLeft).join('.')].join(':')
    ).join('|');
    return pack(state.me) + '/' + pack(state.enemy);
}

function hpMap() {
    const map = {};
    tableCards(state.me).concat(tableCards(state.enemy)).forEach(card => {
        map[card.playerCardId] = card.hp;
    });
    return map;
}

function fillBoard(board, side, label, enemy) {
    const back = document.createElement('div');
    const front = document.createElement('div');
    back.className = 'battle-rank rank-back';
    front.className = 'battle-rank rank-front';
    if (enemy) {
        board.appendChild(back);
        board.appendChild(front);
    } else {
        board.appendChild(front);
        board.appendChild(back);
    }
    tableCards(side).forEach((card, slot) => {
        const node = fighterButton(card, label, slot);
        (card.row === 'FRONT' ? front : back).appendChild(node);
    });
}

function markThreatened() {
    document.querySelectorAll('.fighter.threatened').forEach(node => node.classList.remove('threatened'));
    if (!state.pending || state.phase !== 'DEFEND') return;
    const side = state.pending.targetSide === 'ALLY' ? 'ALLY' : 'ENEMY';
    const node = document.querySelector('.fighter[data-side="' + side + '"][data-slot="' + state.pending.targetSlot + '"]');
    if (node) node.classList.add('threatened');
}

function renderClash() {
    const line = document.getElementById('clashLine');
    if (!line) return;
    if (state.lastClash && state.lastClash.summary) {
        line.hidden = false;
        line.textContent = state.lastClash.summary;
    } else {
        line.hidden = true;
        line.textContent = '';
    }
}

function renderBoards(before) {
    const key = boardKey();
    if (key === lastBoardKey && document.querySelector('.fighter')) {
        fitBattleCards();
        drawMatchupArrows();
        renderSkillWidget();
        return;
    }
    lastBoardKey = key;
    const enemyBoard = document.getElementById('enemyBoard');
    const allyBoard = document.getElementById('allyBoard');
    enemyBoard.innerHTML = '';
    allyBoard.innerHTML = '';
    fillBoard(enemyBoard, state.enemy, 'ENEMY', true);
    fillBoard(allyBoard, state.me, 'ALLY', false);
    markThreatened();
    fitBattleCards();
    requestAnimationFrame(() => {
        fitBattleCards();
        drawMatchupArrows();
        renderSkillWidget();
    });
    playBoardEffects(before);
}

function playBoardEffects(before) {
    if (skipBoardEffects) {
        skipBoardEffects = false;
        document.querySelectorAll('.fighter').forEach(node => {
            if (Number(node.dataset.hp) <= 0 && node.dataset.deadArt !== '1') node.classList.add('flipped');
        });
        return;
    }
    document.querySelectorAll('.fighter').forEach(node => {
        const id = Number(node.dataset.cardId);
        const hp = Number(node.dataset.hp);
        const prev = before ? before[id] : null;
        if (prev != null && hp < prev) {
            showHit(node, prev - hp, hp <= 0);
            return;
        }
        if (hp <= 0 && node.dataset.deadArt !== '1') node.classList.add('flipped');
    });
}

function showHit(node, dealt, died) {
    node.classList.add('hit-flash');
    const pop = document.createElement('span');
    pop.className = 'damage-pop';
    pop.textContent = '−' + dealt;
    node.appendChild(pop);
    setTimeout(() => {
        node.classList.remove('hit-flash');
        pop.remove();
        if (died && node.dataset.deadArt !== '1') node.classList.add('flipped');
    }, died ? 1100 : 980);
}

function openDropWindow() {
    if (!state.drop) return null;
    return window.open(
        '/cards/battle/' + battleId + '/drop',
        'cruel-world-drop',
        'popup=yes,width=980,height=740,resizable=yes,scrollbars=no'
    );
}

function goHome(win, home) {
    try {
        if (win && !win.closed) {
            win.location.replace(home);
            win.focus();
            return true;
        }
    } catch (ex) {
        return false;
    }
    return false;
}

function leaveBattleWindows() {
    const home = '/cards';
    try {
        const dropWin = window.open('', 'cruel-world-drop');
        if (dropWin && dropWin !== window) dropWin.close();
    } catch (ex) {
        // popup may already be closed
    }
    try {
        if (window.opener && !window.opener.closed) {
            goHome(window.opener, home);
        }
    } catch (ex) {
        // opener may be unavailable
    }
    goHome(window, home);
    try {
        window.close();
    } catch (ex) {
        // some windows cannot be closed by script
    }
    if (!window.closed) location.replace(home);
}

function renderReward() {
    const hint = document.getElementById('hint');
    const leave = document.getElementById('leaveBattle');
    const openDrop = document.getElementById('openDrop');
    const surrender = document.getElementById('surrender');
    const finished = state.status !== 'ACTIVE';
    if (surrender) surrender.hidden = finished;
    if (!finished) {
        if (leave) leave.hidden = true;
        if (openDrop) openDrop.hidden = true;
        return;
    }
    if (state.drop && state.drop.pending) {
        if (!dropOpened) {
            dropOpened = true;
            openDropWindow();
        }
        if (hint) hint.textContent = 'Бой закончен. Выберите карту в окне выпадения.';
        if (openDrop) openDrop.hidden = false;
        if (leave) leave.hidden = true;
        return;
    }
    if (hint) hint.textContent = state.practice ? 'Тренировочный бой закончен. Рейтинг не изменился.' : 'Бой закончен.';
    if (openDrop) openDrop.hidden = true;
    if (leave) leave.hidden = false;
}

function animateNewMoves() {
    if (state.log.length <= lastLogSize) {
        lastLogSize = state.log.length;
        return;
    }
    const fresh = state.log.slice(lastLogSize);
    lastLogSize = state.log.length;
    const line = fresh[fresh.length - 1] || '';
    const stage = document.querySelector('.arena-board');
    stage.classList.remove('flash-hit', 'flash-heal', 'flash-curse');
    if (line.includes('бьёт')) stage.classList.add('flash-hit');
    else if (line.includes('лечит')) stage.classList.add('flash-heal');
    else if (line.includes('накладывает')) stage.classList.add('flash-curse');
}

function updateClock() {
    const timer = document.getElementById('timer');
    const label = document.getElementById('turnLabel');
    if (state.status !== 'ACTIVE') {
        label.textContent = 'Бой закончен';
        timer.textContent = '00:00';
        return;
    }
    label.textContent = state.myTurn ? 'Ваш ход' : 'Ход соперника';
    timer.textContent = formatTime(state.remainingMs);
    timer.classList.toggle('urgent', state.remainingMs <= 20000);
}

function restoreSelection() {
    if (actorSlot == null) return;
    const selected = document.querySelector('.fighter.ally[data-slot="' + actorSlot + '"]');
    if (selected && !selected.classList.contains('dead')) selected.classList.add('selected');
    else {
        actorSlot = null;
        action = null;
        skillSlot = null;
    }
}

function renderMana() {
    const mine = document.getElementById('myMana');
    const foe = document.getElementById('enemyMana');
    if (mine && state.myHero) mine.textContent = 'Манна героя ' + (state.myHero.mana || 0) + ' / ' + (state.myHero.maxMana || 10);
    if (foe && state.enemyHero) foe.textContent = 'Манна героя ' + (state.enemyHero.mana || 0) + ' / ' + (state.enemyHero.maxMana || 10);
}

function renderHint() {
    const hint = document.getElementById('hint');
    const skills = document.getElementById('skills');
    const hoveredSlot = hoverSkill ? hoverSkill.slot : null;
    skills.innerHTML = '';
    hoverSkill = null;
    if (state.status !== 'ACTIVE') {
        if (state.drop && state.drop.pending) {
            hint.textContent = 'Бой закончен. Выберите карту в окне выпадения.';
        } else if (state.practice) {
            hint.textContent = 'Тренировочный бой закончен. Рейтинг не изменился.';
        } else {
            hint.textContent = 'Бой закончен.';
        }
        return;
    }
    renderPhaseActions();
    if (state.phase === 'PURSUIT') {
        hint.textContent = state.myTurn
            ? 'Соперник сдался. Отпустите его или преследуйте броском двух кубиков.'
            : 'Вы сдались. Соперник решает, преследовать ли вас.';
        return;
    }
    if (!state.myTurn) {
        hint.textContent = state.phase === 'DEFEND'
            ? 'Соперник отвечает на вашу заявку.'
            : 'Ход соперника. Если он не пойдёт за 2 минуты, ход вернётся вам.';
        return;
    }
    if (state.phase === 'DEFEND') {
        const pending = state.pending || {};
        const target = pending.targetSide === 'ALLY'
            ? tableCards(state.me)[pending.targetSlot]
            : tableCards(state.enemy)[pending.targetSlot];
        hint.textContent = 'Соперник направил действие на ' + ((target && target.name) || 'цель')
            + '. Само действие скрыто. Усильте, полечите, закройте союзника или пропустите.';
        if (defendMode === 'BUFF') {
            hint.textContent = 'Кликните союзника, чью защиту усиливаете.';
        } else if (defendMode === 'PROTECT' && defendActor == null) {
            hint.textContent = 'Выберите танка, воина или мага, который встанет на защиту.';
        } else if (defendMode === 'PROTECT') {
            hint.textContent = 'Кликните союзника, которого закрываете.';
        } else if (defendMode === 'HEAL' && defendSkill == null && defendSpell == null) {
            hint.textContent = 'Выберите карту или заклинание лечения.';
        } else if (defendMode === 'HEAL') {
            hint.textContent = 'Кликните союзника, которого лечите.';
        }
        if (defendMode === 'HEAL' && defendActor != null) {
            const card = tableCards(state.me)[defendActor];
            (card && card.skills || []).forEach(skill => {
                if (skill.skillType !== 'HEAL') return;
                const btn = document.createElement('button');
                btn.type = 'button';
                btn.className = 'skill-mini' + (defendSkill === skill.slot ? ' selected' : '');
                btn.textContent = skill.name;
                btn.addEventListener('click', () => {
                    defendSkill = skill.slot;
                    renderHint();
                });
                skills.appendChild(btn);
            });
        }
        return;
    }
    if (formationMode) {
        hint.textContent = formationPick == null
            ? 'Кликните первую свою карту для смены строя.'
            : 'Кликните вторую свою карту. Повторный клик по той же карте меняет ряд.';
        return;
    }
    if (spellIndex != null) {
        const spell = ((state.me && state.me.spellHand) || [])[spellIndex];
        hint.textContent = spell && spell.spellType === 'HEAL'
            ? 'Кликните союзника, которого лечит «' + spell.name + '».'
            : 'Кликните врага для заклинания «' + ((spell && spell.name) || '') + '».';
        return;
    }
    if (actorSlot == null) {
        hint.textContent = 'Ходите героем или заклинанием из руки.';
        return;
    }
    const card = tableCards(state.me)[actorSlot];
    if (!card || card.hp <= 0) return;
    (card.skills || []).forEach(skill => {
        const btn = document.createElement('button');
        btn.type = 'button';
        const cost = skill.manaCost || 0;
        const enough = (card.mana || 0) >= cost;
        if (skill.imageUrl) {
            btn.className = 'skill-mini' + (skillSlot === skill.slot ? ' selected' : '');
            btn.innerHTML = '<img src="' + escapeHtml(skill.imageUrl) + '" alt="">'
                + '<span class="mini-mana">' + escapeHtml(String(cost)) + '</span>'
                + '<span class="mini-name">' + escapeHtml(skillTitle(skill.name)) + '</span>';
        } else {
            btn.className = 'secondary';
            btn.textContent = skill.name + ' · ' + cost + ' манны · ' + (skill.effect || skill.skillType);
        }
        btn.disabled = !enough || animating;
        btn.addEventListener('mouseenter', () => {
            hoverSkill = skill;
            hoverSpell = null;
            renderSkillWidget();
        });
        btn.addEventListener('mouseleave', () => {
            if (hoverSkill === skill) hoverSkill = null;
            renderSkillWidget();
        });
        btn.addEventListener('click', () => {
            if (animating) return;
            if (!enough) {
                hint.textContent = 'Не хватает манны для этого навыка.';
                return;
            }
            action = skill.skillType;
            skillSlot = skill.slot;
            hint.textContent = skill.skillType === 'HEAL'
                ? 'Кликните союзника, которого лечите.'
                : skill.skillType === 'CURSE'
                    ? 'Кликните врага и повесьте проклятие на ' + skill.durationTurns + ' ход.'
                    : 'Кликните врага, которого бьёте.';
            renderHint();
        });
        if (hoveredSlot === skill.slot) hoverSkill = skill;
        skills.appendChild(btn);
    });
    if (!action) hint.textContent = 'Выберите навык: удар, лечение или проклятие.';
    fitBattleCards();
    requestAnimationFrame(fitBattleCards);
}

function applyState(next) {
    if (animating) {
        pendingState = next;
        return;
    }
    const fresh = freshEvents(next);
    if (fresh.length) {
        lastEventSeq = fresh[fresh.length - 1].seq;
        animating = true;
        document.body.classList.add('battle-animating');
        playEventQueue(fresh).finally(() => {
            animating = false;
            document.body.classList.remove('battle-animating');
            skipBoardEffects = true;
            paintState(next);
            if (pendingState) {
                const queued = pendingState;
                pendingState = null;
                applyState(queued);
            }
        });
        return;
    }
    if (next && next.eventSeq) lastEventSeq = Math.max(lastEventSeq, next.eventSeq);
    paintState(next);
}

function paintState(next) {
    const before = knownHp;
    state = Object.assign(state, next);
    renderLogins();
    renderHero(document.getElementById('myHero'), state.myHero, 'Герой');
    renderHero(document.getElementById('enemyHero'), state.enemyHero, 'Соперник');
    renderMana();
    if (!state.myTurn || state.status !== 'ACTIVE') {
        actorSlot = null;
        action = null;
        skillSlot = null;
        spellIndex = null;
        formationPick = null;
        formationMode = false;
        defendMode = null;
        defendActor = null;
        defendSkill = null;
        defendSpell = null;
    }
    renderBoards(before);
    renderSpells();
    knownHp = hpMap();
    restoreSelection();
    renderReward();
    renderHint();
    renderSkillWidget();
    renderClash();
    updateClock();
    animateNewMoves();
    document.getElementById('surrender').hidden = state.status !== 'ACTIVE';
}

function renderSpells() {
    const hand = document.getElementById('spellHand');
    const meta = document.getElementById('spellMeta');
    const enemyMeta = document.getElementById('enemySpells');
    if (!hand) return;
    const cards = (state.me && state.me.spellHand) || [];
    const deckCount = (state.me && state.me.spellDeckCount) || 0;
    if (meta) meta.textContent = 'Рука ' + cards.length + ' · колода ' + deckCount;
    if (enemyMeta) {
        enemyMeta.textContent = 'У соперника в руке ' + ((state.enemy && state.enemy.spellHandCount) || 0)
            + ', в колоде ' + ((state.enemy && state.enemy.spellDeckCount) || 0);
    }
    const hoveredSpellKey = hoverSpell ? (hoverSpell.code || hoverSpell.name) : null;
    hoverSpell = null;
    hand.innerHTML = '';
    cards.forEach((spell, index) => {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'spell-card rarity-' + (spell.rarity || '') + (spellIndex === index ? ' selected' : '');
        if (spell.imageUrl) {
            button.innerHTML = '<img src="' + escapeHtml(spell.imageUrl) + '" alt="">'
                + '<span class="mini-mana">' + escapeHtml(String(spell.manaCost || 0)) + '</span>'
                + '<span class="mini-name">' + escapeHtml(spell.name || '') + '</span>';
        } else {
            button.innerHTML = '<strong>' + spell.name + '</strong><span>' + spell.manaCost + ' манны</span><span>'
                + (spell.description || '') + '</span>';
        }
        button.disabled = state.status !== 'ACTIVE' || !state.myTurn || animating
            || (state.phase === 'DEFEND' && spell.spellType !== 'HEAL')
            || state.phase === 'PURSUIT';
        button.addEventListener('mouseenter', () => {
            hoverSpell = spell;
            hoverSkill = null;
            renderSkillWidget();
        });
        button.addEventListener('mouseleave', () => {
            if (hoverSpell === spell) hoverSpell = null;
            renderSkillWidget();
        });
        if (hoveredSpellKey && (spell.code || spell.name) === hoveredSpellKey) hoverSpell = spell;
        button.addEventListener('click', () => {
            if (animating || state.status !== 'ACTIVE' || !state.myTurn) return;
            if (state.phase === 'DEFEND') {
                if (spell.spellType !== 'HEAL') return;
                defendMode = 'HEAL';
                defendSpell = index;
                defendSkill = null;
                renderHint();
                return;
            }
            spellIndex = index;
            actorSlot = null;
            action = null;
            skillSlot = null;
            document.querySelectorAll('.fighter').forEach(item => item.classList.remove('selected'));
            renderSpells();
            renderHint();
        });
        hand.appendChild(button);
    });
}

function onFighterClick(button) {
    if (animating || state.status !== 'ACTIVE' || !state.myTurn) return;
    if (button.classList.contains('dead') || Number(button.dataset.hp) <= 0) return;
    const side = button.dataset.side;
    const slot = Number(button.dataset.slot);
    if (state.phase === 'PURSUIT') return;
    if (state.phase === 'DEFEND') {
        onDefendClick(side, slot);
        return;
    }
    if (formationMode && side === 'ALLY') {
        if (formationPick == null) {
            formationPick = slot;
            renderHint();
            return;
        }
        post('/cards/battle/' + battleId + '/formation', { slotA: formationPick, slotB: slot }).then(() => {
            formationPick = null;
            formationMode = false;
        });
        return;
    }
    if (spellIndex != null) {
        const spell = ((state.me && state.me.spellHand) || [])[spellIndex];
        if (!spell) return;
        if (spell.spellType === 'HEAL' && side !== 'ALLY') return;
        if (spell.spellType !== 'HEAL' && side !== 'ENEMY') return;
        post('/cards/battle/' + battleId + '/spell', {
            handIndex: spellIndex,
            targetSide: side,
            targetSlot: slot
        }).then(() => {
            spellIndex = null;
            actorSlot = null;
            action = null;
            skillSlot = null;
        });
        return;
    }
    if (side === 'ALLY' && action == null) {
        actorSlot = slot;
        action = null;
        skillSlot = null;
        spellIndex = null;
        document.querySelectorAll('.fighter').forEach(item => item.classList.remove('selected'));
        button.classList.add('selected');
        renderHint();
        fitBattleCards();
        requestAnimationFrame(() => {
            fitBattleCards();
            drawMatchupArrows();
            renderSkillWidget();
        });
        return;
    }
    if (actorSlot == null || action == null) return;
    if (action === 'HEAL' && side !== 'ALLY') return;
    if (action !== 'HEAL' && side !== 'ENEMY') return;
    post('/cards/battle/' + battleId + '/play', {
        actorSlot,
        action,
        skillSlot,
        targetSide: side,
        targetSlot: slot
    }).then(() => {
        actorSlot = null;
        action = null;
        skillSlot = null;
        spellIndex = null;
    });
}

function onDefendClick(side, slot) {
    if (side !== 'ALLY') return;
    if (defendMode === 'BUFF') {
        post('/cards/battle/' + battleId + '/defend', {
            action: 'BUFF',
            actorSlot: slot,
            skillSlot: 0,
            targetSide: 'ALLY',
            targetSlot: slot
        }).then(() => {
            defendMode = null;
        });
        return;
    }
    if (defendMode === 'PROTECT') {
        if (defendActor == null) {
            defendActor = slot;
            renderHint();
            return;
        }
        post('/cards/battle/' + battleId + '/defend', {
            action: 'PROTECT',
            actorSlot: defendActor,
            skillSlot: 0,
            targetSide: 'ALLY',
            targetSlot: slot
        }).then(() => {
            defendMode = null;
            defendActor = null;
        });
        return;
    }
    if (defendMode === 'HEAL') {
        if (defendSpell != null) {
            post('/cards/battle/' + battleId + '/defend', {
                action: 'SPELL',
                actorSlot: slot,
                skillSlot: 0,
                spellHandIndex: defendSpell,
                targetSide: 'ALLY',
                targetSlot: slot
            }).then(() => {
                defendMode = null;
                defendSpell = null;
            });
            return;
        }
        if (defendActor == null) {
            defendActor = slot;
            renderHint();
            return;
        }
        if (defendSkill == null) return;
        post('/cards/battle/' + battleId + '/defend', {
            action: 'HEAL',
            actorSlot: defendActor,
            skillSlot: defendSkill,
            targetSide: 'ALLY',
            targetSlot: slot
        }).then(() => {
            defendMode = null;
            defendActor = null;
            defendSkill = null;
        });
    }
}

function renderPhaseActions() {
    const box = document.getElementById('phaseActions');
    if (!box) return;
    box.innerHTML = '';
    if (state.status !== 'ACTIVE' || !state.myTurn || animating) return;
    if (state.phase === 'PURSUIT') {
        box.appendChild(phaseButton('Отпустить', () => post('/cards/battle/' + battleId + '/pursuit', { choice: 'RELEASE' })));
        box.appendChild(phaseButton('Преследовать', () => post('/cards/battle/' + battleId + '/pursuit', { choice: 'PURSUE' })));
        return;
    }
    if (state.phase === 'DEFEND') {
        box.appendChild(phaseButton('Пропустить защиту', () => post('/cards/battle/' + battleId + '/defend', {
            action: 'SKIP', actorSlot: 0, skillSlot: 0, targetSide: 'ALLY', targetSlot: 0
        })));
        box.appendChild(phaseButton('Усилить', () => {
            defendMode = 'BUFF';
            defendActor = null;
            defendSkill = null;
            defendSpell = null;
            renderHint();
        }));
        box.appendChild(phaseButton('Полечить', () => {
            defendMode = 'HEAL';
            defendActor = null;
            defendSkill = null;
            defendSpell = null;
            renderHint();
        }));
        box.appendChild(phaseButton('Защитить', () => {
            defendMode = 'PROTECT';
            defendActor = null;
            renderHint();
        }));
        return;
    }
    if (state.phase === 'DECLARE' && !state.formationUsed) {
        box.appendChild(phaseButton('Сменить строй', () => {
            formationMode = true;
            formationPick = null;
            renderHint();
        }));
    }
}

function phaseButton(label, onClick) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'secondary';
    button.textContent = label;
    button.addEventListener('click', onClick);
    return button;
}

document.getElementById('surrender').addEventListener('click', () => {
    post('/cards/battle/' + battleId + '/give-up', {});
});

document.getElementById('leaveBattle')?.addEventListener('click', leaveBattleWindows);
document.getElementById('openDrop')?.addEventListener('click', () => {
    dropOpened = true;
    openDropWindow();
});

window.addEventListener('resize', () => {
    fitBattleCards();
    drawMatchupArrows();
    renderSkillWidget();
});

async function poll() {
    if (animating) return;
    try {
        const response = await fetch('/cards/battle/' + battleId + '/state', { credentials: 'same-origin' });
        if (!response.ok) return;
        applyState(await response.json());
    } catch (ex) {
        // keep the last drawn board if a poll fails
    }
}

function startClock() {
    clearInterval(tickHandle);
    tickHandle = setInterval(() => {
        if (state.status === 'ACTIVE') {
            state.remainingMs = Math.max(0, state.remainingMs - 250);
            updateClock();
            if (state.remainingMs === 0) poll();
        }
    }, 250);
}

function freshEvents(next) {
    const list = (next && next.events) || [];
    return list.filter(event => event && event.seq > lastEventSeq);
}

function wait(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

function prefersReducedMotion() {
    return window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
}

function cardNodeById(cardId) {
    if (cardId == null) return null;
    return document.querySelector('.fighter[data-card-id="' + cardId + '"]');
}

function fighterById(cardId) {
    return tableCards(state.me).concat(tableCards(state.enemy)).find(card => card.playerCardId === cardId) || null;
}

function spriteUrl(card, pose) {
    if (!card) return '';
    if (pose === 'attack') return card.attackSpriteUrl || card.idleSpriteUrl || '';
    if (pose === 'cast') return card.castSpriteUrl || card.idleSpriteUrl || '';
    return card.idleSpriteUrl || card.attackSpriteUrl || '';
}

function showPop(node, text, extraClass) {
    if (!node) return;
    const pop = document.createElement('span');
    pop.className = 'damage-pop' + (extraClass ? ' ' + extraClass : '');
    pop.textContent = text;
    node.appendChild(pop);
    setTimeout(() => pop.remove(), 1200);
}

function flashNode(node, className, ms) {
    if (!node) return;
    node.classList.add(className);
    setTimeout(() => node.classList.remove(className), ms || 980);
}

function playImpact(event) {
    const target = cardNodeById(event.targetCardId);
    const actor = cardNodeById(event.actorCardId);
    if (event.kind === 'MANA') {
        flashNode(actor || target, 'mana-flash', 860);
        return;
    }
    if (event.kind === 'SKIP') return;
    if (event.miss || event.kind === 'MISS') {
        flashNode(target, 'miss-dodge', 820);
        showPop(target, 'мимо', 'miss-pop');
        return;
    }
    if (event.kind === 'HEAL' || event.kind === 'SPELL_HEAL') {
        flashNode(target, 'heal-flash', 980);
        showPop(target, '+' + (event.amount || 0), 'heal-pop');
        return;
    }
    if (event.kind === 'BUFF' || event.kind === 'GUARD') {
        flashNode(target || actor, 'heal-flash', 980);
        showPop(target || actor, event.kind === 'BUFF' ? '+2 защита' : 'щит', 'heal-pop');
        return;
    }
    if (event.kind === 'CURSE' || event.kind === 'SPELL_CURSE') {
        flashNode(target, 'curse-flash', 980);
        return;
    }
    if (event.kind === 'DOT' || event.kind === 'ATTACK' || event.kind === 'CRIT' || event.kind === 'SPELL_ATTACK') {
        flashNode(target, event.crit || event.kind === 'CRIT' ? 'crit-flash' : 'hit-flash', event.crit ? 1200 : 980);
        showPop(target, '−' + (event.amount || 0), event.crit || event.kind === 'CRIT' ? 'crit-pop' : '');
        if (event.died && target && target.dataset.deadArt !== '1') {
            setTimeout(() => target.classList.add('flipped'), 480);
        }
    }
}

function layerPoint(node, layerRect) {
    const rect = node.getBoundingClientRect();
    return {
        x: rect.left - layerRect.left + rect.width / 2,
        y: rect.top - layerRect.top,
        h: rect.height
    };
}

function placeSprite(img, point) {
    img.style.height = Math.max(72, Math.round(point.h * 1.08)) + 'px';
    img.style.transform = 'translate(' + point.x + 'px, ' + point.y + 'px) translate(-50%, 0)';
}

async function leapSprite(actorNode, targetNode, card, pose, miss) {
    const layer = document.getElementById('spriteLayer');
    const url = spriteUrl(card, 'idle');
    if (!layer || !actorNode || !targetNode || !url) return false;
    const img = document.createElement('img');
    img.src = url;
    img.alt = '';
    layer.appendChild(img);
    actorNode.classList.add('acting');
    const layerRect = layer.getBoundingClientRect();
    const from = layerPoint(actorNode, layerRect);
    const to = layerPoint(targetNode, layerRect);
    if (miss) to.x += targetNode.classList.contains('enemy') ? 18 : -18;
    placeSprite(img, from);
    await wait(80);
    img.style.transition = 'transform 560ms ease';
    placeSprite(img, to);
    await wait(600);
    const poseUrl = spriteUrl(card, pose);
    if (poseUrl) img.src = poseUrl;
    await wait(380);
    img.style.transition = 'transform 520ms ease';
    placeSprite(img, from);
    await wait(560);
    img.remove();
    actorNode.classList.remove('acting');
    return true;
}

async function playOneEvent(event) {
    if (!event) return;
    const actorNode = cardNodeById(event.actorCardId);
    const targetNode = cardNodeById(event.targetCardId);
    const actor = fighterById(event.actorCardId);
    const leapKinds = {
        ATTACK: 1, CRIT: 1, MISS: 1, HEAL: 1, CURSE: 1,
        SPELL_ATTACK: 1, SPELL_HEAL: 1, SPELL_CURSE: 1, GUARD: 1, BUFF: 1
    };
    if (!prefersReducedMotion() && leapKinds[event.kind] && actorNode && targetNode) {
        const moved = await leapSprite(actorNode, targetNode, actor, event.pose || 'attack', event.miss || event.kind === 'MISS');
        playImpact(event);
        await wait(moved ? 480 : 820);
        return;
    }
    playImpact(event);
    await wait(prefersReducedMotion() ? 80 : 820);
}

async function playEventQueue(events) {
    for (const event of events) {
        await playOneEvent(event);
    }
}

applyState(state);
startClock();
setInterval(poll, 2000);
