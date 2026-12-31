#!/usr/bin/env node
// The places that the globe of site/projects/torricelli/steiner3d.html finds by name (?cities=…). Writes cities.txt there,
// one place a line, the more populous first: English name | Russian name | country | latitude | longitude | other names.
// And for each more language of the names (?labels=…) a file cities-xx.txt: line by line the names of the same places, empty
// where the name is the English one. One more language is a word in LABELS here, a column in place-names.txt and a line in
// LABELS of my-cities.js; Natural Earth has 26.
// Plain Node, no packages; run by hand, the result is committed:
//
//   curl -sSLO https://raw.githubusercontent.com/nvkelso/natural-earth-vector/master/geojson/ne_10m_populated_places.geojson
//   node scripts/cities.js ne_10m_populated_places.geojson      # Natural Earth 1:10m, public domain
'use strict';
const fs = require('fs'), path = require('path');

/** What people call a place but Natural Earth does not list as one: islands mostly. They win over a city with the same name. */
const PLACES = `
Mallorca|Мальорка|ES|39.62|2.99|Majorca,Майорка
Menorca|Менорка|ES|39.97|4.08|Minorca
Ibiza|Ибица|ES|38.98|1.43|
Tenerife|Тенерифе|ES|28.27|-16.60|
Gran Canaria|Гран-Канария|ES|27.96|-15.60|
Lanzarote|Лансароте|ES|29.04|-13.63|
Fuerteventura|Фуэртевентура|ES|28.40|-14.00|
Canary Islands|Канарские острова|ES|28.30|-16.00|Канары
Madeira|Мадейра|PT|32.75|-17.00|
Azores|Азорские острова|PT|37.80|-25.50|Азоры
Crete|Крит|GR|35.24|24.81|
Rhodes|Родос|GR|36.17|27.93|
Corfu|Корфу|GR|39.60|19.85|
Santorini|Санторини|GR|36.40|25.43|
Cyprus|Кипр|CY|35.05|33.20|
Malta|Мальта|MT|35.90|14.45|
Sicily|Сицилия|IT|37.60|14.02|
Sardinia|Сардиния|IT|40.10|9.05|
Corsica|Корсика|FR|42.15|9.10|
Iceland|Исландия|IS|64.96|-19.02|
Greenland|Гренландия|GL|72.00|-40.00|
Spitsbergen|Шпицберген|NO|78.75|16.00|Svalbard
Bali|Бали|ID|-8.41|115.19|
Phuket|Пхукет|TH|7.95|98.34|
Ko Samui|Самуи|TH|9.51|100.01|Koh Samui
Sri Lanka|Шри-Ланка|LK|7.87|80.77|
Maldives|Мальдивы|MV|3.20|73.22|
Seychelles|Сейшелы|SC|-4.68|55.49|
Mauritius|Маврикий|MU|-20.30|57.58|
Madagascar|Мадагаскар|MG|-19.00|46.70|
Zanzibar|Занзибар|TZ|-6.14|39.36|
Goa|Гоа|IN|15.30|74.08|
Hainan|Хайнань|CN|19.20|109.70|
Sakhalin|Сахалин|RU|50.50|143.00|
Baikal|Байкал|RU|53.50|108.00|Lake Baikal,озеро Байкал
Kamchatka|Камчатка|RU|56.00|159.00|
Hawaii|Гавайи|US|20.80|-156.30|
Maui|Мауи|US|20.80|-156.33|
Long Island|Лонг-Айленд|US|40.80|-73.20|
Manhattan|Манхэттен|US|40.78|-73.97|
Brooklyn|Бруклин|US|40.65|-73.95|
Puerto Rico|Пуэрто-Рико|PR|18.22|-66.43|
Cuba|Куба|CU|21.80|-79.50|
Jamaica|Ямайка|JM|18.11|-77.30|
Bahamas|Багамы|BS|24.70|-78.00|Багамские острова
Barbados|Барбадос|BB|13.18|-59.55|
Bermuda|Бермуды|BM|32.31|-64.75|Бермудские острова
Galapagos|Галапагосы|EC|-0.80|-91.00|Галапагосские острова
Easter Island|Остров Пасхи|CL|-27.12|-109.35|Rapa Nui
Tahiti|Таити|PF|-17.65|-149.45|
Fiji|Фиджи|FJ|-17.80|178.00|
`.trim().split('\n');

/** Names that Natural Earth leaves out: older ones and short ones. */
const ALSO = {
  'Kharkiv': 'Kharkov', 'Odessa': 'Odesa', 'Lviv': 'Lvov', 'Dnipro': 'Dnepropetrovsk,Днепропетровск,Днепр', 'Saint Petersburg': 'St Petersburg,Петербург,СПб,Питер',
  'Moscow': 'Moskva', 'New York City': 'NYC', 'Los Angeles': 'LA', 'San Francisco': 'SF', 'Washington': 'Washington DC',
  'Mumbai': 'Bombay,Бомбей', 'Beijing': 'Peking', 'Ho Chi Minh City': 'Saigon,Сайгон', 'Almaty': 'Alma-Ata,Алма-Ата', 'Astana': 'Nur-Sultan,Нур-Султан',
  'Chișinău': 'Kishinev', 'Kyiv': 'Kiev', 'Yekaterinburg': 'Ekaterinburg', 'Tel Aviv': 'Tel-Aviv',
};

/** Where the names of Natural Earth are out of date. */
const NOW = { 'Nur-Sultan': ['Astana', 'Астана'], 'Almaty': ['Almaty', 'Алматы'] };

/** The languages that have a file of their own, and the names of PLACES in them: Natural Earth's too, from its layers of
    islands, lakes and countries, corrected by hand. */
const LABELS = ['zh', 'hi', 'es', 'ar', 'fr', 'bn', 'pt', 'id', 'de', 'ja'];
const PLACE_NAMES = new Map(fs.readFileSync(path.join(__dirname, 'place-names.txt'), 'utf8').trim().split('\n').map(line => {
  const [en, ...names] = line.split('|');
  if (names.length !== LABELS.length || names.some(n => !n)) throw new Error('place-names.txt: ' + line);
  return [en, names];
}));
const NOW_LABELS = {
  'Astana': ['阿斯塔纳', 'अस्ताना', 'Astaná', 'أستانا', 'Astana', 'আস্তানা', 'Astana', 'Astana', 'Astana', 'アスタナ'],
  'Almaty': { es: 'Almaty' },
};
/** Every tenth Chinese name of Natural Earth has traditional letters among the simplified ones: pairs, the simplified second. */
const SIMPLE = new Map('亞亚倫伦傑杰內内凱凯別别劍剑勞劳區区喬乔圖图奧奥實实寧宁岡冈島岛庫库徹彻愛爱懷怀揚扬東东棟栋橋桥欽钦歐欧歷历溫温漢汉澤泽濟济灣湾烏乌爾尔瑪玛盧卢約约納纳紐纽紹绍綠绿維维緬缅縣县羅罗聖圣茲兹華华萊莱萬万葉叶蓋盖薩萨蘇苏蘭兰裏里訥讷諾诺謝谢讓让豐丰貝贝貢贡費费賈贾賓宾賽赛贊赞車车農农連连達达邁迈鄧邓錫锡鎮镇長长門门開开關关陽阳雙双韋韦順顺頓顿馬马魯鲁鮑鲍麗丽麥麦齊齐龍龙龐庞廣广灘滩戶户兒儿聯联專专諫谏義义興兴夢梦領领來来檳槟崑昆瓊琼曉晓恆恒總总統统軍军蘿萝誇夸將将綏绥儂侬碼码當当孫孙濱滨佈布彥彦楨桢巿市鷹鹰樂乐樓楼峽峡極极環环寬宽鮭鲑魚鱼麼么'.match(/../gu).map(pair => [...pair]));
const simplified = s => s.replace(/./gu, c => SIMPLE.get(c) || c);
/** One name out of "Biel/Bienne", without "(Chile)": the country is not a part of it. */
const oneName = s => s.replace(/\s*[(（].*?[)）]/g, '').split('/')[0].trim();
/** The words for "city" that stand at the end of a name in an office, not on a map: 京都市, 東京都, 大田广域, 顺化市社. */
const OFFICE = { ja: /(?<=..)((特別|広域|直轄)?市|郡|(?<=^東京)都)$/u, zh: /(广域|特别|特级|市社)$/u };

/** The columns of the files cities-xx.txt: PLACES first, then the cities. */
const columns = LABELS.map((_, i) => PLACES.map(line => {
  const en = line.split('|')[0], names = PLACE_NAMES.get(en);
  if (!names) throw new Error('place-names.txt has no ' + en);
  return names[i] === en ? '' : names[i];
}));
function labels(p) {
  const en = (NOW[p.NAME_EN] || [p.NAME_EN])[0], now = NOW_LABELS[en] || [];
  LABELS.forEach((code, i) => {
    let name = now[i] || now[code] || oneName(p['NAME_' + code.toUpperCase()]);
    if (code === 'zh') name = simplified(name);
    if (OFFICE[code]) name = name.replace(OFFICE[code], '');
    if (!name || name.includes('|')) throw new Error(`no name in ${code}: ${en}`);
    columns[i].push(name === en ? '' : name);
  });
}

const norm = s => s.toLowerCase().normalize('NFD').replace(/[^\p{L}\p{N}]/gu, '');
const cities = JSON.parse(fs.readFileSync(process.argv[2], 'utf8')).features.map(f => f.properties)
  .sort((a, b) => b.POP_MAX - a.POP_MAX).map(p => {
    labels(p);
    const [en, ru] = NOW[p.NAME_EN] || [p.NAME_EN, p.NAME_RU], seen = new Set([norm(en), norm(ru)]);
    const also = [p.NAME, p.NAMEASCII, p.NAMEALT, ...(ALSO[en] || '').split(',')]
      .flatMap(n => (n || '').split('|')).map(n => n.trim()).filter(n => norm(n) && !seen.has(norm(n)) && seen.add(norm(n)));
    delete ALSO[en];
    return [en, ru, /^[A-Z]{2}$/.test(p.ISO_A2) ? p.ISO_A2 : '', p.LATITUDE.toFixed(2), p.LONGITUDE.toFixed(2), also.join()].join('|');
  });
if (Object.keys(ALSO).length) throw new Error('no such city: ' + Object.keys(ALSO));
const out = path.join(__dirname, '../site/projects/torricelli/cities.txt');
fs.writeFileSync(out, [...PLACES, ...cities].join('\n') + '\n');
console.log(path.relative(process.cwd(), out), PLACES.length + cities.length, 'places,', fs.statSync(out).size, 'bytes');
LABELS.forEach((code, i) => {
  const file = path.join(path.dirname(out), `cities-${code}.txt`);
  if (columns[i].length !== PLACES.length + cities.length) throw new Error(file);
  fs.writeFileSync(file, columns[i].join('\n') + '\n');
  console.log(path.relative(process.cwd(), file), fs.statSync(file).size, 'bytes');
});
