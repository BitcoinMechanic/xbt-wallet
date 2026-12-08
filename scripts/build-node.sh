#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/env.sh"
# The embedded node: paulscode/lightning-fork at the commit below, plus the patches in patches/.
LND_COMMIT=aa3f4a4e7c1fbad1b291b5acfe83e2b362d2fd56
# The checkout path ends up in the library's build info (gomobile replaces the lnd module with it),
# so two builds only match byte for byte when they use the same path. Override LND_DIR to match another build.
LND_DIR="${LND_DIR:-$PROJECT_ROOT/.deps/lightning-fork}"
cd "$LND_DIR"
head_commit="$(git rev-parse HEAD)"
if [ "$head_commit" != "$LND_COMMIT" ]; then
  echo "lightning-fork is at $head_commit, expected $LND_COMMIT. Check out the pinned commit first." >&2
  exit 1
fi
# Mobile RPC bindings are generated, not committed. This step needs Docker.
ls mobile/*_generated.go >/dev/null 2>&1 || make mobile-rpc
for patch_file in "$PROJECT_ROOT/patches/lnd-tor-fee-transport.patch" "$PROJECT_ROOT/patches/lnd-dns-discovery.patch" "$PROJECT_ROOT/patches/lnd-pending-funding-startup.patch" "$PROJECT_ROOT/patches/lnd-profile-shutdown.patch" "$PROJECT_ROOT/patches/lnd-neutrino-splice.patch"; do
if ! git apply --reverse --check "$patch_file" 2>/dev/null; then
  git apply --check "$patch_file"
  git apply "$patch_file"
fi
done
# -trimpath keeps the toolchain, module cache and gomobile work directories out of the library.
# -buildid= keeps the Go build ID (and the GNU build ID derived from it) from depending on where the
# toolchain and NDK are installed. With both, the same sources and tool versions give the same bytes.
gomobile bind -trimpath -target=android/arm64,android/amd64 -androidapi 26 \
  -tags='mobile routerrpc autopilotrpc chainrpc invoicesrpc neutrinorpc offersrpc peersrpc signrpc walletrpc watchtowerrpc' \
  -ldflags='-buildid= -s -w -extldflags=-Wl,-z,max-page-size=16384' \
  -o "$PROJECT_ROOT/app/libs/Lndmobile.aar" ./mobile
for abi in arm64-v8a x86_64; do
  printf '%s  jni/%s/libgojni.so\n' "$(unzip -p "$PROJECT_ROOT/app/libs/Lndmobile.aar" "jni/$abi/libgojni.so" | sha256sum | cut -d' ' -f1)" "$abi"
done
