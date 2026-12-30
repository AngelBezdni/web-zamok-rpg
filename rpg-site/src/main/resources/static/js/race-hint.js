(function () {
    const hint = window.raceHint;
    const button = document.getElementById('raceHintBtn');
    const overlay = document.getElementById('raceHintOverlay');
    const close = document.getElementById('raceHintClose');
    const cycles = document.getElementById('raceHintCycles');
    const text = document.getElementById('raceHintText');
    if (!button || !overlay || !hint) return;

    const names = {};
    (hint.races || []).forEach(race => { names[race.code] = race.name; });

    function raceOrder() {
        const grouped = [];
        (hint.cycles || []).forEach(cycle => {
            (cycle || []).forEach(code => {
                if (!grouped.includes(code)) grouped.push(code);
            });
        });
        (hint.races || []).forEach(race => {
            if (!grouped.includes(race.code)) grouped.push(race.code);
        });
        return grouped;
    }

    function drawPolygon() {
        const codes = raceOrder();
        const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
        svg.setAttribute('viewBox', '-24 -8 568 544');
        svg.setAttribute('class', 'race-polygon');
        const cx = 260;
        const cy = 260;
        const radius = 168;
        const points = codes.map((code, index) => {
            const angle = -Math.PI / 2 + (index * 2 * Math.PI) / codes.length;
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

        const defs = document.createElementNS('http://www.w3.org/2000/svg', 'defs');
        defs.innerHTML = '<marker id="racePolyArrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M 0 0 L 10 5 L 0 10 z" fill="#f0cc84"></path></marker>';
        svg.appendChild(defs);

        const outline = document.createElementNS('http://www.w3.org/2000/svg', 'polygon');
        outline.setAttribute('points', points.map(point => point.x + ',' + point.y).join(' '));
        outline.setAttribute('fill', 'none');
        outline.setAttribute('stroke', '#6d5a3a');
        outline.setAttribute('stroke-width', '2');
        svg.appendChild(outline);

        (hint.advantages || []).forEach(row => {
            const from = byCode[row.attacker];
            const to = byCode[row.defender];
            if (!from || !to) return;
            const dx = to.x - from.x;
            const dy = to.y - from.y;
            const length = Math.hypot(dx, dy) || 1;
            const pad = 22;
            const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
            line.setAttribute('x1', from.x + dx / length * pad);
            line.setAttribute('y1', from.y + dy / length * pad);
            line.setAttribute('x2', to.x - dx / length * pad);
            line.setAttribute('y2', to.y - dy / length * pad);
            line.setAttribute('stroke', '#f0cc84');
            line.setAttribute('stroke-width', '2');
            line.setAttribute('marker-end', 'url(#racePolyArrow)');
            svg.appendChild(line);
        });

        points.forEach(point => {
            const circle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
            circle.setAttribute('cx', point.x);
            circle.setAttribute('cy', point.y);
            circle.setAttribute('r', '16');
            circle.setAttribute('fill', '#2a2118');
            circle.setAttribute('stroke', '#f0cc84');
            svg.appendChild(circle);
            const label = document.createElementNS('http://www.w3.org/2000/svg', 'text');
            label.setAttribute('x', point.lx);
            label.setAttribute('y', point.ly + 4);
            label.setAttribute('text-anchor', 'middle');
            label.setAttribute('fill', '#f7efe4');
            label.setAttribute('font-size', '13');
            label.textContent = names[point.code] || point.code;
            svg.appendChild(label);
        });
        return svg;
    }

    cycles.innerHTML = '';
    cycles.appendChild(drawPolygon());
    text.textContent = (hint.text || '') + ' Стрелка идёт от атакующей расы к защищающейся: бонус +'
        + (hint.diceBonus || 2) + ' к броску получает атакующий.';

    function open() { overlay.hidden = false; }
    function hide() { overlay.hidden = true; }
    button.addEventListener('click', open);
    close?.addEventListener('click', hide);
    overlay.addEventListener('click', event => {
        if (event.target === overlay) hide();
    });
})();
