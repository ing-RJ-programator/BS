# Moje p5.js pokusy

Jednoduchá webová stránka pro zkoušení příkladů z kurzu programování.

## Spuštění

Otevři soubor [index.html](index.html) v prohlížeči. Pokud používáš VS Code,
můžeš použít rozšíření **Live Server** a stránku spustit přes **Open with Live
Server**.

## Úpravy

Upravuj pouze soubor [sketch.js](sketch.js). HTML a CSS připravují stránku a
ploše dávají místo pro výsledek. Kreslení zajišťuje knihovna
[p5.js](https://p5js.org/), která se načítá z CDN.

Výchozí příklad:

```javascript
function setup() {
  const canvas = createCanvas(500, 400);
  canvas.parent("canvas-container");

  background("#f8fafc");
  fill("#2563eb");
  noStroke();
  rect(200, 200, 200, 200);
}
```

Po změně `sketch.js` obnov stránku v prohlížeči.
