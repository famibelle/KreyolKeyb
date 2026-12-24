#!/bin/bash
# bash magazine/dessiner.sh <dossier de sortie> [LIEU:RARETE,…] [mot:JEU,…]
# Dessine des paysages et des cartes avec le code de l'application. Il faut ANDROID_HOME et un JDK 17 ou plus.
export LC_ALL=C.UTF-8      # sans quoi « rèstoran » perd son accent en passant à Java
set -e; cd "$(dirname "$0")/.."; mkdir -p "$1"; D=$(realpath "$1"); T=android_keyboard/app/src/test/java/com/example/kreyolkeyboard/carnet/DecorsEtCartesTest.kt
trap 'rm -f "$PWD/$T"' EXIT; cp magazine/DecorsEtCartesTest.kt "$T"; J=$(mktemp)
# gradlew est abîmé dans ce dépôt (voir CLAUDE.md) : on appelle le wrapper directement.
(cd android_keyboard && MAGAZINE_DOSSIER=$D MAGAZINE_LIEUX=$2 MAGAZINE_MOTS=$3 java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain \
  ${GRADLE_INIT:+-I "$GRADLE_INIT"} :app:testDebugUnitTest --rerun --tests '*DecorsEtCartesTest*' -i --console=plain > "$J" 2>&1) || { grep -E "429|What went|Could not|^e: |Exception" "$J" | head -20; echo "journal : $J"; exit 1; }
grep -E "^ *CARTE" "$J" || true; ls "$D"
