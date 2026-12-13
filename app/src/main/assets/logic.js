'use strict';
function daysUntilJune(year, month, day) {
    const today = Date.UTC(year, month - 1, day);
    const next = Date.UTC(year, 5, 12) < today ? year + 1 : year;
    return (Date.UTC(next, 5, 12) - today) / 86400000;
}

function search(entries, query) {
    const term = query.trim().toLowerCase();
    return entries.filter(entry => entry.dataset.key.includes(term));
}

function scheduleIntro(done, schedule = setTimeout, cancel = clearTimeout) {
    let active = true;
    function finish() {
        if (!active) return;
        active = false;
        cancel(timer);
        done();
    }
    const timer = schedule(finish, 3500);
    return finish;
}
