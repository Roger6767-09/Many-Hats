#!/usr/bin/env bash
# Fetches the Supabase browser library, draws the icons and stamps the offline cache with this build.
set -euo pipefail
cd "$(dirname "$0")/.."
SB=2.119.2
npm pack "@supabase/supabase-js@$SB" --silent >/dev/null
tar xzf "supabase-supabase-js-$SB.tgz"
cp package/dist/umd/supabase.js web/supabase.js
rm -rf package "supabase-supabase-js-$SB.tgz"
python3 -c "import PIL" 2>/dev/null || python3 -m pip install --quiet pillow 2>/dev/null || python3 -m pip install --quiet --break-system-packages pillow
python3 scripts/make_icons.py web
sed -i "s/many-hats-BUILD/many-hats-${GITHUB_SHA:-dev}/" web/sw.js
