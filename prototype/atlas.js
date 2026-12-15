(() => {
  'use strict';

  const categories = [
    { id: 'cafe', name: 'Cafés & bakeries', mark: '☕', keywords: ['카페', '커피', '디저트', '베이커리', '빵', '스타벅스'] },
    { id: 'restaurant', name: 'Restaurant', mark: '🍜', keywords: ['식당', '집', '찌개', '고기', '치킨', '갈비', '분식', '밥', '국밥'] },
    { id: 'pharmacy', name: 'Health', mark: '✚', keywords: ['약국', '의원', '병원', '내과', '치과', '약'] },
    { id: 'mart', name: 'Shops & marts', mark: '▣', keywords: ['마트', '편의점', '슈퍼', 'GS25', 'CU'] },
    { id: 'beauty', name: 'Beauty', mark: '✿', keywords: ['미용실', '헤어', '뷰티', '네일', '살롱'] },
    { id: 'entertainment', name: 'Play & fun', mark: '♫', keywords: ['노래방', 'PC방', '당구장', '코인노래연습장'] },
    { id: 'transport', name: 'Getting around', mark: '➜', keywords: ['역', '정류장', '주차장'] },
    { id: 'other', name: 'More signs', mark: '✦', keywords: [] },
  ];
  const tiers = [
    { name: 'Bronze', min: 0, color: '#a66c46' },
    { name: 'Silver', min: 10, color: '#8090a4' },
    { name: 'Gold', min: 25, color: '#bd8b2a' },
    { name: 'Platinum', min: 45, color: '#309b87' },
    { name: 'Diamond', min: 70, color: '#419ac4' },
  ];

  function classifyCategory(extractedText) {
    const text = String(extractedText || '').normalize('NFKC');
    const compact = text.replace(/\s+/g, '').toUpperCase();
    const upper = text.toUpperCase();
    let best = 'other', length = 0;
    for (const category of categories) for (const word of category.keywords) {
      const keyword = word.toUpperCase();
      let found;
      if (['GS25', 'CU', 'PC방'].includes(keyword)) found = new RegExp(`(^|[^A-Z0-9])${keyword}(?=$|[^A-Z0-9])`).test(upper);
      else if (word === '약') found = /(^|[^가-힣])약(?=$|[^가-힣])/.test(text);
      else if (word === '역') found = (text.match(/[가-힣]+/g) || []).some(token => token.endsWith('역') && !['지역', '무역', '영역', '병역', '반역'].includes(token));
      else if (word === '집') found = /집(?=$|[^가-힣])/.test(text);
      else found = compact.includes(keyword);
      if (found && word.length > length) { best = category.id; length = word.length; }
    }
    return best;
  }

  function calculateTier(totalCount) {
    if (!Number.isSafeInteger(totalCount) || totalCount < 0) throw new RangeError('Count must be a non-negative integer');
    const index = tiers.findLastIndex(tier => totalCount >= tier.min);
    const tier = tiers[index], next = tiers[index + 1];
    return {
      currentTier: tier.name,
      tierColor: tier.color,
      minCount: tier.min,
      maxCount: next ? next.min : null,
      progressPercentage: next ? Math.round((totalCount - tier.min) / (next.min - tier.min) * 100) : 100,
      isTierUp: totalCount > 0 && totalCount === tier.min,
    };
  }

  function summarize(records) {
    const categoryCounts = Object.fromEntries(categories.map(category => [category.id, 0]));
    for (const record of records) if (Object.hasOwn(categoryCounts, record.categoryId)) categoryCounts[record.categoryId]++;
    return { totalCount: records.length, categoryCounts, tier: { ...calculateTier(records.length), isTierUp: false } };
  }

  function createStore(indexedDB = typeof window!=='undefined'?window.indexedDB:undefined) {
    let databasePromise;
    function open() {
      if (!indexedDB) return Promise.reject(new Error('This browser cannot save a collection.'));
      if (!databasePromise) databasePromise = new Promise((resolve, reject) => {
        const request = indexedDB.open('k-sign-photo-collection', 1);
        request.onupgradeneeded = () => {
          const store = request.result.createObjectStore('captured_signs', { keyPath: 'id', autoIncrement: true });
          store.createIndex('category_id', 'categoryId');
          store.createIndex('captured_at', 'capturedAt');
        };
        request.onsuccess = () => resolve(request.result);
        request.onerror = () => reject(request.error || new Error('Could not open the collection.'));
      }).catch(error => { databasePromise = null; throw error; });
      return databasePromise;
    }
    async function request(mode, operation) {
      const db = await open();
      return new Promise((resolve, reject) => {
        const transaction = db.transaction('captured_signs', mode);
        const action = operation(transaction.objectStore('captured_signs'));
        let result;
        action.onsuccess = () => { result = action.result; };
        action.onerror = () => reject(action.error || new Error('Could not update the collection.'));
        transaction.oncomplete = () => resolve(result);
        transaction.onerror = () => reject(transaction.error || new Error('Could not update the collection.'));
        transaction.onabort = () => reject(transaction.error || new Error('Could not update the collection.'));
      });
    }
    return {
      async list() { return (await request('readonly', store => store.getAll())).sort((a, b) => b.capturedAt - a.capturedAt || b.id - a.id); },
      add(record) { return request('readwrite', store => store.add(record)); },
      remove(id) { return request('readwrite', store => store.delete(id)); },
    };
  }

  function preparePhoto(file) {
    if (!file || !/^image\//.test(file.type) || file.size > 15 * 1024 * 1024) return Promise.reject(new Error('Choose an image under 15 MB.'));
    return new Promise((resolve, reject) => {
      const url = URL.createObjectURL(file), image = new Image();
      image.onload = () => {
        URL.revokeObjectURL(url);
        try {
          const width = image.naturalWidth, height = image.naturalHeight;
          if (!width || !height) throw new Error('Could not read this photo.');
          const scale = Math.min(1, 1000 / Math.max(width, height));
          const canvas = document.createElement('canvas');
          canvas.width = Math.max(1, Math.round(width * scale));
          canvas.height = Math.max(1, Math.round(height * scale));
          const context = canvas.getContext('2d');
          if (!context) throw new Error('Could not prepare this photo.');
          context.drawImage(image, 0, 0, canvas.width, canvas.height);
          resolve(canvas.toDataURL('image/jpeg', .76));
        } catch (error) { reject(error); }
      };
      image.onerror = () => { URL.revokeObjectURL(url); reject(new Error('Could not read this photo. Try a JPG or PNG.')); };
      image.src = url;
    });
  }

  const api={ categories, tiers, classifyCategory, calculateTier, summarize, createStore, preparePhoto };
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else window.GanpanAtlas=api;
})();
