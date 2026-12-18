(() => {
    'use strict';
    const more = document.getElementById('more');
    const rail = document.querySelector('.rail');
    function menu(open) {
        more.setAttribute('aria-expanded', String(open));
        rail.classList.toggle('menu-open', open);
    }
    more.addEventListener('click', () => menu(more.getAttribute('aria-expanded') !== 'true'));
    document.addEventListener('click', e => { if (!rail.contains(e.target)) menu(false); });
    document.addEventListener('keydown', e => {
        if (e.key === 'Escape' && rail.classList.contains('menu-open')) {
            menu(false);
            more.focus();
        }
    });
    document.getElementById('refresh')?.addEventListener('click', () => window.location.reload());
    window.addEventListener('pageshow', e => { if (e.persisted) window.location.reload(); });
    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', event => {
            if (!window.confirm(form.dataset.confirm)) event.preventDefault();
            else form.querySelector('button[type=submit]').disabled = true;
        });
    });

    const colors = ['#566de6', '#f9c74d', '#ffa787', '#5dc0b7', '#beaff8'];
    function svg(parent, tag, attributes, label) {
        const element = document.createElementNS('http://www.w3.org/2000/svg', tag);
        for (const [key,value] of Object.entries(attributes)) element.setAttribute(key, value);
        if (label !== undefined) element.textContent = label;
        parent.append(element);
        return element;
    }
    const ring = document.querySelector('.ring svg');
    if (ring) {
        const amounts = [...document.querySelectorAll('.category-list li')].map(li => Number(li.dataset.amount));
        const total = amounts.reduce((sum, n) => sum + n, 0);
        let offset = 0;
        amounts.forEach((n,i) => {
            if (!total || !n) return;
            const length = n / total * 100;
            const width = length - Math.min(.36, length/4);
            svg(ring, 'circle', {
                cx:50,cy:50,r:40,pathLength:100,fill:'none',stroke:colors[i],'stroke-width':19,
                'stroke-dasharray':width+' '+(100-width),'stroke-dashoffset':-offset,transform:'rotate(-90 50 50)'
            });
            offset += length;
        });
    }

    const plot = document.querySelector('.plot');
    if (!plot) return;
    const chart = plot.querySelector('svg');
    const rows = [...plot.querySelectorAll('[data-day]')].map(({dataset:d}) => ({
        day:d.day, member:+d.member, guest:+d.guest, tracked:d.day>=plot.dataset.start
    }));
    const peak = Math.max(0, ...rows.map(d => d.member + d.guest));
    const step = Math.max(1, Math.ceil(peak/5));
    plot.querySelector('.empty-chart').hidden = peak !== 0;
    function draw() {
        const w = plot.clientWidth, h = plot.clientHeight;
        if (!w || !h || !rows.length) return;
        chart.replaceChildren();
        const left = 10 + String(5*step).length*8, bottom = h-28, height = bottom-15;
        const spacing = (w-left-4)/rows.length;
        const unit = height/(5*step);
        for (let i=0; i<=5; i++) {
            const y = bottom-i*height/5;
            svg(chart,'line',{x1:left,y1:y,x2:w-1,y2:y,stroke:i?'#d0d7e7':'#a4afc4','stroke-dasharray':i?'2 4':'none'});
            svg(chart,'text',{x:left-8,y:y+4,'text-anchor':'end'},i*step);
        }
        const every = Math.ceil(44/spacing);
        rows.forEach((d,i) => {
            const x = left+spacing*(i+.5), bar = Math.min(spacing*.5,39);
            const group = svg(chart,'g',{});
            const caption = d.day+' '+(d.tracked ? '회원 '+d.member+'회, 비회원 '+d.guest+'회' : '집계 시작 전');
            svg(group,'title',{},caption);
            svg(group,'rect',{x:x-spacing/2,y:0,width:spacing,height:bottom,fill:'transparent'});
            if (d.tracked) {
                let y=bottom;
                [d.member,d.guest].forEach((amount,j) => {
                    if(!amount) return;
                    y-=amount*unit;
                    svg(group,'rect',{x:x-bar/2,y,width:bar,height:amount*unit,fill:colors[j]});
                });
                if (d.member+d.guest && spacing>=28) {
                    svg(group,'text',{x,y:y-5,'text-anchor':'middle'},d.member+d.guest);
                }
            }
            if ((rows.length-1-i)%every===0) {
                const labelX = Math.min(w-16,Math.max(left+8,x));
                svg(chart,'text',{x:labelX,y:h-6,'text-anchor':'middle'},d.day.slice(5).replace('-','.'));
            }
        });
    }
    draw();
    new ResizeObserver(draw).observe(plot);
})();
