/*
 * Verifies the browser engine reproduces the exact Daily Molecule Boards produced by the Kotlin
 * engine. Run with:
 *
 *   node web/edbetter.uk/everyday/challenge/engine.test.mjs
 *
 * Regenerate the fixtures with the temporary WebFixtureDumpTest in app/src/test when the rules
 * or catalogue change.
 */
import fs from "node:fs";
import vm from "node:vm";
import { createRequire } from "node:module";

const require = createRequire(import.meta.url);
const here = new URL("./", import.meta.url);

globalThis.CATALOG = vm.runInNewContext(fs.readFileSync(new URL("catalog.js", here), "utf8") + ";CATALOG;");
const engine = require("./engine.js");

const fixtures = JSON.parse(fs.readFileSync(new URL("engine.fixtures.json", here), "utf8"));

let failures = 0;
for (const expected of fixtures) {
  const plan = engine.planForDate(expected.date);
  const themeName = plan ? plan.themeName : null;
  const featured = plan ? plan.featured.id : null;
  const reaction = plan ? plan.reaction.id : null;

  const game = new engine.Game(expected.date);
  const tiles = game.board.map((t) => ({ symbol: t.symbol, special: t.special, unlockBy: t.unlockBy }));

  const checks = [
    ["theme", themeName, expected.theme],
    ["missionTarget", game.missionTarget, expected.missionTarget],
    ["featured", featured, expected.featured],
    ["reaction", reaction, expected.reaction],
    ["tiles", JSON.stringify(tiles), JSON.stringify(expected.tiles)],
  ];
  for (const [label, actual, wanted] of checks) {
    if (actual !== wanted) {
      failures++;
      console.error(`✗ ${expected.date} ${label}\n   expected ${wanted}\n   actual   ${actual}`);
    }
  }
  if (!checks.some(([label, a, b]) => a !== b)) console.log(`✓ ${expected.date} ${themeName || "classic"} · ${game.board.map((t) => t.symbol).join(" ")}`);
}

// Play a board automatically: use the hint to find a valid path, tap it, submit. Catches crashes
// and checks a full session stays within the move budget.
for (const iso of ["2026-11-20", "2026-11-26", "2026-11-29", "2026-12-01"]) {
  const game = new engine.Game(iso);
  let guard = 200;
  while (!game.finished && guard-- > 0) {
    const path = engine.firstKnownPath(game.board, game.unique) || engine.firstKnownPath(game.board);
    if (!path) { game.shuffle(); continue; }
    game.clear();
    for (const cell of path) game.click(cell.index);
    const result = game.submit();
    if (result.kind === "accepted" && game.board.length !== 25) {
      failures++;
      console.error(`✗ ${iso} board size ${game.board.length} after gravity`);
    }
  }
  if (game.board.length !== 25) { failures++; console.error(`✗ ${iso} final board size ${game.board.length}`); }
  if (game.score <= 0) { failures++; console.error(`✗ ${iso} produced no score`); }
  console.log(`✓ ${iso} played: ${game.score} pts, ${game.unique.size} unique, ${20 - game.moves} moves`);
}

if (failures) {
  console.error(`\n${failures} mismatch(es).`);
  process.exit(1);
}
console.log(`\nAll ${fixtures.length} boards match the Kotlin engine and gameplay runs cleanly.`);
