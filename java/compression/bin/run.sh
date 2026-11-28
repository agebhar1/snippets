#!/usr/bin/env bash

tempDir=$(mktemp --directory)
pushd "${tempDir}" || exit

trap 'popd; rm -fr "${tempDir}"' EXIT

{ seq --equal-width 0 2047 | xargs -I {} dd if=/dev/zero of='{}.txt' bs=1024 count=1; } > /dev/null 2>&1

cat <<'EOF' > run-zip.sh
#!/usr/bin/env bash
{ seq --equal-width 0 2047 | xargs -I {} zip compressed.zip '{}.txt'; } > /dev/null
EOF
chmod +x run-zip.sh

/usr/bin/time -v ./run-zip.sh

echo

cat <<'EOF' > run-tar-gz.sh
#!/usr/bin/env bash

for i in $(seq --equal-width  0 2047); do
  test -f compressed.tar.gz && gunzip compressed.tar.gz || true
  tar uf compressed.tar "${i}.txt"
  gzip compressed.tar
done
EOF
chmod +x run-tar-gz.sh

/usr/bin/time -v ./run-tar-gz.sh

echo

cat <<'EOF' > run-gz-tar.sh
#!/usr/bin/env bash

for i in $(seq --equal-width  0 2047); do
  gzip --keep "${i}.txt"
  tar --record-size=512 --append --file compressed.gz.tar "${i}.txt.gz"
done
EOF
chmod +x ./run-gz-tar.sh

/usr/bin/time -v ./run-gz-tar.sh

echo

ls -lsh compressed*
