'use strict';
const byId = id => document.getElementById(id);
const entries = Array.from(document.querySelectorAll('#home .app'));
const query = byId('query');
function show(id) {
    document.querySelectorAll('section').forEach(section => section.hidden = section.id !== id);
}
function filterApps() {
    const matches = search(entries, query.value);
    byId('empty').hidden = matches.length !== 0;
    const grid = byId('grid');
    grid.textContent = '';
    for (const entry of matches) {
        const button = entry.cloneNode(true);
        button.removeAttribute('id');
        button.querySelector('span').removeAttribute('id');
        grid.appendChild(button);
    }
}
function clearSearch() {
    query.value = '';
    filterApps();
}
let finishIntro;
function goHome() {
    if (finishIntro) finishIntro();
    query.blur();
    show('home');
}
byId('open').onclick = () => {
    clearSearch();
    show('apps');
};
byId('return').onclick = goHome;
byId('clear').onclick = clearSearch;
query.oninput = filterApps;
document.addEventListener('click', event => {
    const button = event.target.closest('button[data-app]');
    if (button) location.href = 'derzhava://launch/' + button.dataset.app;
});
function battery(value) {
    const known = value >= 0 && value <= 100;
    document.querySelectorAll('.level').forEach(el => el.textContent = known ? value + '%' : '—');
    document.querySelectorAll('.battery').forEach(el => el.style.backgroundSize = (known ? value : 0) + '% 100%');
}
const zone = {timeZone: 'Europe/Moscow'};
const clockFormat = new Intl.DateTimeFormat('ru-RU', {...zone, hour:'2-digit', minute:'2-digit'});
const dateFormat = new Intl.DateTimeFormat('ru-RU', {...zone, weekday:'long', day:'numeric', month:'long'});
const calendar = new Intl.DateTimeFormat('en-US', {...zone, year:'numeric', month:'numeric', day:'numeric'});
const forms = {one:'день', few:'дня', many:'дней', other:'дней'};
function tick() {
    const now = new Date();
    document.querySelectorAll('time').forEach(el => el.textContent = clockFormat.format(now));
    byId('date').textContent = dateFormat.format(now);
    const [month, day, year] = calendar.format(now).split('/').map(Number);
    const days = daysUntilJune(year, month, day);
    byId('days').textContent = days + ' ' + forms[new Intl.PluralRules('ru').select(days)];
}
if (location.hash === '#home') goHome();
else {
    show('intro');
    finishIntro = scheduleIntro(() => show('home'));
    byId('skip').onclick = goHome;
}
tick();
setInterval(tick, 1000);
