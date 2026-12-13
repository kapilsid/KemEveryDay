/*
 * Kemistri Everyday — browser challenge engine.
 *
 * A faithful JavaScript port of the Android game's deterministic core so a friend can play the
 * exact same Daily Molecule Board in a browser from a challenge link. It mirrors, in order:
 *   core/game/DeterministicRandom.kt, DailyPlan.kt, BoardGenerator.kt, GameEngine.kt (the parts
 *   reachable on the Daily board) and core/chemistry/FormulaParser.kt + SubstanceCatalog.kt.
 *
 * The catalogue is generated from the Kotlin source and checked against engine-produced fixtures;
 * see web/edbetter.uk/everyday/challenge/engine.test.mjs. Keep the two in step when the rules change.
 */
(function (root) {
  "use strict";

  const BOARD_SIZE = 5;
  const BOARD_CELLS = 25;
  const STARTING_MOVES = 20;
  const MISSION_TARGET = 10;
  const MAX_SELECTION_ATOMS = 12;
  const MAX_SHUFFLES = 1;
  const MAX_HINTS = 1;
  const FEATURED_BONUS = 25;
  const REACTION_BONUS = 50;
  const CHAIN_PAIR_BONUS = 5;
  const CHAIN_MAX_PAIRS = 6;
  const CATALYST_SYMBOL = "Pt";
  const PLAYABLE_ELEMENTS = ["H", "O", "C", "N", "Na", "Cl", "K", "S", "Ca", "Mg", "Li", "F"];

  const ATOM_WEIGHTS = [
    ["H", 6], ["O", 5], ["C", 3], ["N", 2],
    ["Na", 1], ["Cl", 1], ["K", 1], ["S", 1],
    ["Ca", 1], ["Mg", 1], ["Li", 1], ["F", 1],
  ];
  const ATOM_CAPS = {
    H: 10, O: 7, C: 7, N: 4, Na: 2, Cl: 2, K: 2, S: 2, Ca: 2, Mg: 2, Li: 2, F: 2,
  };
  const ATOM_RARITY = { H: 0, O: 0, C: 5, N: 5, Cl: 10, S: 10, Na: 15, K: 15, Ca: 15, Mg: 15, F: 15, Li: 20 };

  const MASK = (1n << 64n) - 1n;
  const toU = (v) => v & MASK;
  const signed = (u) => (u >= (1n << 63n) ? u - (1n << 64n) : u);

  /** SplitMix64, bit-for-bit identical to DeterministicRandom.kt. */
  class DeterministicRandom {
    constructor(seed) {
      this.state = toU(typeof seed === "bigint" ? seed : BigInt(seed));
    }
    nextLongU() {
      this.state = toU(this.state + toU(-7046029254386353131n));
      let v = this.state;
      v = toU((v ^ (v >> 30n)) * toU(-4658895280553007687n));
      v = toU((v ^ (v >> 27n)) * toU(-7723592293110705685n));
      return toU(v ^ (v >> 31n));
    }
    nextInt(bound) {
      if (bound <= 0) throw new Error("bound must be positive");
      const u = this.nextLongU() >> 1n;
      return Number(u % BigInt(bound));
    }
  }

  /** Fisher–Yates identical to `List.shuffled(DeterministicRandom)`. */
  function shuffled(list, random) {
    const items = list.slice();
    for (let i = items.length - 1; i >= 1; i--) {
      const j = random.nextInt(i + 1);
      const t = items[i]; items[i] = items[j]; items[j] = t;
    }
    return items;
  }

  // ---- SHA-256 (synchronous, for DailySeed) -------------------------------------------------
  const SHA_K = [
    0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
    0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
    0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
    0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
    0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
    0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
  ];
  function sha256Bytes(bytes) {
    const h = [0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a, 0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19];
    const bitLen = bytes.length * 8;
    const withOne = bytes.slice();
    withOne.push(0x80);
    while (withOne.length % 64 !== 56) withOne.push(0);
    const hi = Math.floor(bitLen / 0x100000000);
    const lo = bitLen >>> 0;
    withOne.push((hi >>> 24) & 255, (hi >>> 16) & 255, (hi >>> 8) & 255, hi & 255);
    withOne.push((lo >>> 24) & 255, (lo >>> 16) & 255, (lo >>> 8) & 255, lo & 255);
    const rotr = (x, n) => ((x >>> n) | (x << (32 - n))) >>> 0;
    for (let off = 0; off < withOne.length; off += 64) {
      const w = new Array(64);
      for (let i = 0; i < 16; i++) {
        w[i] = ((withOne[off + i * 4] << 24) | (withOne[off + i * 4 + 1] << 16) |
          (withOne[off + i * 4 + 2] << 8) | withOne[off + i * 4 + 3]) >>> 0;
      }
      for (let i = 16; i < 64; i++) {
        const s0 = (rotr(w[i - 15], 7) ^ rotr(w[i - 15], 18) ^ (w[i - 15] >>> 3)) >>> 0;
        const s1 = (rotr(w[i - 2], 17) ^ rotr(w[i - 2], 19) ^ (w[i - 2] >>> 10)) >>> 0;
        w[i] = (w[i - 16] + s0 + w[i - 7] + s1) >>> 0;
      }
      let [a, b, c, d, e, f, g, hh] = h;
      for (let i = 0; i < 64; i++) {
        const S1 = (rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25)) >>> 0;
        const ch = ((e & f) ^ (~e & g)) >>> 0;
        const t1 = (hh + S1 + ch + SHA_K[i] + w[i]) >>> 0;
        const S0 = (rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22)) >>> 0;
        const maj = ((a & b) ^ (a & c) ^ (b & c)) >>> 0;
        const t2 = (S0 + maj) >>> 0;
        hh = g; g = f; f = e; e = (d + t1) >>> 0;
        d = c; c = b; b = a; a = (t1 + t2) >>> 0;
      }
      h[0] = (h[0] + a) >>> 0; h[1] = (h[1] + b) >>> 0; h[2] = (h[2] + c) >>> 0; h[3] = (h[3] + d) >>> 0;
      h[4] = (h[4] + e) >>> 0; h[5] = (h[5] + f) >>> 0; h[6] = (h[6] + g) >>> 0; h[7] = (h[7] + hh) >>> 0;
    }
    const out = [];
    for (const word of h) out.push((word >>> 24) & 255, (word >>> 16) & 255, (word >>> 8) & 255, word & 255);
    return out;
  }
  function utf8Bytes(text) {
    const out = [];
    for (let i = 0; i < text.length; i++) {
      let c = text.charCodeAt(i);
      if (c < 0x80) out.push(c);
      else if (c < 0x800) out.push(0xc0 | (c >> 6), 0x80 | (c & 63));
      else out.push(0xe0 | (c >> 12), 0x80 | ((c >> 6) & 63), 0x80 | (c & 63));
    }
    return out;
  }
  const DAILY_SEED_VERSION = 1;
  function dailySeed(isoDate) {
    const digest = sha256Bytes(utf8Bytes("kemistri-everyday|" + isoDate + "|" + DAILY_SEED_VERSION));
    let u = 0n;
    for (let i = 0; i < 8; i++) u = (u << 8n) | BigInt(digest[i]);
    return signed(u); // BigDecimal of the first eight bytes, big-endian
  }

  // ---- Daily plan ----------------------------------------------------------------------------
  const PLAN_SALT = 0x5EEDC0FFEE1234n;
  const LAUNCH_DATE = "2026-11-23";

  const THEMES = {
    AIR_AND_WATER: {
      boost: { H: 2, O: 2, N: 3 },
      featuredPool: ["hydrogen_peroxide", "ozone", "ammonia", "nitrous_oxide", "nitrogen_dioxide", "nitric_oxide"],
      reactionIds: ["water_synthesis", "haber", "carbonic"],
    },
    SALT: {
      boost: { Na: 3, K: 3, Cl: 3, F: 2, Li: 1 },
      featuredPool: ["sodium_chloride", "potassium_chloride", "lithium_fluoride", "sodium_fluoride", "magnesium_chloride", "calcium_chloride", "calcium_fluoride"],
      reactionIds: ["neutralise_sodium", "neutralise_potassium", "ammonium_chloride"],
    },
    ACID: {
      boost: { S: 3, N: 2, Cl: 3, F: 1, O: 1 },
      featuredPool: ["nitric_acid", "sulfuric_acid", "carbonic_acid", "hypochlorous_acid", "hydrogen_fluoride", "hydrogen_sulfide"],
      reactionIds: ["sulfuric_acid", "carbonic", "ammonium_chloride"],
    },
    BASE: {
      boost: { Na: 2, K: 2, Ca: 3, Mg: 3, Li: 2, O: 1 },
      featuredPool: ["sodium_hydroxide", "potassium_hydroxide", "lithium_hydroxide", "calcium_hydroxide", "magnesium_hydroxide"],
      reactionIds: ["slaked_lime", "magnesia", "lithium_hydroxide", "limewater"],
    },
    ORGANIC: {
      boost: { C: 4, H: 2, O: 1, N: 1 },
      featuredPool: ["methanol", "ethanol", "ethene", "propane", "acetic_acid", "formic_acid", "methanal"],
      reactionIds: ["methane_combustion", "ethene_hydration", "carbonic"],
    },
    MIXED: {
      boost: {},
      featuredPool: ["calcium_carbonate", "sodium_hydrogen_carbonate", "sulfur_dioxide", "carbon_monoxide", "urea"],
      reactionIds: ["water_synthesis", "neutralise_sodium", "slaked_lime", "methane_combustion", "limestone", "baking_soda"],
    },
    RARE_SUNDAY: {
      boost: { Na: 2, Cl: 2, K: 2, S: 2, Ca: 2, Mg: 2, Li: 2, F: 2, N: 1 },
      featuredPool: ["lithium_oxide", "magnesium_sulfate", "potassium_nitrate", "sodium_carbonate", "calcium_sulfate", "lithium_chloride"],
      reactionIds: ["limestone", "baking_soda", "limewater", "neutralise_potassium"],
    },
  };

  const REACTIONS = {
    water_synthesis: { firstId: "hydrogen", secondId: "oxygen", equation: "2H₂ + O₂ → 2H₂O" },
    haber: { firstId: "nitrogen", secondId: "hydrogen", equation: "N₂ + 3H₂ ⇌ 2NH₃" },
    carbonic: { firstId: "carbon_dioxide", secondId: "water", equation: "CO₂ + H₂O ⇌ H₂CO₃" },
    neutralise_sodium: { firstId: "hydrogen_chloride", secondId: "sodium_hydroxide", equation: "HCl + NaOH → NaCl + H₂O" },
    neutralise_potassium: { firstId: "hydrogen_chloride", secondId: "potassium_hydroxide", equation: "HCl + KOH → KCl + H₂O" },
    ammonium_chloride: { firstId: "ammonia", secondId: "hydrogen_chloride", equation: "NH₃ + HCl → NH₄Cl" },
    sulfuric_acid: { firstId: "sulfur_trioxide", secondId: "water", equation: "SO₃ + H₂O → H₂SO₄" },
    slaked_lime: { firstId: "calcium_oxide", secondId: "water", equation: "CaO + H₂O → Ca(OH)₂" },
    magnesia: { firstId: "magnesium_oxide", secondId: "water", equation: "MgO + H₂O → Mg(OH)₂" },
    lithium_hydroxide: { firstId: "lithium_oxide", secondId: "water", equation: "Li₂O + H₂O → 2LiOH" },
    limewater: { firstId: "calcium_hydroxide", secondId: "carbon_dioxide", equation: "Ca(OH)₂ + CO₂ → CaCO₃ + H₂O" },
    limestone: { firstId: "calcium_oxide", secondId: "carbon_dioxide", equation: "CaO + CO₂ → CaCO₃" },
    methane_combustion: { firstId: "methane", secondId: "oxygen", equation: "CH₄ + 2O₂ → CO₂ + 2H₂O" },
    ethene_hydration: { firstId: "ethene", secondId: "water", equation: "C₂H₄ + H₂O → C₂H₅OH" },
    baking_soda: { firstId: "sodium_hydroxide", secondId: "carbon_dioxide", equation: "NaOH + CO₂ → NaHCO₃" },
  };

  const BY_DAY = {
    1: ["AIR_AND_WATER", { MYSTERY: 2, CHAIN: 1 }], // Monday
    2: ["SALT", { GOLDEN: 2 }],                     // Tuesday
    3: ["ACID", { CATALYST: 2 }],                   // Wednesday
    4: ["BASE", { LOCKED: 1, CATALYST: 1 }],        // Thursday
    5: ["ORGANIC", { GOLDEN: 1, MYSTERY: 1 }],      // Friday
    6: ["MIXED", { MYSTERY: 2, GOLDEN: 1, CHAIN: 1 }], // Saturday
    7: ["RARE_SUNDAY", { LOCKED: 1, GOLDEN: 1, NOBLE: 2 }], // Sunday
  };

  const LOCK_KEYS = [
    "water", "carbon_dioxide", "methane", "ammonia", "hydrogen_chloride", "sodium_chloride",
    "hydrogen", "oxygen", "carbon_monoxide", "magnesium_oxide", "calcium_oxide", "nitrogen",
  ];

  // Catalogue is injected as CATALOG (from catalog.js) or used directly in Node.
  function catalogueSource() {
    if (typeof CATALOG !== "undefined") return CATALOG;
    if (typeof module !== "undefined" && module.exports && module.exports.CATALOG) return module.exports.CATALOG;
    throw new Error("Substance catalogue not loaded");
  }

  function buildCatalog() {
    const all = catalogueSource();
    const byId = new Map();
    const byComposition = new Map();
    for (const entry of all) {
      const substance = substanceFrom(entry);
      byId.set(substance.id, substance);
      const list = byComposition.get(substance.key) || [];
      list.push(substance);
      byComposition.set(substance.key, list);
    }
    return { all: all.map(substanceFrom), byId, byComposition };
  }

  function substanceFrom(entry) {
    const atoms = entry.atoms;
    const key = Object.keys(atoms).sort().map((s) => s + ":" + atoms[s]).join("|");
    return {
      id: entry.id,
      name: entry.name,
      formula: entry.formula,
      atoms,
      atomCount: Object.values(atoms).reduce((a, b) => a + b, 0),
      elementCount: Object.keys(atoms).length,
      playable: entry.playable,
      ambiguous: !!entry.ambiguous,
      key,
      get isPlayable() { return this.playable && this.atomCount >= 2 && this.atomCount <= MAX_SELECTION_ATOMS; },
    };
  }

  const CAT = { value: null };
  function catalog() {
    if (!CAT.value) CAT.value = buildCatalog();
    return CAT.value;
  }

  function dayTheme(name) {
    const theme = THEMES[name];
    const weights = ATOM_WEIGHTS.concat(Object.entries(theme.boost));
    // Merge keeping the standard order, adding boosted extras.
    const merged = [];
    const seen = new Set();
    for (const [sym, weight] of ATOM_WEIGHTS) { merged.push([sym, weight + (theme.boost[sym] || 0)]); seen.add(sym); }
    for (const [sym, extra] of Object.entries(theme.boost)) if (!seen.has(sym)) merged.push([sym, extra]);
    const caps = Object.assign({}, ATOM_CAPS);
    for (const sym of Object.keys(theme.boost)) if (theme.boost[sym] > 0) caps[sym] = Math.max(caps[sym] || 0, 4);
    return { weights: merged, caps };
  }

  function planForDate(isoDate) {
    if (isoDate < LAUNCH_DATE) return null;
    const date = new Date(isoDate + "T00:00:00Z");
    const day = ((date.getUTCDay() + 6) % 7) + 1; // Kotlin DayOfWeek: Monday=1..Sunday=7
    const seed = dailySeed(isoDate);
    const random = new DeterministicRandom(seed ^ PLAN_SALT);
    const [themeName, specials] = BY_DAY[day];
    const theme = dayTheme(themeName);
    const featuredPool = THEMES[themeName].featuredPool;
    const reactionIds = THEMES[themeName].reactionIds;
    const featuredId = featuredPool[random.nextInt(featuredPool.length)];
    const reactionId = reactionIds[random.nextInt(reactionIds.length)];
    const reaction = REACTIONS[reactionId];
    const first = catalog().byId.get(reaction.firstId);
    const second = catalog().byId.get(reaction.secondId);
    return {
      themeName,
      weights: theme.weights,
      caps: theme.caps,
      specials,
      featured: catalog().byId.get(featuredId),
      reaction: {
        id: reactionId,
        equation: reaction.equation,
        firstId: reaction.firstId,
        secondId: reaction.secondId,
        keys: new Set([first.key, second.key]),
      },
      missionTarget: day === 7 ? MISSION_TARGET + 2 : MISSION_TARGET,
      targets: dedupeByKey([catalog().byId.get(featuredId), first, second]),
    };
  }

  function dedupeByKey(list) {
    const seen = new Set();
    const out = [];
    for (const item of list) {
      if (!item || seen.has(item.key)) continue;
      seen.add(item.key);
      out.push(item);
    }
    return out;
  }

  function cellFromIndex(index) {
    return { index, row: Math.floor(index / BOARD_SIZE), column: index % BOARD_SIZE };
  }
  function adjacent(a, b) {
    return a.index !== b.index && Math.abs(a.row - b.row) <= 1 && Math.abs(a.column - b.column) <= 1;
  }
  const blocksPaths = (tile) => tile.special === "LOCKED" || tile.special === "CATALYST" || tile.special === "NOBLE";

  // ---- Path finding --------------------------------------------------------------------------
  function findPath(board, target) {
    if (target.atomCount > board.length) return null;
    for (let start = 0; start < board.length; start++) {
      const counts = Object.assign({}, target.atoms);
      if (blocksPaths(board[start])) continue;
      const symbol = board[start].symbol;
      if ((counts[symbol] || 0) === 0) continue;
      counts[symbol] -= 1;
      const path = [cellFromIndex(start)];
      if (searchPath(board, path, counts, target.atomCount)) return path;
    }
    return null;
  }
  function searchPath(board, path, remaining, length) {
    if (path.length === length) return Object.values(remaining).every((n) => n === 0);
    const last = path[path.length - 1];
    for (let row = last.row - 1; row <= last.row + 1; row++) {
      for (let column = last.column - 1; column <= last.column + 1; column++) {
        if (row < 0 || row >= BOARD_SIZE || column < 0 || column >= BOARD_SIZE) continue;
        const cell = { index: row * BOARD_SIZE + column, row, column };
        if (path.some((p) => p.index === cell.index) || blocksPaths(board[cell.index])) continue;
        const symbol = board[cell.index].symbol;
        if ((remaining[symbol] || 0) <= 0) continue;
        path.push(cell);
        remaining[symbol] -= 1;
        if (searchPath(board, path, remaining, length)) return true;
        remaining[symbol] += 1;
        path.pop();
      }
    }
    return false;
  }
  function firstKnownPath(board, excludedKeys) {
    const excluded = excludedKeys || new Set();
    const targets = catalog().all
      .filter((t) => !excluded.has(t.id) && t.isPlayable)
      .sort((a, b) => a.atomCount - b.atomCount);
    for (const target of targets) {
      const path = findPath(board, target);
      if (path) return path;
    }
    return null;
  }

  // ---- Board generation ----------------------------------------------------------------------
  function AtomTile(id, symbol, special, unlockBy) {
    return { id, symbol, special: special || null, unlockBy: unlockBy || null, revealed: false };
  }

  class BoardGenerator {
    constructor(random, weights, caps) {
      this.random = random;
      this.weights = weights || ATOM_WEIGHTS;
      this.caps = caps || ATOM_CAPS;
      this.nextId = 1;
    }
    choose(counts) {
      const eligible = this.weights.filter(([sym]) => (counts[sym] || 0) < this.caps[sym]);
      const total = eligible.reduce((sum, [, w]) => sum + w, 0);
      let roll = this.random.nextInt(total);
      let symbol = eligible[0][0];
      for (const [sym, weight] of eligible) {
        roll -= weight;
        if (roll < 0) { symbol = sym; break; }
      }
      counts[symbol] = (counts[symbol] || 0) + 1;
      return symbol;
    }
    fill(amount, counts) {
      const list = [];
      for (let i = 0; i < amount; i++) list.push(AtomTile(this.nextId++, this.choose(counts)));
      return list;
    }
    create() {
      for (let attempt = 0; attempt < 100; attempt++) {
        const board = this.fill(BOARD_CELLS, {});
        if (firstKnownPath(board)) return board;
      }
      return this.constructWith(["H", "H"]);
    }
    constructWith(symbols) {
      const counts = {};
      for (const s of symbols) counts[s] = (counts[s] || 0) + 1;
      const rest = this.fill(BOARD_CELLS - symbols.length, counts);
      return symbols.map((s) => AtomTile(this.nextId++, s)).concat(rest);
    }
    refill(board) {
      const counts = {};
      for (const tile of board) if (tile) counts[tile.symbol] = (counts[tile.symbol] || 0) + 1;
      return board.map((tile) => tile || AtomTile(this.nextId++, this.choose(counts)));
    }
    shuffled(board) {
      for (let attempt = 0; attempt < 80; attempt++) {
        const copy = shuffled(board, this.random);
        if (firstKnownPath(copy)) return copy;
      }
      return this.create();
    }
    createThemed(plan, placement) {
      const board = this.create();
      let reserved = new Set();
      for (let pass = 0; pass < plan.targets.length; pass++) {
        for (const target of plan.targets) {
          if (findPath(board, target)) continue;
          const path = this.randomPath(target.atomCount, reserved, placement);
          if (!path) continue;
          const symbols = [];
          for (const [sym, count] of Object.entries(target.atoms)) for (let i = 0; i < count; i++) symbols.push(sym);
          const mixed = shuffled(symbols, placement);
          path.forEach((index, offset) => { board[index] = Object.assign({}, board[index], { symbol: mixed[offset] }); });
          for (const index of path) reserved.add(index);
        }
      }
      this.placeSpecials(board, plan, placement, reserved);
      return board;
    }
    placeSpecials(board, plan, placement, reserved) {
      const free = [];
      for (let i = 0; i < BOARD_CELLS; i++) if (!reserved.has(i)) free.push(i);
      const freeShuffled = shuffled(free, placement);
      const reservedList = shuffled(Array.from(reserved), placement);
      const order = freeShuffled.concat(reservedList);
      const entries = ["MYSTERY", "GOLDEN", "CATALYST", "LOCKED", "CHAIN", "NOBLE"];
      const specials = [];
      for (const special of entries) for (let i = 0; i < (plan.specials[special] || 0); i++) specials.push(special);
      for (const special of specials) {
        if (special === "LOCKED") { this.placeLock(board, plan, placement, order); }
        else if (special === "CATALYST") { this.placeBlocker(board, plan, order, CATALYST_SYMBOL, special); }
        else if (special === "NOBLE") { this.placeBlocker(board, plan, order, placement.nextInt(2) === 0 ? "Ne" : "Ar", special); }
        else {
          if (!order.length) return;
          const index = order.shift();
          board[index] = Object.assign({}, board[index], { special });
        }
      }
    }
    placeBlocker(board, plan, order, symbol, special) {
      for (const index of order.slice()) {
        const original = board[index];
        board[index] = Object.assign({}, original, { symbol, special });
        const locksOpenable = board.filter((t) => t.special === "LOCKED").every((lock) => {
          const needed = lock.unlockBy ? catalog().byId.get(lock.unlockBy) : null;
          return needed ? findPath(board, needed) !== null : false;
        });
        if (locksOpenable && plan.targets.every((t) => findPath(board, t)) && firstKnownPath(board)) {
          order.splice(order.indexOf(index), 1);
          return;
        }
        board[index] = original;
      }
    }
    placeLock(board, plan, placement, order) {
      const candidates = shuffled(LOCK_KEYS, placement);
      for (const index of order.slice()) {
        const original = board[index];
        board[index] = Object.assign({}, original, { special: "LOCKED" });
        const targetsStillFindable = plan.targets.every((t) => findPath(board, t));
        let unlock = null;
        for (const id of candidates) {
          const needed = catalog().byId.get(id);
          if (needed && findPath(board, needed)) { unlock = id; break; }
        }
        if (targetsStillFindable && unlock) {
          board[index] = Object.assign({}, board[index], { unlockBy: unlock });
          order.splice(order.indexOf(index), 1);
          return;
        }
        board[index] = original;
      }
    }
    randomPath(length, reserved, placement) {
      let budget = 4000;
      const extend = (path) => {
        if (path.length === length) return true;
        if (--budget <= 0) return false;
        const last = path[path.length - 1];
        const next = shuffled(
          Array.from({ length: BOARD_CELLS }, (_, i) => cellFromIndex(i))
            .filter((cell) => adjacent(cell, last) && !path.some((p) => p.index === cell.index) && !reserved.has(cell.index)),
          placement,
        );
        for (const cell of next) {
          path.push(cell);
          if (extend(path)) return true;
          path.pop();
        }
        return false;
      };
      const starts = shuffled(
        Array.from({ length: BOARD_CELLS }, (_, i) => i).filter((i) => !reserved.has(i)),
        placement,
      );
      for (const start of starts) {
        const path = [cellFromIndex(start)];
        if (extend(path)) return path.map((c) => c.index);
        if (budget <= 0) return null;
      }
      return null;
    }
  }

  // ---- Scoring & game ------------------------------------------------------------------------
  function scoreFor(substance, first, previousStreak) {
    const rarity = Math.min(40, Object.keys(substance.atoms).reduce((sum, sym) => sum + (ATOM_RARITY[sym] || 0), 0));
    const base = 5 + 5 * substance.atomCount + 5 * substance.elementCount + rarity;
    const streak = first ? Math.min(15, 5 * previousStreak) : 0;
    const discovery = first ? base + streak : Math.max(2, Math.round(base * 0.25));
    return { base, streak, awarded: discovery, discovery };
  }

  class Game {
    constructor(isoDate) {
      this.date = isoDate;
      this.plan = planForDate(isoDate);
      const seed = dailySeed(isoDate);
      this.seed = seed;
      const weights = this.plan ? this.plan.weights : ATOM_WEIGHTS;
      const caps = this.plan ? this.plan.caps : ATOM_CAPS;
      this.generator = new BoardGenerator(new DeterministicRandom(seed), weights, caps);
      const placement = new DeterministicRandom(seed ^ (PLAN_SALT * 31n));
      this.board = this.plan ? this.generator.createThemed(this.plan, placement) : this.generator.create();
      this.moves = STARTING_MOVES;
      this.score = 0;
      this.unique = new Set();
      this.history = [];
      this.consecutive = 0;
      this.featuredFound = false;
      this.reactionComplete = false;
      this.foundKeys = new Set();
      this.selection = [];
      this.shufflesUsed = 0;
      this.hintsUsed = 0;
      this.finished = false;
      this.startedAt = Date.now();
      this.elapsedMillis = 0;
      this.message = null;
    }
    get missionTarget() { return this.plan ? this.plan.missionTarget : MISSION_TARGET; }
    get selectedAtoms() { return this.selection.filter((c) => this.board[c.index].special !== "CATALYST"); }
    get missionAchieved() { return this.unique.size >= this.missionTarget; }
    get shufflesLeft() { return Math.max(0, MAX_SHUFFLES - this.shufflesUsed); }
    get hintsLeft() { return Math.max(0, MAX_HINTS - this.hintsUsed); }
    isSelected(cell) { return this.selection.some((c) => c.index === cell.index); }

    click(index) {
      if (this.finished) return;
      const cell = cellFromIndex(index);
      const tile = this.board[index];
      if (tile.special === "MYSTERY" && !tile.revealed) {
        tile.revealed = true; // web reveals instantly; see the note in the UI
        this.message = null;
        return;
      }
      if (tile.special === "NOBLE") { this.message = "noble:" + tile.symbol; return; }
      if (tile.special === "LOCKED" && !this.isSelected(cell)) {
        const needed = tile.unlockBy ? catalog().byId.get(tile.unlockBy) : null;
        this.message = "Locked until you discover " + (needed ? needed.formula : "?");
        return;
      }
      if (this.selection.length === 0) { this.selection = [cell]; this.message = null; return; }
      if (this.isSelected(cell)) {
        const at = this.selection.findIndex((c) => c.index === index);
        this.selection = this.selection.slice(0, at);
        this.message = null;
        return;
      }
      if (!adjacent(cell, this.selection[this.selection.length - 1])) { this.message = "Choose a neighbouring tile"; return; }
      if (tile.special !== "CATALYST" && this.selectedAtoms.length >= MAX_SELECTION_ATOMS) {
        this.message = "A discovery can use up to " + MAX_SELECTION_ATOMS + " atoms";
        return;
      }
      this.selection.push(cell);
      this.message = null;
    }

    clear() { this.selection = []; this.message = null; }

    submit() {
      if (this.finished) return { kind: "finished" };
      if (this.moves <= 0) { this.finished = true; return { kind: "finished" }; }
      if (this.selectedAtoms.length < 2) { this.message = "Connect at least two atoms"; return { kind: "tooShort" }; }
      const symbols = this.selectedAtoms.map((c) => this.board[c.index].symbol);
      const composition = compositionFrom(symbols);
      const matches = catalog().byComposition.get(composition.key) || [];
      if (!matches.length) {
        this.selection = [];
        this.consecutive = 0;
        this.message = composition.formula + " is not yet recognised — nothing was used up";
        return { kind: "pending", formula: composition.formula, key: composition.key };
      }
      return this.accept(matches[0]);
    }

    accept(substance) {
      const first = !this.unique.has(substance.id);
      const selectedTiles = this.selection.map((c) => this.board[c.index]);
      const key = substance.key;
      const golden = first && selectedTiles.some((t) => t.special === "GOLDEN");
      const featured = first && this.plan && this.plan.featured.key === key && !this.featuredFound ? FEATURED_BONUS : 0;
      const reaction = this.plan && this.plan.reaction &&
        first && this.plan.reaction.keys.has(key) && !this.reactionComplete &&
        [...this.plan.reaction.keys].every((k) => k === key || this.foundKeys.has(k));
      const breakdown = scoreFor(substance, first, this.consecutive);
      let awarded = golden ? breakdown.awarded * 2 : breakdown.awarded;
      awarded += featured;
      if (reaction) awarded += REACTION_BONUS;

      const removed = this.selectedAtoms.map((c) => c.index);
      const drifting = [];
      for (let i = 0; i < BOARD_CELLS; i++) {
        const t = this.board[i];
        if (t.special === "NOBLE" && selectedTiles.some((s) => adjacent(cellFromIndex(i), s))) drifting.push(i);
      }
      this.board = applyGravity(this.board, removed.concat(drifting), this.generator);

      let chainPairs = 0;
      if (selectedTiles.some((t) => t.special === "CHAIN")) {
        for (let wave = 0; wave < 3; wave++) {
          const pairs = hydrogenPairs(this.board, CHAIN_MAX_PAIRS - chainPairs);
          if (!pairs.length) break;
          this.board = applyGravity(this.board, pairs.flatMap((p) => [p[0], p[1]]), this.generator);
          chainPairs += pairs.length;
        }
        if (chainPairs) awarded += chainPairs * CHAIN_PAIR_BONUS;
      }

      // A reaction that makes a solid: it settles through the most-used column.
      if (reaction && ["limewater", "limestone", "ammonium_chloride"].includes(this.plan.reaction.id)) {
        const perColumn = {};
        for (const cell of this.selectedAtoms) perColumn[cell.column] = (perColumn[cell.column] || 0) + 1;
        let column = null, best = -1;
        for (const [col, n] of Object.entries(perColumn)) if (n > best) { best = n; column = Number(col); }
        const settling = [];
        for (let row = 0; row < BOARD_SIZE; row++) {
          const index = row * BOARD_SIZE + column;
          if (this.board[index].special === null) settling.push(index);
        }
        this.board = applyGravity(this.board, settling, this.generator);
      }

      // Open locks whose substance was just discovered.
      let unlocked = 0;
      this.board = this.board.map((tile) => {
        if (tile.special === "LOCKED" && tile.unlockBy) {
          const needed = catalog().byId.get(tile.unlockBy);
          if (needed && needed.key === key) { unlocked++; return Object.assign({}, tile, { special: null, unlockBy: null }); }
        }
        return tile;
      });
      if (!firstKnownPath(this.board)) this.board = this.generator.shuffled(this.board);

      if (first) this.unique.add(substance.id);
      this.foundKeys.add(key);
      if (this.plan && this.plan.featured.key === key) this.featuredFound = true;
      if (reaction) this.reactionComplete = true;

      this.selection = [];
      this.moves -= 1;
      this.score += awarded;
      this.history.push(substance.id);
      this.consecutive = first ? this.consecutive + 1 : 0;
      if (this.moves <= 0) this.finished = true;
      this.message = first ? "New discovery!" : "Repeat discovery · 25% score";
      return {
        kind: "accepted", substance, first, awarded, golden: !!golden, featured, reaction: !!reaction,
        chainPairs, unlocked, equation: reaction ? this.plan.reaction.equation : null,
      };
    }

    hint() {
      if (this.hintsLeft === 0) { this.message = "No hints left on this board"; return []; }
      const path = firstKnownPath(this.board, this.unique) || firstKnownPath(this.board);
      if (!path) { this.message = "No molecules here — try Shuffle"; return []; }
      this.hintsUsed += 1;
      for (const cell of path) this.board[cell.index].revealed = true;
      this.message = "A possible discovery is glowing";
      return path.map((c) => c.index);
    }

    shuffle() {
      const stuck = !firstKnownPath(this.board);
      if (stuck) { this.board = this.generator.shuffled(this.board); this.selection = []; return; }
      if (this.shufflesLeft > 0) {
        this.board = this.generator.shuffled(this.board);
        this.shufflesUsed += 1;
        this.selection = [];
        return;
      }
      if (this.moves > 1) {
        this.board = this.generator.shuffled(this.board);
        this.moves -= 1;
        this.selection = [];
        this.message = "Board shuffled for 1 move";
      } else {
        this.message = "Not enough moves left to shuffle";
      }
    }

    finish() { this.finished = true; }
    seconds() { return Math.max(1, Math.round((Date.now() - this.startedAt) / 1000)); }
    outcome(targetScore, targetCount, targetSeconds) {
      if (this.score !== targetScore) return this.score > targetScore ? "BEATEN" : "NOT_YET";
      if (this.history.length !== targetCount) return this.history.length > targetCount ? "BEATEN" : "NOT_YET";
      if (targetSeconds > 0 && this.seconds() < targetSeconds) return "BEATEN";
      return "TIED";
    }
  }

  function hydrogenPairs(board, limit) {
    const used = new Set();
    const pairs = [];
    const cells = [];
    for (let i = 0; i < BOARD_CELLS; i++) {
      if (board[i].symbol === "H" && board[i].special === null) cells.push(cellFromIndex(i));
    }
    for (const a of cells) {
      if (pairs.length >= limit) break;
      if (used.has(a.index)) continue;
      const b = cells.find((c) => !used.has(c.index) && c.index !== a.index && adjacent(c, a));
      if (!b) continue;
      used.add(a.index); used.add(b.index); pairs.push([a, b]);
    }
    return pairs;
  }

  function compositionFrom(symbols) {
    const atoms = {};
    for (const s of symbols) atoms[s] = (atoms[s] || 0) + 1;
    const key = Object.keys(atoms).sort().map((s) => s + ":" + atoms[s]).join("|");
    const order = "C" in atoms
      ? ["C", "H"].concat(Object.keys(atoms).filter((s) => s !== "C" && s !== "H").sort())
      : Object.keys(atoms).sort();
    const formula = order.filter((s) => s in atoms).map((s) => s + (atoms[s] > 1 ? atoms[s] : "")).join("");
    return { atoms, key, formula, atomCount: symbols.length, elementCount: Object.keys(atoms).length };
  }

  function applyGravity(board, removedIndexes, generator) {
    const removed = new Set(removedIndexes);
    const result = new Array(BOARD_CELLS).fill(null);
    for (let column = 0; column < BOARD_SIZE; column++) {
      const survivors = [];
      for (let row = BOARD_SIZE - 1; row >= 0; row--) {
        const index = row * BOARD_SIZE + column;
        if (!removed.has(index)) survivors.push(board[index]);
      }
      survivors.forEach((tile, offset) => {
        const row = BOARD_SIZE - 1 - offset;
        result[row * BOARD_SIZE + column] = tile;
      });
    }
    return generator.refill(result);
  }

  const api = {
    BOARD_CELLS, MISSION_TARGET, PLAYABLE_ELEMENTS, REACTIONS,
    DeterministicRandom, dailySeed, planForDate, catalog, Game,
    firstKnownPath, findPath, shuffled, compositionFrom,
  };
  root.KemEngine = api;
  if (typeof module !== "undefined" && module.exports) module.exports = api;
})(typeof globalThis !== "undefined" ? globalThis : this);
