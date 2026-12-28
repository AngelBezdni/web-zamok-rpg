const boot = window.deckBuilder || { cards: [], deckIds: [], spells: [], spellDeckIds: [] };
const cards = boot.cards || [];
const byId = new Map(cards.map(card => [String(card.playerCardId), card]));
const slots = [null, null, null, null, null];
const spells = boot.spells || [];
const spellById = new Map(spells.map(spell => [String(spell.playerSpellId), spell]));
const spellSlots = [null, null, null, null, null, null, null, null, null, null];
let selectedId = null;
let inspectId = null;
let dragId = null;
let poolPage = 0;
let selectedSpellId = null;
let inspectSpellId = null;
let dragSpellId = null;
let spellPage = 0;
let deckTab = 'heroes';

(boot.deckIds || []).slice(0, 5).forEach((id, index) => {
    if (id != null && byId.has(String(id))) slots[index] = String(id);
});
(boot.spellDeckIds || []).slice(0, 10).forEach((id, index) => {
    if (id != null && spellById.has(String(id))) spellSlots[index] = String(id);
});

function skillTitle(name) {
    const text = String(name || '');
    const cut = text.indexOf(': ');
    return cut >= 0 ? text.slice(cut + 2) : text;
}

function skillFace(skill) {
    const open = Boolean(skill.open);
    const tail = open
        ? ' · ' + (skill.brief || skill.effect || '')
        : ' · откроется на ' + skill.slot + '★';
    return '<span class="' + (open ? 'skill-open' : 'skill-locked') + '">'
        + escapeHtml(skill.slot + '. ' + skillTitle(skill.name) + tail) + '</span>';
}

function raceBadge(card) {
    if (!card || !card.raceCode) return '';
    const code = String(card.raceCode).toLowerCase();
    return '<span class="card-badge card-race" title="' + escapeHtml(card.raceName || '') + '">'
        + '<img src="/img/races/' + escapeHtml(code) + '.svg" alt=""></span>';
}

function cardFace(card) {
    const image = card.imageUrl
        ? '<img src="' + escapeHtml(card.imageUrl) + '" alt="' + escapeHtml(card.name) + '">'
        : '';
    const skills = (card.skills || []).map(skillFace).join('')
        + (card.heroSkills || []).map(skill => '<span class="skill-open"><span>'
            + escapeHtml((skill.slot > 0 ? 'Герой. ' : '') + skill.name)
            + '</span><span> · ' + escapeHtml(skill.brief || skill.effect || '') + '</span></span>').join('');
    return '<span class="card-face-art">' + image
        + '<span class="card-badge card-level">' + escapeHtml(card.stars + '★') + '</span>'
        + raceBadge(card)
        + '<span class="card-badge card-vitals"><span>HP ' + escapeHtml(card.durability)
        + '</span><span>Мана ' + escapeHtml(card.startMana || 3) + '</span></span></span>'
        + '<span class="card-face-caption"><strong class="card-face-name">' + escapeHtml(card.name) + '</strong>'
        + '<span class="card-face-skills"><span class="eyebrow">'
        + escapeHtml(card.raceName + ' · ' + (card.className || '') + ' · ' + (card.rarityLabel || card.rarity || ''))
        + '</span>' + skills + '</span></span>';
}

function fitDeckCards(container, count, minWidth, extraHeight) {
    if (!container) return 8;
    const ratio = 5 / 7;
    const gap = 10;
    const width = Math.max(container.clientWidth, minWidth);
    const height = Math.max(container.clientHeight - (extraHeight || 0), Math.round(minWidth / ratio));
    const total = Math.max(1, count);
    let bestW = 0;
    let bestCols = 1;
    for (let cols = 1; cols <= total; cols++) {
        const rows = Math.ceil(total / cols);
        let cardW = (width - gap * (cols - 1)) / cols;
        let cardH = cardW / ratio;
        if (cardH * rows + gap * (rows - 1) > height) {
            cardH = (height - gap * (rows - 1)) / rows;
            cardW = cardH * ratio;
        }
        if (cardW >= minWidth && cardW > bestW) {
            bestW = cardW;
            bestCols = cols;
        }
    }
    let pageSize = total;
    if (bestW < minWidth) {
        bestCols = Math.max(1, Math.floor((width + gap) / (minWidth + gap)));
        const rows = Math.max(1, Math.floor((height + gap) / (minWidth / ratio + gap)));
        bestW = Math.min(minWidth + 20, (width - gap * (bestCols - 1)) / bestCols);
        pageSize = bestCols * rows;
    }
    container.style.setProperty('--card-w', Math.floor(bestW) + 'px');
    container.style.setProperty('--card-h', Math.floor(bestW / ratio) + 'px');
    container.style.gridTemplateColumns = 'repeat(' + bestCols + ', ' + Math.floor(bestW) + 'px)';
    return pageSize;
}

function escapeHtml(text) {
    return String(text || '').replace(/[&<>"']/g, ch => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[ch]));
}

function inspectCard(cardId) {
    inspectId = cardId ? String(cardId) : null;
    renderInspect();
    document.querySelectorAll('.deck-card, .deck-slot').forEach(node => {
        const id = node.dataset.cardId || '';
        node.classList.toggle('inspected', Boolean(inspectId) && id === inspectId);
    });
}

function bindInspect(node, cardId) {
    if (!cardId) return;
    node.dataset.cardId = String(cardId);
    node.addEventListener('mouseenter', () => inspectCard(cardId));
    node.addEventListener('focus', () => inspectCard(cardId));
}

function inspectHtml(card) {
    if (!card) {
        return '<h3>Навыки карты</h3><p class="muted">Наведите курсор или нажмите карту, чтобы сравнить умения перед выбором в колоду.</p>';
    }
    const image = card.imageUrl
        ? '<img src="' + escapeHtml(card.imageUrl) + '" alt="' + escapeHtml(card.name) + '">'
        : '<div></div>';
    const skills = (card.skills || []).map(skill => {
        const tail = skill.open
            ? ' · ' + (skill.effect || skill.brief || '')
            : ' · откроется на ' + skill.slot + '★';
        return '<li class="' + (skill.open ? 'skill-open' : 'skill-locked') + '">'
            + escapeHtml(skill.slot + '. ' + skillTitle(skill.name) + tail) + '</li>';
    }).join('') + (card.heroSkills || []).map(skill => {
        return '<li class="skill-open">'
            + escapeHtml((skill.slot > 0 ? 'Герой. ' : '') + skill.name + ' · ' + (skill.effect || skill.brief || ''))
            + '</li>';
    }).join('');
    const onTable = slots.includes(String(card.playerCardId));
    return '<div class="deck-inspect-head">'
        + '<h3>Навыки карты</h3>'
        + (onTable ? '<button type="button" class="secondary" data-inspect-return>Вернуть в колоду</button>' : '')
        + '</div>'
        + '<div class="deck-inspect-card">'
        + image
        + '<div>'
        + '<strong>' + escapeHtml(card.name) + '</strong>'
        + '<p class="muted">' + escapeHtml(card.raceName + ' · ' + (card.className || '') + ' · ' + (card.rarityLabel || card.rarity || '') + ' · ' + card.stars + '★ · HP ' + card.durability + ' · мана ' + (card.startMana || 3) + ' · скорость ' + (card.speed || 0) + ' · выносливость ' + (card.endurance || 0)) + '</p>'
        + '<ul class="deck-inspect-skills">' + skills + '</ul>'
        + '</div></div>';
}

function renderInspect() {
    const card = inspectId ? byId.get(inspectId) : null;
    ['deckInspect'].forEach(id => {
        const root = document.getElementById(id);
        if (!root) return;
        root.innerHTML = inspectHtml(card);
        const back = root.querySelector('[data-inspect-return]');
        if (back && card) {
            back.addEventListener('click', () => {
                const index = slots.indexOf(String(card.playerCardId));
                if (index >= 0) clearSlot(index);
            });
        }
    });
}

function usedIds() {
    return new Set(slots.filter(Boolean));
}

function placeCard(cardId, slotIndex) {
    const current = slots.indexOf(cardId);
    if (current >= 0) slots[current] = null;
    if (slots[slotIndex] && slots[slotIndex] !== cardId) {
        const displaced = slots[slotIndex];
        slots[slotIndex] = cardId;
        if (current >= 0) slots[current] = displaced;
    } else {
        slots[slotIndex] = cardId;
    }
    selectedId = null;
    inspectId = String(cardId);
    render();
}

function clearSlot(slotIndex) {
    slots[slotIndex] = null;
    selectedId = null;
    render();
}

function renderSlots() {
    const root = document.getElementById('deckSlots');
    fitDeckCards(root, 5, 108, 22);
    root.innerHTML = '';
    slots.forEach((cardId, index) => {
        const cell = document.createElement('div');
        cell.className = 'deck-slot-cell';
        const caption = document.createElement('span');
        caption.className = 'slot-label';
        caption.textContent = index === 0 ? 'Главный герой' : 'Место ' + (index + 1);
        const slot = document.createElement('button');
        slot.type = 'button';
        slot.className = 'deck-slot' + (cardId ? ' filled' : '') + (index === 0 ? ' hero-slot' : '');
        slot.dataset.slot = String(index);
        if (cardId && byId.has(cardId)) {
            const card = byId.get(cardId);
            slot.classList.add('race-' + card.raceCode, 'rarity-' + card.rarity);
            slot.innerHTML = cardFace(card);
            bindInspect(slot, cardId);
            if (inspectId === cardId) slot.classList.add('inspected');
        } else {
            slot.innerHTML = '<span class="slot-empty">Свободное место</span>';
        }
        slot.addEventListener('click', () => {
            if (selectedId) {
                placeCard(selectedId, index);
                return;
            }
            if (cardId) {
                selectedId = cardId;
                inspectCard(cardId);
            }
        });
        slot.addEventListener('dragover', event => {
            event.preventDefault();
            slot.classList.add('drop-ready');
        });
        slot.addEventListener('dragleave', () => slot.classList.remove('drop-ready'));
        slot.addEventListener('drop', event => {
            event.preventDefault();
            slot.classList.remove('drop-ready');
            const id = event.dataTransfer.getData('text/plain') || dragId;
            if (id) placeCard(id, index);
        });
        if (cardId) {
            slot.draggable = true;
            slot.addEventListener('dragstart', event => {
                dragId = cardId;
                event.dataTransfer.setData('text/plain', cardId);
            });
        }
        cell.appendChild(caption);
        cell.appendChild(slot);
        root.appendChild(cell);
    });
}

function poolCards() {
    const used = usedIds();
    return cards.filter(card => !used.has(String(card.playerCardId)));
}

function poolPageSize() {
    return fitDeckCards(document.getElementById('deckPool'), poolCards().length, 108);
}

function renderPool() {
    const root = document.getElementById('deckPool');
    root.innerHTML = '';
    const available = poolCards();
    const size = poolPageSize();
    const pages = Math.max(1, Math.ceil(available.length / size));
    poolPage = Math.min(poolPage, pages - 1);
    available.slice(poolPage * size, poolPage * size + size).forEach(card => {
        const id = String(card.playerCardId);
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'deck-card race-' + card.raceCode + ' rarity-' + card.rarity + (selectedId === id ? ' selected' : '');
        button.draggable = true;
        button.dataset.cardId = id;
        button.innerHTML = cardFace(card);
        bindInspect(button, id);
        if (inspectId === id) button.classList.add('inspected');
        button.addEventListener('click', () => {
            if (selectedId && slots.includes(selectedId) && selectedId !== id) {
                selectedId = id;
                inspectId = id;
                render();
                return;
            }
            selectedId = selectedId === id ? null : id;
            inspectId = id;
            render();
        });
        button.addEventListener('dragstart', event => {
            dragId = id;
            selectedId = id;
            event.dataTransfer.setData('text/plain', id);
        });
        root.appendChild(button);
    });
    const pager = document.getElementById('deckPoolPager');
    if (pager) {
        pager.hidden = pages <= 1;
        const label = pager.querySelector('[data-page-label]');
        const prev = pager.querySelector('[data-page-prev]');
        const next = pager.querySelector('[data-page-next]');
        if (label) label.textContent = 'Экран ' + (poolPage + 1) + ' из ' + pages;
        if (prev) prev.disabled = poolPage <= 0;
        if (next) next.disabled = poolPage >= pages - 1;
    }
}

function returnCardToPool(cardId) {
    const index = slots.indexOf(String(cardId || ''));
    if (index >= 0) clearSlot(index);
}

function bindPoolDrop() {
    const root = document.getElementById('deckPoolWrap') || document.getElementById('deckPool');
    root.addEventListener('dragover', event => {
        event.preventDefault();
        root.classList.add('drop-ready');
    });
    root.addEventListener('dragleave', () => root.classList.remove('drop-ready'));
    root.addEventListener('drop', event => {
        event.preventDefault();
        root.classList.remove('drop-ready');
        const id = event.dataTransfer.getData('text/plain') || dragId;
        returnCardToPool(id);
    });
    root.addEventListener('click', event => {
        if (event.target.closest('.deck-card')) return;
        if (selectedId && slots.includes(selectedId)) returnCardToPool(selectedId);
    });
}

function renderInputs() {
    const root = document.getElementById('deckInputs');
    root.innerHTML = '';
    slots.forEach(cardId => {
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = 'cardIds';
        input.value = cardId || '';
        root.appendChild(input);
    });
    spellSlots.filter(Boolean).forEach(spellId => {
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = 'spellIds';
        input.value = spellId;
        root.appendChild(input);
    });
    document.getElementById('deckSave').disabled = slots.some(id => !id);
}

function raceBonusText(count) {
    if (count === 2) return '+1 стойкости';
    if (count === 3) return '+1 урона, +2 стойкости';
    if (count === 4) return '+1 силы, +2 урона, +3 стойкости';
    if (count === 5) return '+2 силы, +3 урона, +4 стойкости, +1 стартовой манны';
    return '';
}

function diversityText(distinct) {
    if (distinct >= 5) return '+2 интеллекта, +1 урона, +1 стартовой манны';
    if (distinct === 4) return '+1 интеллекта, +1 стартовой манны';
    if (distinct === 3) return '+1 интеллекта';
    return '';
}

function renderCombo() {
    const list = document.getElementById('deckComboLines');
    if (!list) return;
    list.innerHTML = '';
    const chosen = slots.filter(Boolean).map(id => byId.get(id)).filter(Boolean);
    if (chosen.length < 5) {
        const item = document.createElement('li');
        item.textContent = 'Положите 5 карт на стол, чтобы увидеть бонусы этой колоды.';
        list.appendChild(item);
        return;
    }
    const counts = new Map();
    chosen.forEach(card => {
        const key = card.raceCode;
        const current = counts.get(key) || { name: card.raceName, count: 0 };
        current.count += 1;
        counts.set(key, current);
    });
    counts.forEach(entry => {
        if (entry.count >= 2) {
            const item = document.createElement('li');
            item.textContent = entry.name + ' ×' + entry.count + ': ' + raceBonusText(entry.count);
            list.appendChild(item);
        }
    });
    const mixed = diversityText(counts.size);
    if (mixed) {
        const item = document.createElement('li');
        item.textContent = 'Смешанный строй, рас ' + counts.size + ': ' + mixed;
        list.appendChild(item);
    }
    if (!list.children.length) {
        const item = document.createElement('li');
        item.textContent = 'Расовых связок нет.';
        list.appendChild(item);
    }
}

function spellFace(spell) {
    return '<strong>' + escapeHtml(spell.name) + '</strong>'
        + '<span>' + escapeHtml((spell.rarityLabel || spell.rarity || '') + ' · ' + spell.manaCost + ' манны') + '</span>'
        + '<span>' + escapeHtml(spell.description) + '</span>';
}

function renderSpellSlots() {
    const root = document.getElementById('spellSlots');
    if (!root) return;
    root.innerHTML = '';
    spellSlots.forEach((spellId, index) => {
        const cell = document.createElement('div');
        cell.className = 'deck-slot-cell';
        const label = document.createElement('span');
        label.className = 'slot-label';
        label.textContent = 'Заклинание ' + (index + 1);
        const slot = document.createElement('button');
        slot.type = 'button';
        slot.className = 'spell-slot' + (spellId ? ' filled' : '');
        slot.dataset.slot = String(index);
        const spell = spellId ? spellById.get(spellId) : null;
        if (spell) {
            slot.className += ' spell-face rarity-' + (spell.rarity || '');
            slot.innerHTML = spellFace(spell);
            slot.draggable = true;
        } else {
            slot.textContent = 'Пусто';
        }
        slot.addEventListener('click', () => {
            if (spellId) {
                inspectSpellId = spellId;
                selectedSpellId = spellId;
                renderSpellInspect();
                return;
            }
            if (selectedSpellId && !spellSlots.includes(selectedSpellId)) {
                spellSlots[index] = selectedSpellId;
                selectedSpellId = null;
                render();
            }
        });
        slot.addEventListener('dragstart', event => {
            if (!spellId) return;
            dragSpellId = spellId;
            event.dataTransfer.setData('text/plain', spellId);
        });
        slot.addEventListener('dragover', event => event.preventDefault());
        slot.addEventListener('drop', event => {
            event.preventDefault();
            const id = event.dataTransfer.getData('text/plain') || dragSpellId;
            placeSpell(id, index);
        });
        cell.appendChild(label);
        cell.appendChild(slot);
        root.appendChild(cell);
    });
    fitDeckCards(root, 10, 72, 18);
}

function unusedSpells() {
    return spells.filter(spell => !spellSlots.includes(String(spell.playerSpellId)));
}

function renderSpellPool() {
    const root = document.getElementById('spellPool');
    if (!root) return;
    const pool = unusedSpells();
    const pageSize = fitDeckCards(root, Math.max(pool.length, 1), 72, 0);
    const pages = Math.max(1, Math.ceil(pool.length / pageSize));
    spellPage = Math.min(spellPage, pages - 1);
    root.innerHTML = '';
    pool.slice(spellPage * pageSize, spellPage * pageSize + pageSize).forEach(spell => {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'deck-card spell-face rarity-' + (spell.rarity || '');
        button.draggable = true;
        button.innerHTML = spellFace(spell);
        button.addEventListener('click', () => {
            selectedSpellId = String(spell.playerSpellId);
            inspectSpellId = selectedSpellId;
            renderSpellInspect();
        });
        button.addEventListener('dragstart', event => {
            dragSpellId = String(spell.playerSpellId);
            event.dataTransfer.setData('text/plain', dragSpellId);
        });
        root.appendChild(button);
    });
    const pager = document.getElementById('spellPoolPager');
    if (pager) {
        pager.querySelector('[data-page-label]').textContent = 'Экран ' + (spellPage + 1) + ' из ' + pages;
        pager.querySelector('[data-page-prev]').disabled = spellPage <= 0;
        pager.querySelector('[data-page-next]').disabled = spellPage >= pages - 1;
    }
}

function renderSpellInspect() {
    const root = document.getElementById('spellInspect');
    if (!root) return;
    const spell = inspectSpellId ? spellById.get(inspectSpellId) : null;
    if (!spell) {
        root.innerHTML = '<h3>Заклинание</h3><p class="muted">Нажмите заклинание, чтобы увидеть стоимость и эффект.</p>';
        return;
    }
    const inDeck = spellSlots.includes(String(spell.playerSpellId));
    root.innerHTML = '<h3>' + escapeHtml(spell.name) + '</h3>'
        + '<p>' + escapeHtml(spell.description) + '</p>'
        + '<p class="muted">' + escapeHtml((spell.rarityLabel || '') + ' · ' + spell.manaCost + ' манны') + '</p>'
        + (inDeck ? '<button type="button" class="secondary" id="spellReturn">Вернуть в колоду</button>' : '');
    document.getElementById('spellReturn')?.addEventListener('click', () => returnSpellToPool(String(spell.playerSpellId)));
}

function placeSpell(id, index) {
    const spellId = String(id || '');
    if (!spellById.has(spellId)) return;
    const current = spellSlots.indexOf(spellId);
    if (current >= 0) spellSlots[current] = spellSlots[index];
    spellSlots[index] = spellId;
    selectedSpellId = null;
    inspectSpellId = spellId;
    render();
}

function returnSpellToPool(id) {
    const index = spellSlots.indexOf(String(id));
    if (index >= 0) spellSlots[index] = null;
    selectedSpellId = null;
    render();
}

function showDeckTab(tab) {
    deckTab = tab;
    document.getElementById('heroPane').hidden = tab !== 'heroes';
    document.getElementById('spellPane').hidden = tab !== 'spells';
    document.querySelectorAll('[data-deck-tab]').forEach(button => {
        button.classList.toggle('active', button.dataset.deckTab === tab);
    });
    render();
}

function render() {
    renderSlots();
    renderPool();
    renderSpellSlots();
    renderSpellPool();
    renderInputs();
    renderCombo();
    renderInspect();
    renderSpellInspect();
    const spellHint = document.querySelector('#spellPane > .muted');
    if (spellHint) {
        const taken = spellSlots.filter(Boolean).length;
        spellHint.textContent = 'С собой взято ' + taken + ' из 10 заклинаний. Только выбранные попадут в бой. Нажмите заклинание, затем свободное место, или перетащите его.';
    }
}

document.querySelector('.deck-builder').addEventListener('submit', event => {
    if (slots.some(id => !id)) {
        event.preventDefault();
    }
});
document.querySelectorAll('[data-deck-tab]').forEach(button => {
    button.addEventListener('click', () => showDeckTab(button.dataset.deckTab));
});
document.getElementById('spellPoolWrap')?.addEventListener('dragover', event => event.preventDefault());
document.getElementById('spellPoolWrap')?.addEventListener('drop', event => {
    event.preventDefault();
    returnSpellToPool(event.dataTransfer.getData('text/plain') || dragSpellId);
});
document.getElementById('spellPoolPager')?.querySelector('[data-page-prev]')?.addEventListener('click', () => {
    spellPage = Math.max(0, spellPage - 1);
    render();
});
document.getElementById('spellPoolPager')?.querySelector('[data-page-next]')?.addEventListener('click', () => {
    spellPage += 1;
    render();
});

bindPoolDrop();
document.getElementById('deckPoolPager')?.querySelector('[data-page-prev]')?.addEventListener('click', () => {
    poolPage = Math.max(0, poolPage - 1);
    render();
});
document.getElementById('deckPoolPager')?.querySelector('[data-page-next]')?.addEventListener('click', () => {
    poolPage += 1;
    render();
});
window.addEventListener('resize', render);
window.addEventListener('world:layout', render);
render();
