#!/usr/bin/env bash
# Usage: tools/art/gen.sh window forest jar ...  — each prompts/<name>.txt is drawn by Codex (built-in image_gen) into out/<name>.png; then run prepare.py.
# style-ref.jpg goes along as the style reference, so every picture is painted the same way.
cd "$(dirname "$0")"; mkdir -p out logs
STYLE="${STYLE-STYLE (most important): exactly the style of the attached reference picture – a hand-painted gouache storybook illustration like a modern European picture book for children: matte opaque colours, visible but restrained brush texture and paper grain, slightly wobbly hand-drawn shapes, simplified forms, warm and cozy. No glossy highlights, no hyper-detailed rendering, no fantasy glow everywhere, no ornamental gold decorations, no 3D or photographic look. Palette: deep forest greens, dark wood browns, warm candle gold, cream. Absolutely no text, letters, numbers, watermark or signature.}"
run() {
  local n=$1 out sid f
  out=$(codex exec --skip-git-repo-check -s read-only -C . -i style-ref.jpg -- "Use the built-in image_gen tool to generate exactly ONE image for the brief below. The attached image is only a style reference: do not copy their layout. Do not run shell commands, do not read files, do not copy anything; just generate the image once and stop.

$(cat "prompts/$n.txt")

$STYLE" 2>&1)
  echo "$out" > "logs/$n.log"
  sid=$(echo "$out" | grep -m1 -o 'session id: [0-9a-f-]*' | cut -d' ' -f3)
  f=$(ls -t ~/.codex/generated_images/"$sid"/*.png 2>/dev/null | head -1)
  if [ -n "$f" ]; then cp "$f" "out/$n.png"; echo "$n ok"; else echo "$n FAILED"; fi
}
for n in "$@"; do run "$n" & done
wait
