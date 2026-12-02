#!/usr/bin/env bash
set -euo pipefail
revision=d7215b0ad3fc2c562e8317fd9bca058fd4863804
ndk="$ANDROID_HOME/ndk/27.2.12479018"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
git init -q "$work/src"
git -C "$work/src" fetch --depth=1 https://github.com/quickjs-ng/quickjs.git "$revision"
git -C "$work/src" checkout -q FETCH_HEAD
test "$(git -C "$work/src" rev-parse HEAD)" = "$revision"
cmake -S "$work/src" -B "$work/build" -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-29 \
  -DCMAKE_BUILD_TYPE=Release -DBUILD_SHARED_LIBS=OFF -DQJS_ENABLE_INSTALL=OFF
cmake --build "$work/build" --target qjs_exe -j 2
mkdir -p app/src/main/jniLibs/arm64-v8a app/src/main/assets/licenses
cp "$work/build/qjs" app/src/main/jniLibs/arm64-v8a/libvicqjs.so
"$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip" app/src/main/jniLibs/arm64-v8a/libvicqjs.so
cp "$work/src/LICENSE" app/src/main/assets/licenses/QuickJS-NG.txt
mkdir -p build/third-party-sources
git -C "$work/src" archive --format=tar.gz --prefix=quickjs/ HEAD > "build/third-party-sources/quickjs-$revision.tar.gz"
file app/src/main/jniLibs/arm64-v8a/libvicqjs.so
