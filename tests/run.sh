#!/bin/bash
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
javac -encoding UTF-8 -d "$out" app/src/main/java/studio/mikan/pocketcat/{Life,Leap,Edge,Play,Motion,Flick}.java tests/*.java
for name in Test PhysicsTest; do java -ea -cp "$out" studio.mikan.pocketcat.$name; done
