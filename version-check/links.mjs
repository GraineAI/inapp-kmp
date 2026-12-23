#!/usr/bin/env node
/*
 * EVERYTHING THE LIBRARY CALLS, LOOKED UP IN WHAT AN APP WOULD RUN WITH.
 *
 * A function that is gone in the version an app chose is no compile error in that app: the app stops when the function is
 * called. This reads every class, function and field the library's own classes name, and looks each one up twice: in the
 * versions the library is built with, and in the app's. What the first have and the second have not is printed, and the exit
 * is 1. (What neither has is an optional library, called only where the app has it.)
 *
 *   node links.mjs --android <android.jar> --built-with <list of jars> --app <list of jars> <library.jar>…
 *
 * The iPhone needs none of this: Kotlin/Native's own linker looks everything up (build.gradle.kts).
 */
import fs from "node:fs";
import zlib from "node:zlib";

const args = process.argv.slice(2);
const option = (name) => {
  const at = args.indexOf(name);
  if (at < 0) { console.error(`links.mjs: ${name} is missing`); process.exit(2); }
  return args.splice(at, 2)[1];
};
const android = option("--android");
const lines = (file) => fs.readFileSync(file, "utf8").split("\n").filter((l) => l.endsWith(".jar"));
const builtWith = lines(option("--built-with"));
const app = lines(option("--app"));
const library = args;

/** The .class files of a jar. */
function* classFiles(jar) {
  const b = fs.readFileSync(jar);
  let end = b.length - 22;
  while (end >= 0 && b.readUInt32LE(end) !== 0x06054b50) end--;
  if (end < 0) throw new Error(`${jar} is not a jar`);
  let at = b.readUInt32LE(end + 16);
  for (let i = b.readUInt16LE(end + 10); i > 0; i--) {
    const method = b.readUInt16LE(at + 10), packed = b.readUInt32LE(at + 20), nameLength = b.readUInt16LE(at + 28);
    const name = b.toString("utf8", at + 46, at + 46 + nameLength), local = b.readUInt32LE(at + 42);
    at += 46 + nameLength + b.readUInt16LE(at + 30) + b.readUInt16LE(at + 32);
    if (!name.endsWith(".class") || name.startsWith("META-INF/") || name.endsWith("module-info.class")) continue;
    const start = local + 30 + b.readUInt16LE(local + 26) + b.readUInt16LE(local + 28);
    const data = b.subarray(start, start + packed);
    yield method === 0 ? data : zlib.inflateRawSync(data);
  }
}

/** A class file: its name, what it extends, its functions and fields, and everything it names. */
function read(b) {
  let at = 10;
  const count = b.readUInt16BE(8), pool = new Array(count);
  for (let i = 1; i < count; i++) {
    const tag = b[at];
    if (tag === 1) { const n = b.readUInt16BE(at + 1); pool[i] = b.toString("utf8", at + 3, at + 3 + n); at += 3 + n; }
    else if (tag === 5 || tag === 6) { at += 9; i++; }
    else if (tag === 15) at += 4;
    else if (tag === 7 || tag === 8 || tag === 16 || tag === 19 || tag === 20) { pool[i] = { tag, a: b.readUInt16BE(at + 1) }; at += 3; }
    else { pool[i] = { tag, a: b.readUInt16BE(at + 1), b: b.readUInt16BE(at + 3) }; at += 5; }
  }
  const className = (i) => (i ? pool[pool[i].a] : null);
  const access = b.readUInt16BE(at), name = className(b.readUInt16BE(at + 2)), parent = className(b.readUInt16BE(at + 4));
  const interfaces = [];
  let n = b.readUInt16BE(at + 6);
  at += 8;
  for (; n > 0; n--, at += 2) interfaces.push(className(b.readUInt16BE(at)));
  const members = () => {
    const found = new Map();
    let left = b.readUInt16BE(at);
    at += 2;
    for (; left > 0; left--) {
      const flags = b.readUInt16BE(at), key = pool[b.readUInt16BE(at + 2)] + " " + pool[b.readUInt16BE(at + 4)];
      let attributes = b.readUInt16BE(at + 6);
      at += 8;
      for (; attributes > 0; attributes--) at += 6 + b.readUInt32BE(at + 2);
      found.set(key, flags);
    }
    return found;
  };
  const fields = members(), methods = members(), names = new Set();
  for (const c of pool) {
    if (!c || typeof c !== "object") continue;
    if (c.tag === 7) names.add("class " + pool[c.a]);
    if (c.tag === 9 || c.tag === 10 || c.tag === 11) {
      const member = pool[c.b];
      names.add((c.tag === 9 ? "field " : "function ") + className(c.a) + " " + pool[member.a] + " " + pool[member.b]);
    }
  }
  return { access, name, parent, interfaces, fields, methods, names };
}

const load = (jars) => {
  const classes = new Map();
  for (const jar of jars) for (const file of classFiles(jar)) { const c = read(file); if (!classes.has(c.name)) classes.set(c.name, c); }
  return classes;
};
const platform = load([android]);
const own = load(library);

/** The world an app runs in: the platform, its libraries, and this library. */
function world(jars) {
  const libraries = load(jars);
  const get = (name) => own.get(name) ?? libraries.get(name) ?? platform.get(name);
  const up = (name, seen = new Set()) => {
    const c = get(name);
    if (!c || seen.has(name)) return [];
    seen.add(name);
    return [c, ...(c.parent ? up(c.parent, seen) : []), ...c.interfaces.flatMap((i) => up(i, seen))];
  };
  const has = (reference) => {
    const [kind, owner, name, type] = reference.split(" ");
    if (owner.startsWith("[")) { const of = owner.replace(/^\[+/, ""); return !of.startsWith("L") || !!get(of.slice(1, -1)); }
    if (!get(owner)) return false;
    if (kind === "class") return true;
    // A handle's own functions take any arguments; a class above the owner that this world lacks says nothing.
    if (owner === "java/lang/invoke/MethodHandle" || owner === "java/lang/invoke/VarHandle") return true;
    const key = name + " " + type, line = up(owner);
    return line.some((c) => (kind === "field" ? c.fields : c.methods).has(key));
  };
  /** What a class of this library would have to have, and has not: a function added to something it implements. */
  const unmet = (c) => {
    if (c.access & 0x0600) return [];
    const line = up(c.name), made = new Set(line.flatMap((x) => [...x.methods].filter(([, flags]) => !(flags & 0x0400)).map(([key]) => key)));
    return line.flatMap((x) => [...x.methods].filter(([key, flags]) => flags & 0x0400 && !made.has(key)).map(([key]) => `unmet ${c.name} ${key} of ${x.name}`));
  };
  return { has, unmet };
}

const before = world(builtWith), after = world(app);
const references = new Map();
for (const c of own.values()) for (const name of c.names) (references.get(name) ?? references.set(name, []).get(name)).push(c.name);
const gone = [], optional = new Set();
for (const [name, from] of references) {
  if (after.has(name)) continue;
  if (before.has(name)) gone.push(`${name}\n    called by ${[...new Set(from)].slice(0, 4).join(", ")}`);
  else optional.add(name.split(" ")[1]);
}
for (const c of own.values()) {
  const known = new Set(before.unmet(c));
  for (const u of after.unmet(c)) if (!known.has(u)) gone.push(u);
}
console.log(`${own.size} classes name ${references.size} classes, functions and fields: ${gone.length} are gone in the app's versions (${optional.size} optional classes the app does not have).`);
for (const g of gone) console.log("  " + g);
process.exit(gone.length ? 1 : 0);
