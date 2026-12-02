"""Read-only inventory of nested Python packages and native components."""
import io, pathlib, re, sys, zipfile, hashlib, json
apk=pathlib.Path(sys.argv[1])
with zipfile.ZipFile(apk) as z:
    names=z.namelist()
    assert "lib/arm64-v8a/libvicffmpeg.so" in names and "lib/arm64-v8a/libvicqjs.so" in names
    print("APK SHA-256:",hashlib.sha256(apk.read_bytes()).hexdigest())
    for name in names:
        if name.startswith("lib/") and name.endswith(".so"):
            print("NATIVE",name,z.getinfo(name).file_size)
            if any(s in name for s in ("libpython","libcrypto_python","libsqlite3_python","libvicffmpeg")):
                for s in re.findall(rb"[\x20-\x7e]{6,120}",z.read(name)):
                    if re.match(rb"^(OpenSSL \d|3\.11\.\d|FFmpeg version )",s): print("VERSION",s.decode("ascii"))
        if name.startswith("assets/chaquopy/") and name.endswith(".imy"):
            try:
                with zipfile.ZipFile(io.BytesIO(z.read(name))) as nested:
                    for n in nested.namelist():
                        if n.endswith("/METADATA"):
                            meta=nested.read(n).decode("utf-8",errors="replace")
                            print(name,n,*[s for s in meta.splitlines() if s.startswith(("Name:","Version:","License-Expression:","License-File:"))],sep="\n")
                        elif re.search(r"(?i)(license|notice|copying)",n) and not n.endswith("/"):
                            print("EMBEDDED NOTICE",n)
            except zipfile.BadZipFile:
                print("Manual inspection required:",name)
    for n in names:
        if n.startswith("assets/licenses/"):print("LICENSE",n)
