#!/usr/bin/env bash
set -euo pipefail
revision=b591b1fc0f69af869a2462963b96ef8aeeb456b6
ndk="$ANDROID_HOME/ndk/27.2.12479018/toolchains/llvm/prebuilt/linux-x86_64"
root="$PWD"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
mkdir -p "$root/app/src/main/jniLibs/arm64-v8a" "$root/app/src/main/assets/licenses" "$root/build/third-party-sources"
cd "$work"
curl --fail --location --retry 3 -o lame.tar.gz https://deb.debian.org/debian/pool/main/l/lame/lame_3.100.orig.tar.gz
echo 'ddfe36cab873794038ae2c1210557ad34857a4b6bdc515785d1da9e175b1da1e  lame.tar.gz' | sha256sum -c -
tar xzf lame.tar.gz
mkdir -p "$work/prefix"
cd lame-3.100
CC="$ndk/bin/aarch64-linux-android29-clang" AR="$ndk/bin/llvm-ar" RANLIB="$ndk/bin/llvm-ranlib" \
  CFLAGS="-O2 -fPIC -D__ANDROID_API__=29" ./configure --host=aarch64-linux-android --prefix="$work/prefix" \
  --disable-shared --enable-static --disable-frontend --disable-decoder --disable-gtktest --with-pic
make -j2
make install
cp COPYING "$root/app/src/main/assets/licenses/LAME.txt"
cp "$work/lame.tar.gz" "$root/build/third-party-sources/lame-3.100.tar.gz"
git init -q "$work/ffmpeg"
git -C "$work/ffmpeg" fetch --depth=1 https://github.com/FFmpeg/FFmpeg.git "$revision"
git -C "$work/ffmpeg" checkout -q FETCH_HEAD
test "$(git -C "$work/ffmpeg" rev-parse HEAD)" = "$revision"
git -C "$work/ffmpeg" archive --format=tar.gz --prefix=ffmpeg/ HEAD > "$root/build/third-party-sources/ffmpeg-$revision.tar.gz"
cd "$work/ffmpeg"
PKG_CONFIG_LIBDIR="$work/prefix/lib/pkgconfig" ./configure --target-os=android --arch=aarch64 --enable-cross-compile \
  --cc="$ndk/bin/aarch64-linux-android29-clang" --cxx="$ndk/bin/aarch64-linux-android29-clang++" \
  --ar="$ndk/bin/llvm-ar" --nm="$ndk/bin/llvm-nm" --ranlib="$ndk/bin/llvm-ranlib" --strip="$ndk/bin/llvm-strip" \
  --sysroot="$ndk/sysroot" --extra-cflags="-I$work/prefix/include -fPIC" --extra-ldflags="-L$work/prefix/lib -pie" \
  --disable-shared --enable-static --enable-pic --disable-autodetect --disable-gpl --disable-nonfree \
  --disable-doc --disable-debug --disable-network --disable-ffplay --disable-ffprobe --disable-avdevice \
  --disable-encoders --enable-encoder=libmp3lame --enable-libmp3lame \
  --disable-muxers --enable-muxer=mp3 --disable-protocols --enable-protocol=file
cp ffbuild/config.log "$root/build/third-party-sources/ffmpeg-config.log"
make -j2 ffmpeg
"$ndk/bin/llvm-strip" ffmpeg
cp ffmpeg "$root/app/src/main/jniLibs/arm64-v8a/libvicffmpeg.so"
cp COPYING.LGPLv2.1 "$root/app/src/main/assets/licenses/FFmpeg-LGPL-2.1.txt"
file "$root/app/src/main/jniLibs/arm64-v8a/libvicffmpeg.so"
