/* Tier presentation stays separate from the capture-count rules in atlas.js. */
(() => {
  'use strict';
  const tiers = window.GanpanAtlas.tiers;
  const escape = value => String(value).replace(/[&<>"']/g, char => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[char]));

  function badge(name) {
    const index = tiers.findIndex(tier => tier.name === name);
    if (index < 0) return '';
    const tier = tiers[index];
    const key = tier.name.toLowerCase();
    const monogram = ['I', 'B', 'S', 'G', 'P', 'D', 'M', 'C'][index];
    return `<svg class="tier-badge tier-badge--${key}" viewBox="0 0 80 80" role="img" aria-label="${escape(name)} tier emblem" style="--tier-color:${tier.color}">
      <path class="tier-badge-rays" d="M40 1v8M40 71v8M1 40h8m62 0h8M12 12l6 6m44 44 6 6M68 12l-6 6M18 62l-6 6"/>
      <path class="tier-badge-wings" d="M12 27 2 22l5 20 13 8m48-23 10-5-5 20-13 8"/>
      <path class="tier-badge-crown" d="M22 17 29 7l11 9L51 7l7 10-4 7H26z"/>
      <path class="tier-badge-shield" d="M40 10 62 20v26c0 13-13 22-22 27-9-5-22-14-22-27V20z"/>
      <path class="tier-badge-facet" d="M40 17 56 24v20c0 10-9 17-16 21-7-4-16-11-16-21V24z"/>
      <text x="40" y="50" text-anchor="middle">${monogram}</text>
    </svg>`;
  }

  function roadmap(totalCount) {
    const active = window.GanpanAtlas.calculateTier(totalCount).currentTier;
    return `<section class="atlas-roadmap" aria-labelledby="atlas-roadmap-title"><h3 id="atlas-roadmap-title">Tier goals</h3><p>Every sign you capture moves you forward.</p><div class="atlas-roadmap-list">${tiers.map((tier, index) => {
      const next = tiers[index + 1];
      const range = next ? `${tier.min}–${next.min - 1} signs` : `${tier.min}+ signs`;
      const goal = index === 0 ? 'Starting tier' : `Collect ${tier.min} signs`;
      const state = totalCount >= tier.min ? tier.name === active ? 'current' : 'earned' : 'locked';
      return `<div class="atlas-tier-step ${state}">${badge(tier.name)}<div><strong>${escape(tier.name)}</strong><span>${range}</span></div><small>${goal}</small></div>`;
    }).join('')}</div></section>`;
  }

  window.GanpanTierView = { badge, roadmap };
})();
