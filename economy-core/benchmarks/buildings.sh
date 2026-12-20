#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
base=0d8c20a64639d68012e62790b76dbf31425bb7bf
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
git -C ../.. archive "$base" economy-core/src/main/java | tar -xf - -C "$tmp"
main=de.bwoester.coldfrontier.economycore.simulation.BuildingBenchmark
echo "Premain-Class: $main" > "$tmp/manifest"
echo 'revision,case,units,off,deadlines,seconds,start_bytes,end_bytes,output_bytes,audit_bytes,events,selections,assessments,claims,advance_ns,advance_alloc,select_ns,select_alloc,trial_ns,trial_alloc'
for revision in Before Grouped; do
    src=../src/main/java
    if [[ $revision == Before ]]; then src=$tmp/economy-core/src/main/java; fi
    out=$tmp/$revision
    mkdir "$out"
    find "$src" -name '*.java' > "$tmp/sources"
    javac -d "$out" @"$tmp/sources" BuildingBenchmark.java "$revision.java"
    jar cfm "$tmp/agent.jar" "$tmp/manifest" -C "$out" .
    java -Xms768m -Xmx768m -Xbatch -XX:CompileThresholdScaling=0.1 -javaagent:"$tmp/agent.jar" \
        --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED \
        --add-opens java.base/java.time=ALL-UNNAMED --add-opens java.base/java.math=ALL-UNNAMED \
        -cp "$out" "$main" "$revision" "$out/economy"
done
cmp "$tmp/Before/economy" "$tmp/Grouped/economy"
