function qs(sel, root) {
    return (root || document).querySelector(sel);
}

function qsa(sel, root) {
    return [...(root || document).querySelectorAll(sel)];
}

function bindTabs(root) {
    qsa('[data-tabs]', root).forEach(bar => {
        const group = bar.dataset.tabs;
        const panes = qsa('[data-pane-group="' + group + '"]');
        const buttons = qsa('[data-tab]', bar);
        const show = name => {
            buttons.forEach(button => button.classList.toggle('active', button.dataset.tab === name));
            panes.forEach(pane => {
                pane.hidden = pane.dataset.pane !== name;
            });
            window.dispatchEvent(new Event('world:layout'));
        };
        buttons.forEach(button => button.addEventListener('click', () => show(button.dataset.tab)));
        const start = buttons.find(button => button.classList.contains('active')) || buttons[0];
        if (start) show(start.dataset.tab);
    });
}

const CARD_RATIO = 5 / 7;
const CARD_GAP = 10;
const CARD_MIN_W = 156;

function fitCardGrid(container, count) {
    if (!container) return { width: 150, height: 210, cols: 1, rows: 1, pageSize: 1 };
    const width = Math.max(container.clientWidth, CARD_MIN_W);
    const height = Math.max(container.clientHeight, Math.round(CARD_MIN_W / CARD_RATIO));
    const total = Math.max(1, count);
    let best = { width: CARD_MIN_W, height: Math.round(CARD_MIN_W / CARD_RATIO), cols: 1, rows: 1, pageSize: 1 };
    for (let cols = 1; cols <= total; cols++) {
        const rows = Math.ceil(total / cols);
        let cardW = (width - CARD_GAP * (cols - 1)) / cols;
        let cardH = cardW / CARD_RATIO;
        const needH = cardH * rows + CARD_GAP * (rows - 1);
        if (needH > height) {
            cardH = (height - CARD_GAP * (rows - 1)) / rows;
            cardW = cardH * CARD_RATIO;
        }
        if (cardW >= CARD_MIN_W && cardW > best.width) {
            best = { width: cardW, height: cardH, cols, rows, pageSize: total };
        }
    }
    if (best.pageSize < total) {
        const cols = Math.max(1, Math.floor((width + CARD_GAP) / (CARD_MIN_W + CARD_GAP)));
        const rows = Math.max(1, Math.floor((height + CARD_GAP) / (CARD_MIN_W / CARD_RATIO + CARD_GAP)));
        best = {
            width: Math.min(CARD_MIN_W + 24, (width - CARD_GAP * (cols - 1)) / cols),
            height: 0,
            cols,
            rows,
            pageSize: cols * rows
        };
        best.height = best.width / CARD_RATIO;
    }
    container.style.setProperty('--card-w', Math.floor(best.width) + 'px');
    container.style.setProperty('--card-h', Math.floor(best.height) + 'px');
    container.style.gridTemplateColumns = 'repeat(' + best.cols + ', ' + Math.floor(best.width) + 'px)';
    return best;
}

function bindPager(list, items, pager, sizeFn) {
    if (!list || !pager) return () => {};
    let page = 0;
    const render = () => {
        const size = Math.max(1, sizeFn());
        const pages = Math.max(1, Math.ceil(items().length / size));
        page = Math.min(page, pages - 1);
        const start = page * size;
        items().forEach((item, index) => {
            item.hidden = index < start || index >= start + size;
        });
        const label = pager.querySelector('[data-page-label]');
        const prev = pager.querySelector('[data-page-prev]');
        const next = pager.querySelector('[data-page-next]');
        if (label) label.textContent = 'Экран ' + (page + 1) + ' из ' + pages;
        if (prev) prev.disabled = page <= 0;
        if (next) next.disabled = page >= pages - 1;
        pager.hidden = pages <= 1 && items().length <= size;
    };
    pager.querySelector('[data-page-prev]')?.addEventListener('click', () => {
        page = Math.max(0, page - 1);
        render();
    });
    pager.querySelector('[data-page-next]')?.addEventListener('click', () => {
        page += 1;
        render();
    });
    return render;
}

function closeFilterMenus(except) {
    qsa('.world-filter').forEach(filter => {
        if (filter === except) return;
        const menu = qs('.world-filter-menu', filter);
        const button = qs('[data-filter-btn]', filter);
        if (menu) menu.hidden = true;
        if (button) button.setAttribute('aria-expanded', 'false');
        filter.classList.remove('open');
    });
}

function bindFilterMenus(onChange) {
    qsa('.world-filter').forEach(filter => {
        const input = qs('input[type="hidden"]', filter);
        const button = qs('[data-filter-btn]', filter);
        const menu = qs('.world-filter-menu', filter);
        if (!input || !button || !menu) return;
        button.setAttribute('aria-expanded', 'false');
        button.addEventListener('click', event => {
            event.preventDefault();
            event.stopPropagation();
            const open = menu.hidden;
            closeFilterMenus(filter);
            menu.hidden = !open;
            button.setAttribute('aria-expanded', open ? 'true' : 'false');
            filter.classList.toggle('open', open);
        });
        qsa('button[data-value]', menu).forEach(option => {
            option.addEventListener('click', event => {
                event.preventDefault();
                event.stopPropagation();
                input.value = option.dataset.value || '';
                button.textContent = option.textContent;
                qsa('button[data-value]', menu).forEach(item => item.classList.toggle('active', item === option));
                closeFilterMenus();
                onChange();
            });
        });
    });
    document.addEventListener('click', () => closeFilterMenus());
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape') closeFilterMenus();
    });
}

function bindCollection() {
    const grid = qs('#collectionGrid');
    if (!grid) return;
    const cards = qsa('.game-card', grid);
    const empty = qs('#collectionEmpty');
    const pager = qs('#collectionPager');
    const race = qs('#filterRace');
    const klass = qs('#filterClass');
    const rarity = qs('#filterRarity');
    const stars = qs('#filterStars');
    const matched = () => cards.filter(card => !card.hiddenFilter);
    const applyFilters = () => {
        cards.forEach(card => {
            const ok = (!race.value || card.dataset.race === race.value)
                && (!klass || !klass.value || card.dataset.class === klass.value)
                && (!rarity.value || card.dataset.rarity === rarity.value)
                && (!stars.value || card.dataset.stars === stars.value);
            card.hiddenFilter = !ok;
            if (!ok) card.hidden = true;
        });
        if (empty) empty.hidden = matched().length > 0;
        renderPage();
        fitCardGrid(grid, Math.max(1, matched().filter(card => !card.hidden).length));
    };
    const renderPage = bindPager(grid, matched, pager, () => fitCardGrid(grid, matched().length).pageSize);
    bindFilterMenus(applyFilters);
    window.addEventListener('world:layout', applyFilters);
    window.addEventListener('resize', applyFilters);
    requestAnimationFrame(applyFilters);
    applyFilters();
}

function bindTables() {
    qsa('[data-page-table]').forEach(table => {
        const rows = qsa('tbody tr', table);
        const pager = qs('#' + table.dataset.pageTable);
        const pane = table.closest('.world-pane') || table.parentElement;
        const render = bindPager(table, () => rows, pager, () => {
            const available = Math.max(pane ? pane.clientHeight : 0, table.clientHeight, 160);
            return Math.max(1, Math.floor((available - 48) / 42));
        });
        window.addEventListener('world:layout', render);
        window.addEventListener('resize', render);
        requestAnimationFrame(render);
        render();
    });
}

bindTabs(document);
bindCollection();
bindTables();
window.dispatchEvent(new Event('world:layout'));
